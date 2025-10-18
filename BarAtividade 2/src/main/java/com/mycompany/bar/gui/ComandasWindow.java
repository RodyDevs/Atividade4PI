package com.mycompany.bar.gui;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.model.Comanda;
import com.mycompany.bar.model.ItemComanda;
import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ComandasWindow extends JFrame {
    private JTable tableComandas;
    private JTable tableItens;
    private DefaultTableModel comandasModel;
    private DefaultTableModel itensModel;
    private JComboBox<Cliente> cbClientes;
    private JComboBox<Produto> cbProdutos;
    private JSpinner spinnerQuantidade;
    private JLabel lblTotal;
    private Comanda comandaAtual;
    
    public ComandasWindow() {
        setTitle("Gerenciamento de Comandas");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        initComponents();
        loadComandas();
        loadCombos();
    }
    
    private void initComponents() {
        // Painel principal com divisão vertical
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        
        // Painel superior (Comandas)
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Comandas"));
        
        // Tabela de comandas
        comandasModel = new DefaultTableModel(
            new Object[]{"ID", "Cliente", "Data Abertura", "Status", "Valor Total"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableComandas = new JTable(comandasModel);
        topPanel.add(new JScrollPane(tableComandas), BorderLayout.CENTER);
        
        // Botões de ação para comandas
        JPanel comandasButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnNovaComanda = new JButton("Nova Comanda");
        JButton btnFecharComanda = new JButton("Fechar Comanda");
        
        btnNovaComanda.addActionListener(e -> novaComanda());
        btnFecharComanda.addActionListener(e -> fecharComanda());
        
        comandasButtonPanel.add(btnNovaComanda);
        comandasButtonPanel.add(btnFecharComanda);
        topPanel.add(comandasButtonPanel, BorderLayout.SOUTH);
        
        // Painel inferior (Itens da Comanda)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("Itens da Comanda"));
        
        // Painel de adição de itens
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbClientes = new JComboBox<>();
        cbProdutos = new JComboBox<>();
        spinnerQuantidade = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        JButton btnAdicionarItem = new JButton("Adicionar Item");
        
        itemPanel.add(new JLabel("Cliente:"));
        itemPanel.add(cbClientes);
        itemPanel.add(new JLabel("Produto:"));
        itemPanel.add(cbProdutos);
        itemPanel.add(new JLabel("Qtd:"));
        itemPanel.add(spinnerQuantidade);
        itemPanel.add(btnAdicionarItem);
        
        btnAdicionarItem.addActionListener(e -> adicionarItem());
        
        // Tabela de itens
        itensModel = new DefaultTableModel(
            new Object[]{"ID", "Produto", "Quantidade", "Preço Unit.", "Subtotal"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableItens = new JTable(itensModel);
        
        // Painel de total
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotal = new JLabel("Total: R$ 0,00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        totalPanel.add(lblTotal);
        
        bottomPanel.add(itemPanel, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(tableItens), BorderLayout.CENTER);
        bottomPanel.add(totalPanel, BorderLayout.SOUTH);
        
        // Configura o split pane
        splitPane.setTopComponent(topPanel);
        splitPane.setBottomComponent(bottomPanel);
        splitPane.setDividerLocation(300);
        
        // Adiciona o split pane à janela
        add(splitPane);
        
        // Eventos de seleção
        tableComandas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableComandas.getSelectedRow() != -1) {
                carregarComandaSelecionada();
            }
        });
    }
    
    private void loadComandas() {
        comandasModel.setRowCount(0);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Comanda> comandas = session.createQuery("from Comanda", Comanda.class).list();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            
            for (Comanda comanda : comandas) {
                comandasModel.addRow(new Object[]{
                    comanda.getId(),
                    comanda.getCliente().getNome(),
                    comanda.getDataAbertura().format(formatter),
                    comanda.isPago() ? "Fechada" : "Aberta",
                    String.format("R$ %.2f", comanda.getValorTotal())
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar comandas: " + e.getMessage());
        }
    }
    
    private void loadCombos() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Carrega clientes
            List<Cliente> clientes = session.createQuery("from Cliente", Cliente.class).list();
            DefaultComboBoxModel<Cliente> clientesModel = new DefaultComboBoxModel<>(clientes.toArray(new Cliente[0]));
            cbClientes.setModel(clientesModel);
            
            // Carrega produtos
            List<Produto> produtos = session.createQuery("from Produto", Produto.class).list();
            DefaultComboBoxModel<Produto> produtosModel = new DefaultComboBoxModel<>(produtos.toArray(new Produto[0]));
            cbProdutos.setModel(produtosModel);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar dados: " + e.getMessage());
        }
    }
    
    private void novaComanda() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Cliente cliente = (Cliente) cbClientes.getSelectedItem();
                if (cliente == null) {
                    JOptionPane.showMessageDialog(this, "Selecione um cliente!");
                    return;
                }
                
                Comanda comanda = new Comanda();
                comanda.setCliente(cliente);
                comanda.setDataAbertura(LocalDateTime.now());
                comanda.setPago(false);
                comanda.setValorTotal(BigDecimal.ZERO);
                comanda.setItens(new ArrayList<>());
                
                session.save(comanda);
                transaction.commit();
                
                comandaAtual = comanda;
                loadComandas();
                itensModel.setRowCount(0);
                JOptionPane.showMessageDialog(this, "Comanda criada com sucesso!");
            } catch (Exception e) {
                transaction.rollback();
                JOptionPane.showMessageDialog(this, "Erro ao criar comanda: " + e.getMessage());
            }
        }
    }
    
    private void fecharComanda() {
        int row = tableComandas.getSelectedRow();
        if (row != -1) {
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Transaction transaction = session.beginTransaction();
                try {
                    Long id = (Long) tableComandas.getValueAt(row, 0);
                    Comanda comanda = session.get(Comanda.class, id);
                    
                    if (comanda.isPago()) {
                        JOptionPane.showMessageDialog(this, "Esta comanda já está fechada!");
                        return;
                    }
                    
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "Confirmar pagamento de R$ " + String.format("%.2f", comanda.getValorTotal()) + "?",
                        "Fechar Comanda",
                        JOptionPane.YES_NO_OPTION);
                        
                    if (confirm == JOptionPane.YES_OPTION) {
                        comanda.setPago(true);
                        comanda.setDataFechamento(LocalDateTime.now());
                        session.update(comanda);
                        transaction.commit();
                        
                        loadComandas();
                        JOptionPane.showMessageDialog(this, "Comanda fechada com sucesso!");
                    }
                } catch (Exception e) {
                    transaction.rollback();
                    JOptionPane.showMessageDialog(this, "Erro ao fechar comanda: " + e.getMessage());
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecione uma comanda!");
        }
    }
    
    private void adicionarItem() {
        if (comandaAtual == null) {
            JOptionPane.showMessageDialog(this, "Selecione ou crie uma comanda primeiro!");
            return;
        }
        
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Produto produto = (Produto) cbProdutos.getSelectedItem();
                if (produto == null) {
                    JOptionPane.showMessageDialog(this, "Selecione um produto!");
                    return;
                }
                
                int quantidade = (Integer) spinnerQuantidade.getValue();
                
                ItemComanda item = new ItemComanda();
                item.setComanda(comandaAtual);
                item.setProduto(produto);
                item.setQuantidade(quantidade);
                item.setPrecoUnitario(produto.getPreco());
                item.setSubtotal(produto.getPreco().multiply(new BigDecimal(quantidade)));
                
                session.save(item);
                
                // Atualiza o valor total da comanda
                comandaAtual.getItens().add(item);
                BigDecimal novoTotal = comandaAtual.getItens().stream()
                    .map(ItemComanda::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                comandaAtual.setValorTotal(novoTotal);
                
                session.update(comandaAtual);
                transaction.commit();
                
                // Atualiza as tabelas
                loadComandas();
                carregarComandaSelecionada();
                
            } catch (Exception e) {
                transaction.rollback();
                JOptionPane.showMessageDialog(this, "Erro ao adicionar item: " + e.getMessage());
            }
        }
    }
    
    private void carregarComandaSelecionada() {
        int row = tableComandas.getSelectedRow();
        if (row != -1) {
            try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                Long id = (Long) tableComandas.getValueAt(row, 0);
                comandaAtual = session.get(Comanda.class, id);
                
                // Atualiza a tabela de itens
                itensModel.setRowCount(0);
                for (ItemComanda item : comandaAtual.getItens()) {
                    itensModel.addRow(new Object[]{
                        item.getId(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        String.format("R$ %.2f", item.getPrecoUnitario()),
                        String.format("R$ %.2f", item.getSubtotal())
                    });
                }
                
                // Atualiza o total
                lblTotal.setText(String.format("Total: R$ %.2f", comandaAtual.getValorTotal()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao carregar itens: " + e.getMessage());
            }
        }
    }
}

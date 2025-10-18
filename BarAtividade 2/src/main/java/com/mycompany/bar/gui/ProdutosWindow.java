package com.mycompany.bar.gui;

import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProdutosWindow extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtNome;
    private JTextField txtPreco;
    private JTextField txtEstoque;
    private JTextArea txtDescricao;
    
    public ProdutosWindow() {
        setTitle("Gerenciamento de Produtos");
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        initComponents();
        loadProdutos();
    }
    
    private void initComponents() {
        // Painel principal com BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Painel de formulário
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Campo Nome
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Nome:"), gbc);
        
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        txtNome = new JTextField(20);
        formPanel.add(txtNome, gbc);
        
        // Campo Preço
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Preço:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtPreco = new JTextField(10);
        formPanel.add(txtPreco, gbc);
        
        // Campo Estoque
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Estoque:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtEstoque = new JTextField(10);
        formPanel.add(txtEstoque, gbc);
        
        // Campo Descrição
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Descrição:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtDescricao = new JTextArea(3, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(txtDescricao);
        formPanel.add(scrollDescricao, gbc);
        
        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnExcluir = new JButton("Excluir");
        
        btnSalvar.addActionListener(e -> salvarProduto());
        btnLimpar.addActionListener(e -> limparCampos());
        btnExcluir.addActionListener(e -> excluirProduto());

        // Botões de Relatório
        JButton btnRelatorioEstoque = new JButton("Relatório de Estoque Baixo");
        JButton btnRelatorioPrecos = new JButton("Relatório por Faixa de Preço");
        JButton btnRelatorioValorTotal = new JButton("Relatório Valor Total");

        btnRelatorioEstoque.addActionListener(e -> mostrarRelatorioEstoqueBaixo());
        btnRelatorioPrecos.addActionListener(e -> mostrarRelatorioPorPreco());
        btnRelatorioValorTotal.addActionListener(e -> mostrarRelatorioValorTotal());
        
        // Aplicar estilo visual aos botões
        VisualConfig.configurarBotao(btnSalvar);
        VisualConfig.configurarBotao(btnLimpar);
        VisualConfig.configurarBotao(btnExcluir);
        VisualConfig.configurarBotao(btnRelatorioEstoque);
        VisualConfig.configurarBotao(btnRelatorioPrecos);
        VisualConfig.configurarBotao(btnRelatorioValorTotal);
        
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnLimpar);
        buttonPanel.add(btnExcluir);

        // Painel separado para botões de relatório
        JPanel relatoriosPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        relatoriosPanel.add(btnRelatorioEstoque);
        relatoriosPanel.add(btnRelatorioPrecos);
        relatoriosPanel.add(btnRelatorioValorTotal);
        
        // Tabela de produtos
        tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Preço", "Estoque", "Descrição"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        
        // Seleção da tabela
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                carregarProdutoSelecionado();
            }
        });
        
        // Adiciona os componentes ao painel principal
        mainPanel.add(formPanel, BorderLayout.NORTH);
        
        // Painel para botões (combina botões normais e de relatório)
        JPanel combinedButtonPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        combinedButtonPanel.add(buttonPanel);
        combinedButtonPanel.add(relatoriosPanel);
        mainPanel.add(combinedButtonPanel, BorderLayout.CENTER);
        
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadProdutos() {
        tableModel.setRowCount(0);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Produto> produtos = session.createQuery("from Produto", Produto.class).list();
            for (Produto produto : produtos) {
                tableModel.addRow(new Object[]{
                    produto.getId(),
                    produto.getNome(),
                    produto.getPreco(),
                    produto.getEstoque(),
                    produto.getDescricao()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar produtos: " + e.getMessage());
        }
    }
    
    private void salvarProduto() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Produto produto = new Produto();
                if (table.getSelectedRow() != -1) {
                    produto.setId((Long) table.getValueAt(table.getSelectedRow(), 0));
                }
                produto.setNome(txtNome.getText());
                produto.setPreco(new BigDecimal(txtPreco.getText().replace(",", ".")));
                produto.setEstoque(Integer.parseInt(txtEstoque.getText()));
                produto.setDescricao(txtDescricao.getText());
                
                session.saveOrUpdate(produto);
                transaction.commit();
                
                loadProdutos();
                limparCampos();
                JOptionPane.showMessageDialog(this, "Produto salvo com sucesso!");
            } catch (Exception e) {
                transaction.rollback();
                JOptionPane.showMessageDialog(this, "Erro ao salvar produto: " + e.getMessage());
            }
        }
    }
    
    private void excluirProduto() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este produto?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction transaction = session.beginTransaction();
                    try {
                        Long id = (Long) table.getValueAt(row, 0);
                        Produto produto = session.get(Produto.class, id);
                        session.delete(produto);
                        transaction.commit();
                        
                        loadProdutos();
                        limparCampos();
                        JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!");
                    } catch (Exception e) {
                        transaction.rollback();
                        JOptionPane.showMessageDialog(this, "Erro ao excluir produto: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    private void limparCampos() {
        txtNome.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtDescricao.setText("");
        table.clearSelection();
    }
    
    private void carregarProdutoSelecionado() {
        int row = table.getSelectedRow();
        txtNome.setText((String) table.getValueAt(row, 1));
        txtPreco.setText(table.getValueAt(row, 2).toString());
        txtEstoque.setText(table.getValueAt(row, 3).toString());
        Object desc = table.getValueAt(row, 4);
        txtDescricao.setText(desc != null ? desc.toString() : "");
    }

    private void mostrarRelatorioEstoqueBaixo() {
        String input = JOptionPane.showInputDialog(this,
            "Digite o limite mínimo de estoque:",
            "Relatório de Estoque Baixo",
            JOptionPane.QUESTION_MESSAGE);
        
        if (input != null && !input.trim().isEmpty()) {
            try {
                int limite = Integer.parseInt(input);
                if (limite < 0) {
                    throw new NumberFormatException("O limite não pode ser negativo");
                }
                
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    String hql = "FROM Produto p WHERE p.estoque <= :limite ORDER BY p.estoque";
                    List<Produto> produtos = session.createQuery(hql, Produto.class)
                        .setParameter("limite", limite)
                        .list();
                    
                    mostrarRelatorioEmJanela("Relatório de Produtos com Estoque Baixo",
                        gerarTextoRelatorioProdutos(produtos, 
                            "Produtos com estoque abaixo de " + limite + " unidades"));
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Por favor, digite um número válido.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarRelatorioPorPreco() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField txtMin = new JTextField(10);
        JTextField txtMax = new JTextField(10);
        panel.add(new JLabel("Preço mínimo:"));
        panel.add(txtMin);
        panel.add(new JLabel("Preço máximo:"));
        panel.add(txtMax);

        int result = JOptionPane.showConfirmDialog(this, panel,
            "Digite a faixa de preço", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            try {
                BigDecimal min = new BigDecimal(txtMin.getText().replace(",", "."));
                BigDecimal max = new BigDecimal(txtMax.getText().replace(",", "."));
                
                if (min.compareTo(BigDecimal.ZERO) < 0 || max.compareTo(BigDecimal.ZERO) < 0) {
                    throw new NumberFormatException("Os preços não podem ser negativos");
                }
                
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    String hql = "FROM Produto p WHERE p.preco BETWEEN :min AND :max ORDER BY p.preco";
                    List<Produto> produtos = session.createQuery(hql, Produto.class)
                        .setParameter("min", min)
                        .setParameter("max", max)
                        .list();
                    
                    mostrarRelatorioEmJanela("Relatório de Produtos por Faixa de Preço",
                        gerarTextoRelatorioProdutos(produtos,
                            "Produtos com preço entre R$ " + min + " e R$ " + max));
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Por favor, digite valores válidos.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void mostrarRelatorioValorTotal() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Produto> produtos = session.createQuery("FROM Produto", Produto.class).list();
            
            BigDecimal valorTotal = produtos.stream()
                .map(p -> p.getPreco().multiply(new BigDecimal(p.getEstoque())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            StringBuilder relatorio = new StringBuilder();
            relatorio.append("=== RELATÓRIO DE VALOR TOTAL EM ESTOQUE ===\n\n");
            relatorio.append("Quantidade total de produtos diferentes: ").append(produtos.size()).append("\n");
            relatorio.append("Valor total em estoque: R$ ").append(valorTotal).append("\n\n");
            relatorio.append("Detalhamento por produto:\n");
            relatorio.append("--------------------------------\n");
            
            for (Produto produto : produtos) {
                BigDecimal valorEstoque = produto.getPreco().multiply(new BigDecimal(produto.getEstoque()));
                relatorio.append(String.format("%s (x%d unidades)\n", produto.getNome(), produto.getEstoque()));
                relatorio.append(String.format("Valor unitário: R$ %s\n", produto.getPreco()));
                relatorio.append(String.format("Valor em estoque: R$ %s\n", valorEstoque));
                relatorio.append("--------------------------------\n");
            }
            
            mostrarRelatorioEmJanela("Relatório de Valor Total em Estoque", relatorio.toString());
        }
    }

    private void mostrarRelatorioEmJanela(String titulo, String conteudo) {
        JDialog dialog = new JDialog(this, titulo, true);
        JTextArea textArea = new JTextArea(conteudo);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        dialog.add(scrollPane);
        
        JButton btnFechar = new JButton("Fechar");
        btnFechar.addActionListener(e -> dialog.dispose());
        VisualConfig.configurarBotao(btnFechar);
        
        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.addActionListener(e -> {
            try {
                textArea.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Erro ao imprimir: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        VisualConfig.configurarBotao(btnImprimir);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(btnImprimir);
        buttonPanel.add(btnFechar);
        
        dialog.setLayout(new BorderLayout());
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String gerarTextoRelatorioProdutos(List<Produto> produtos, String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(titulo.toUpperCase()).append(" ===\n\n");
        sb.append("Data do relatório: ").append(java.time.LocalDateTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))).append("\n\n");
        
        if (produtos.isEmpty()) {
            sb.append("Nenhum produto encontrado para os critérios especificados.\n");
        } else {
            sb.append("Total de produtos encontrados: ").append(produtos.size()).append("\n\n");
            sb.append("DETALHAMENTO:\n");
            sb.append("--------------------------------\n");
            
            for (Produto produto : produtos) {
                sb.append("ID: ").append(produto.getId()).append("\n");
                sb.append("Nome: ").append(produto.getNome()).append("\n");
                sb.append("Preço: R$ ").append(produto.getPreco()).append("\n");
                sb.append("Estoque: ").append(produto.getEstoque()).append(" unidades\n");
                if (produto.getDescricao() != null && !produto.getDescricao().trim().isEmpty()) {
                    sb.append("Descrição: ").append(produto.getDescricao()).append("\n");
                }
                sb.append("--------------------------------\n");
            }
        }
        
        return sb.toString();
    }
}

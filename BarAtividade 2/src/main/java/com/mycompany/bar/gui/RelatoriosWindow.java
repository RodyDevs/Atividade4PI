package com.mycompany.bar.gui;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.model.Comanda;
import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatoriosWindow extends JFrame {
    private static final DecimalFormat FORMATO_MOEDA = new DecimalFormat("R$ #,##0.00");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public RelatoriosWindow() {
        setTitle("Relatórios do Sistema");
        setSize(800, 600);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        // Configurar o painel principal com GridBagLayout
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Título
        JLabel titleLabel = new JLabel("Relatórios do Sistema", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Relatórios de Produtos
        JPanel produtosPanel = createSectionPanel("Relatórios de Produtos");
        addButton(produtosPanel, "Produtos com Estoque Baixo", e -> mostrarRelatorioEstoqueBaixo());
        addButton(produtosPanel, "Produtos por Faixa de Preço", e -> mostrarRelatorioPorPreco());
        addButton(produtosPanel, "Valor Total em Estoque", e -> mostrarRelatorioValorTotal());
        
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        mainPanel.add(produtosPanel, gbc);

        // Relatórios de Vendas
        JPanel vendasPanel = createSectionPanel("Relatórios de Vendas");
        addButton(vendasPanel, "Vendas por Período", e -> mostrarRelatorioVendasPeriodo());
        addButton(vendasPanel, "Produtos Mais Vendidos", e -> mostrarRelatorioProdutosMaisVendidos());
        addButton(vendasPanel, "Resumo Financeiro", e -> mostrarRelatorioFinanceiro());
        
        gbc.gridy = 2;
        mainPanel.add(vendasPanel, gbc);

        // Relatórios de Clientes
        JPanel clientesPanel = createSectionPanel("Relatórios de Clientes");
        addButton(clientesPanel, "Clientes mais Frequentes", e -> mostrarRelatorioClientesFrequentes());
        addButton(clientesPanel, "Histórico de Cliente", e -> mostrarHistoricoCliente());
        
        gbc.gridy = 3;
        mainPanel.add(clientesPanel, gbc);

        add(mainPanel);
        
        // Aplicar visual
        VisualConfig.configurarPainel(mainPanel);
    }

    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        return panel;
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        VisualConfig.configurarBotao(button);
        button.addActionListener(listener);
        panel.add(button);
    }

    private void mostrarRelatorioEmJanela(String titulo, String conteudo) {
        JDialog dialog = new JDialog(this, titulo, true);
        JTextArea textArea = new JTextArea(conteudo);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        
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
        
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // Implementação dos relatórios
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
            relatorio.append("Data do relatório: ").append(LocalDateTime.now().format(FORMATO_DATA)).append("\n\n");
            relatorio.append("Quantidade total de produtos diferentes: ").append(produtos.size()).append("\n");
            relatorio.append("Valor total em estoque: ").append(FORMATO_MOEDA.format(valorTotal)).append("\n\n");
            relatorio.append("Detalhamento por produto:\n");
            relatorio.append("--------------------------------\n");
            
            for (Produto produto : produtos) {
                BigDecimal valorEstoque = produto.getPreco().multiply(new BigDecimal(produto.getEstoque()));
                relatorio.append(String.format("%s (x%d unidades)\n", produto.getNome(), produto.getEstoque()));
                relatorio.append(String.format("Valor unitário: %s\n", FORMATO_MOEDA.format(produto.getPreco())));
                relatorio.append(String.format("Valor em estoque: %s\n", FORMATO_MOEDA.format(valorEstoque)));
                relatorio.append("--------------------------------\n");
            }
            
            mostrarRelatorioEmJanela("Relatório de Valor Total em Estoque", relatorio.toString());
        }
    }

    private void mostrarRelatorioVendasPeriodo() {
        // Implementação do relatório de vendas por período será adicionada aqui
        JOptionPane.showMessageDialog(this, 
            "Relatório de Vendas por Período em desenvolvimento",
            "Em desenvolvimento",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarRelatorioProdutosMaisVendidos() {
        // Implementação do relatório de produtos mais vendidos será adicionada aqui
        JOptionPane.showMessageDialog(this, 
            "Relatório de Produtos Mais Vendidos em desenvolvimento",
            "Em desenvolvimento",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarRelatorioFinanceiro() {
        // Implementação do relatório financeiro será adicionada aqui
        JOptionPane.showMessageDialog(this, 
            "Relatório Financeiro em desenvolvimento",
            "Em desenvolvimento",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarRelatorioClientesFrequentes() {
        // Implementação do relatório de clientes frequentes será adicionada aqui
        JOptionPane.showMessageDialog(this, 
            "Relatório de Clientes Frequentes em desenvolvimento",
            "Em desenvolvimento",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarHistoricoCliente() {
        // Implementação do histórico de cliente será adicionada aqui
        JOptionPane.showMessageDialog(this, 
            "Histórico de Cliente em desenvolvimento",
            "Em desenvolvimento",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private String gerarTextoRelatorioProdutos(List<Produto> produtos, String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(titulo.toUpperCase()).append(" ===\n\n");
        sb.append("Data do relatório: ").append(LocalDateTime.now().format(FORMATO_DATA)).append("\n\n");
        
        if (produtos.isEmpty()) {
            sb.append("Nenhum produto encontrado para os critérios especificados.\n");
        } else {
            sb.append("Total de produtos encontrados: ").append(produtos.size()).append("\n\n");
            sb.append("DETALHAMENTO:\n");
            sb.append("--------------------------------\n");
            
            for (Produto produto : produtos) {
                sb.append("ID: ").append(produto.getId()).append("\n");
                sb.append("Nome: ").append(produto.getNome()).append("\n");
                sb.append("Preço: ").append(FORMATO_MOEDA.format(produto.getPreco())).append("\n");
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

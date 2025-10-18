package com.mycompany.bar.gui;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainWindow extends JFrame {
    private JPanel mainPanel;
    private JButton btnClientes;
    private JButton btnProdutos;
    private JButton btnComandas;
    private JButton btnRelatorios;

    public MainWindow() {
        // Configurações básicas da janela
        setTitle("Sistema de Gerenciamento de Bar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Inicializa os componentes
        initComponents();
    }

    private void initComponents() {
        // Painel principal
        mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Título
        JLabel titleLabel = new JLabel("Sistema de Bar", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Botões principais
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        
        // Botão Clientes
        btnClientes = createButton("Clientes", "/icons/clients.png");
        btnClientes.addActionListener(e -> openClientesWindow());
        gbc.gridx = 0;
        mainPanel.add(btnClientes, gbc);

        // Botão Produtos
        btnProdutos = createButton("Produtos", "/icons/products.png");
        btnProdutos.addActionListener(e -> openProdutosWindow());
        gbc.gridx = 1;
        mainPanel.add(btnProdutos, gbc);

        // Botão Comandas
        btnComandas = createButton("Comandas", "/icons/orders.png");
        btnComandas.addActionListener(e -> openComandasWindow());
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(btnComandas, gbc);

        // Botão Relatórios
        btnRelatorios = createButton("Relatórios", "/icons/reports.png");
        btnRelatorios.addActionListener(e -> openRelatoriosWindow());
        gbc.gridx = 1;
        mainPanel.add(btnRelatorios, gbc);

        // Adiciona o painel principal à janela
        add(mainPanel);

        // Cria a barra de menu
        createMenuBar();
    }

    private JButton createButton(String text, String iconPath) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(200, 100));
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        return button;
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // Menu Arquivo
        JMenu menuFile = new JMenu("Arquivo");
        JMenuItem menuExit = new JMenuItem("Sair");
        menuExit.addActionListener(e -> System.exit(0));
        menuFile.add(menuExit);
        
        // Menu Cadastros
        JMenu menuCadastros = new JMenu("Cadastros");
        JMenuItem menuClientes = new JMenuItem("Clientes");
        JMenuItem menuProdutos = new JMenuItem("Produtos");
        menuClientes.addActionListener(e -> openClientesWindow());
        menuProdutos.addActionListener(e -> openProdutosWindow());
        menuCadastros.add(menuClientes);
        menuCadastros.add(menuProdutos);
        
        // Menu Operações
        JMenu menuOperacoes = new JMenu("Operações");
        JMenuItem menuComandas = new JMenuItem("Comandas");
        menuComandas.addActionListener(e -> openComandasWindow());
        menuOperacoes.add(menuComandas);
        
        // Menu Relatórios
        JMenu menuRelatorios = new JMenu("Relatórios");
        JMenuItem menuRelGeral = new JMenuItem("Relatório Geral");
        menuRelatorios.add(menuRelGeral);
        
        // Adiciona os menus à barra
        menuBar.add(menuFile);
        menuBar.add(menuCadastros);
        menuBar.add(menuOperacoes);
        menuBar.add(menuRelatorios);
        
        setJMenuBar(menuBar);
    }

    private void openClientesWindow() {
        SwingUtilities.invokeLater(() -> {
            ClientesWindow clientesWindow = new ClientesWindow();
            clientesWindow.setVisible(true);
        });
    }

    private void openProdutosWindow() {
        SwingUtilities.invokeLater(() -> {
            ProdutosWindow produtosWindow = new ProdutosWindow();
            produtosWindow.setVisible(true);
        });
    }

    private void openComandasWindow() {
        SwingUtilities.invokeLater(() -> {
            ComandasWindow comandasWindow = new ComandasWindow();
            comandasWindow.setVisible(true);
        });
    }

    private void openRelatoriosWindow() {
        SwingUtilities.invokeLater(() -> {
            RelatoriosWindow relatoriosWindow = new RelatoriosWindow();
            relatoriosWindow.setVisible(true);
        });
    }

    public static void main(String[] args) {
        try {
            // Configura o look and feel moderno
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Falha ao inicializar o LaF");
        }

        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}

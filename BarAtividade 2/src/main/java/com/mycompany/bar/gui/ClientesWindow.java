package com.mycompany.bar.gui;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClientesWindow extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtEmail;
    
    public ClientesWindow() {
        setTitle("Gerenciamento de Clientes");
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        initComponents();
        loadClientes();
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
        
        // Campo CPF
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("CPF:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtCpf = new JTextField(15);
        formPanel.add(txtCpf, gbc);
        
        // Campo Telefone
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Telefone:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtTelefone = new JTextField(15);
        formPanel.add(txtTelefone, gbc);
        
        // Campo Email
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        txtEmail = new JTextField(20);
        formPanel.add(txtEmail, gbc);
        
        // Painel de botões
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnSalvar = new JButton("Salvar");
        JButton btnLimpar = new JButton("Limpar");
        JButton btnExcluir = new JButton("Excluir");
        
        btnSalvar.addActionListener(e -> salvarCliente());
        btnLimpar.addActionListener(e -> limparCampos());
        btnExcluir.addActionListener(e -> excluirCliente());
        
        buttonPanel.add(btnSalvar);
        buttonPanel.add(btnLimpar);
        buttonPanel.add(btnExcluir);
        
        // Tabela de clientes
        tableModel = new DefaultTableModel(
            new Object[]{"ID", "Nome", "CPF", "Telefone", "Email"}, 0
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
                carregarClienteSelecionado();
            }
        });
        
        // Adiciona os componentes ao painel principal
        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadClientes() {
        tableModel.setRowCount(0);
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Cliente> clientes = session.createQuery("from Cliente", Cliente.class).list();
            for (Cliente cliente : clientes) {
                tableModel.addRow(new Object[]{
                    cliente.getId(),
                    cliente.getNome(),
                    cliente.getCpf(),
                    cliente.getTelefone(),
                    cliente.getEmail()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + e.getMessage());
        }
    }
    
    private void salvarCliente() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                Cliente cliente = new Cliente();
                if (table.getSelectedRow() != -1) {
                    cliente.setId((Long) table.getValueAt(table.getSelectedRow(), 0));
                }
                cliente.setNome(txtNome.getText());
                cliente.setCpf(txtCpf.getText());
                cliente.setTelefone(txtTelefone.getText());
                cliente.setEmail(txtEmail.getText());
                
                session.saveOrUpdate(cliente);
                transaction.commit();
                
                loadClientes();
                limparCampos();
                JOptionPane.showMessageDialog(this, "Cliente salvo com sucesso!");
            } catch (Exception e) {
                transaction.rollback();
                JOptionPane.showMessageDialog(this, "Erro ao salvar cliente: " + e.getMessage());
            }
        }
    }
    
    private void excluirCliente() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este cliente?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION);
                
            if (confirm == JOptionPane.YES_OPTION) {
                try (Session session = HibernateUtil.getSessionFactory().openSession()) {
                    Transaction transaction = session.beginTransaction();
                    try {
                        Long id = (Long) table.getValueAt(row, 0);
                        Cliente cliente = session.get(Cliente.class, id);
                        session.delete(cliente);
                        transaction.commit();
                        
                        loadClientes();
                        limparCampos();
                        JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!");
                    } catch (Exception e) {
                        transaction.rollback();
                        JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    private void limparCampos() {
        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        table.clearSelection();
    }
    
    private void carregarClienteSelecionado() {
        int row = table.getSelectedRow();
        txtNome.setText((String) table.getValueAt(row, 1));
        txtCpf.setText((String) table.getValueAt(row, 2));
        txtTelefone.setText((String) table.getValueAt(row, 3));
        txtEmail.setText((String) table.getValueAt(row, 4));
    }
}

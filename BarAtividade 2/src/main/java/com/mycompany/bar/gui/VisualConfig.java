package com.mycompany.bar.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class VisualConfig {
    // Cores principais
    public static final Color AZUL_PRINCIPAL = new Color(41, 128, 185); // Azul médio
    public static final Color AZUL_ESCURO = new Color(44, 62, 80);      // Azul muito escuro
    public static final Color AZUL_CLARO = new Color(52, 152, 219);     // Azul claro
    public static final Color AZUL_FUNDO = new Color(236, 240, 245);    // Azul claríssimo para fundo
    public static final Color BRANCO = new Color(255, 255, 255);        // Branco puro
    
    // Fontes
    public static final Font FONTE_TITULO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    
    // Bordas
    public static Border BORDA_AZUL = BorderFactory.createLineBorder(AZUL_PRINCIPAL, 1);
    public static Border BORDA_ARREDONDADA = BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(AZUL_PRINCIPAL, 1),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)
    );
    
    // Configuração de botões
    public static void configurarBotao(JButton botao) {
        botao.setBackground(AZUL_PRINCIPAL);
        botao.setForeground(BRANCO);
        botao.setFont(FONTE_NORMAL);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        
        // Efeitos hover
        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botao.setBackground(AZUL_CLARO);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                botao.setBackground(AZUL_PRINCIPAL);
            }
        });
    }
    
    // Configuração de campos de texto
    public static void configurarCampoTexto(JTextField campo) {
        campo.setFont(FONTE_NORMAL);
        campo.setBackground(BRANCO);
        campo.setBorder(BORDA_ARREDONDADA);
    }
    
    // Configuração de tabelas
    public static void configurarTabela(JTable tabela) {
        tabela.setFont(FONTE_NORMAL);
        tabela.setGridColor(AZUL_PRINCIPAL);
        tabela.setSelectionBackground(AZUL_CLARO);
        tabela.setSelectionForeground(BRANCO);
        tabela.setRowHeight(25);
        tabela.getTableHeader().setFont(FONTE_SUBTITULO);
        tabela.getTableHeader().setBackground(AZUL_ESCURO);
        tabela.getTableHeader().setForeground(BRANCO);
    }
    
    // Configuração de painéis
    public static void configurarPainel(JPanel painel) {
        painel.setBackground(AZUL_FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
}

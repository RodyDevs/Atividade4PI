package com.mycompany.bar.util;

public class DocumentacaoGenerator {
    public static void main(String[] args) {
        try {
            String markdownPath = "documentacao_projeto.md";
            String pdfPath = "Documentacao_Sistema_Bar.pdf";
            
            MarkdownToPdfConverter.convertToPdf(markdownPath, pdfPath);
            System.out.println("PDF gerado com sucesso: " + pdfPath);
        } catch (Exception e) {
            System.err.println("Erro ao gerar PDF: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
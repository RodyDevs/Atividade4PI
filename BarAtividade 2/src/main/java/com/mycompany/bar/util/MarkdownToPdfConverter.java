package com.mycompany.bar.util;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.commonmark.node.*;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MarkdownToPdfConverter {
    public static void convertToPdf(String markdownFilePath, String pdfFilePath) throws IOException {
        // Ler o arquivo Markdown
        String markdown = new String(Files.readAllBytes(Paths.get(markdownFilePath)));

        // Converter Markdown para HTML
        Parser parser = Parser.builder().build();
        Node document = parser.parse(markdown);
        HtmlRenderer renderer = HtmlRenderer.builder().build();
        String html = renderer.render(document);

        // Adicionar estilo ao HTML
        html = "<!DOCTYPE html><html><head><style>"
                + "body { font-family: Arial, sans-serif; margin: 40px; }"
                + "h1 { color: #2c3e50; }"
                + "h2 { color: #34495e; margin-top: 30px; }"
                + "h3 { color: #7f8c8d; }"
                + "</style></head><body>" + html + "</body></html>";

        // Converter HTML para PDF
        try (FileOutputStream os = new FileOutputStream(pdfFilePath)) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, "");
            builder.toStream(os);
            builder.run();
        }
    }
}
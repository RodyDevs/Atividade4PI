package com.mycompany.bar;

import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RelatorioProdutos {
    private static final DecimalFormat FORMATO_MOEDA = new DecimalFormat("R$ #,##0.00");

    public static void relatorioEstoqueBaixo(int limiteMinimo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Produto p WHERE p.estoque <= :limite";
            Query<Produto> query = session.createQuery(hql, Produto.class);
            query.setParameter("limite", limiteMinimo);
            List<Produto> produtosBaixoEstoque = query.list();

            System.out.println("\n=== RELATÓRIO DE PRODUTOS COM ESTOQUE BAIXO ===");
            System.out.println("Limite mínimo: " + limiteMinimo + " unidades");
            System.out.println("------------------------------------------------");

            if (produtosBaixoEstoque.isEmpty()) {
                System.out.println("Não há produtos com estoque abaixo do limite.");
            } else {
                for (Produto produto : produtosBaixoEstoque) {
                    System.out.println("ID: " + produto.getId());
                    System.out.println("Nome: " + produto.getNome());
                    System.out.println("Estoque atual: " + produto.getEstoque());
                    System.out.println("Preço: " + FORMATO_MOEDA.format(produto.getPreco()));
                    System.out.println("------------------------------------------------");
                }
            }
        }
    }

    public static void relatorioProdutosPorValor(BigDecimal valorMinimo, BigDecimal valorMaximo) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Produto p WHERE p.preco BETWEEN :min AND :max ORDER BY p.preco";
            Query<Produto> query = session.createQuery(hql, Produto.class);
            query.setParameter("min", valorMinimo);
            query.setParameter("max", valorMaximo);
            List<Produto> produtos = query.list();

            System.out.println("\n=== RELATÓRIO DE PRODUTOS POR FAIXA DE PREÇO ===");
            System.out.println("Faixa de preço: " + FORMATO_MOEDA.format(valorMinimo) + 
                             " até " + FORMATO_MOEDA.format(valorMaximo));
            System.out.println("------------------------------------------------");

            if (produtos.isEmpty()) {
                System.out.println("Não há produtos nesta faixa de preço.");
            } else {
                for (Produto produto : produtos) {
                    System.out.println("ID: " + produto.getId());
                    System.out.println("Nome: " + produto.getNome());
                    System.out.println("Preço: " + FORMATO_MOEDA.format(produto.getPreco()));
                    System.out.println("Estoque: " + produto.getEstoque());
                    System.out.println("------------------------------------------------");
                }
            }
        }
    }

    public static void relatorioValorTotalEstoque() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Produto> produtos = session.createQuery("FROM Produto", Produto.class).list();
            
            BigDecimal valorTotal = produtos.stream()
                .map(p -> p.getPreco().multiply(new BigDecimal(p.getEstoque())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            System.out.println("\n=== RELATÓRIO DE VALOR TOTAL EM ESTOQUE ===");
            System.out.println("------------------------------------------------");
            System.out.println("Quantidade total de produtos: " + produtos.size());
            System.out.println("Valor total em estoque: " + FORMATO_MOEDA.format(valorTotal));
            System.out.println("\nDetalhamento por produto:");
            
            for (Produto produto : produtos) {
                BigDecimal valorEstoque = produto.getPreco().multiply(new BigDecimal(produto.getEstoque()));
                System.out.printf("%s (x%d): %s%n", 
                    produto.getNome(),
                    produto.getEstoque(),
                    FORMATO_MOEDA.format(valorEstoque)
                );
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("=== SISTEMA DE RELATÓRIOS DE PRODUTOS ===\n");
        
        // Exemplo de uso dos relatórios
        relatorioEstoqueBaixo(10); // Produtos com menos de 10 unidades
        relatorioProdutosPorValor(new BigDecimal("0"), new BigDecimal("50")); // Produtos até R$ 50,00
        relatorioValorTotalEstoque(); // Valor total do estoque
    }
}

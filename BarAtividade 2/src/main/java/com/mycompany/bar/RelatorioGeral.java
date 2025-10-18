package com.mycompany.bar;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.model.Comanda;
import com.mycompany.bar.model.ItemComanda;
import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RelatorioGeral {
    private static final DecimalFormat FORMATO_MOEDA = new DecimalFormat("R$ #,##0.00");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public static void main(String[] args) {
        try {
            System.out.println("\n=== RELATÓRIO GERAL DO SISTEMA ===\n");
            Session session = HibernateUtil.getSessionFactory().openSession();

            try {
                // 1. Relatório de Clientes
                System.out.println("=== CLIENTES CADASTRADOS ===");
                System.out.println("----------------------------");
                List<Cliente> clientes = session.createQuery("from Cliente", Cliente.class).list();
                if (clientes.isEmpty()) {
                    System.out.println("Nenhum cliente cadastrado.");
                } else {
                    for (Cliente cliente : clientes) {
                        System.out.println("ID: " + cliente.getId());
                        System.out.println("Nome: " + cliente.getNome());
                        System.out.println("CPF: " + cliente.getCpf());
                        System.out.println("Telefone: " + cliente.getTelefone());
                        System.out.println("Email: " + (cliente.getEmail() != null ? cliente.getEmail() : "Não informado"));
                        System.out.println("----------------------------");
                    }
                }

                // 2. Relatório de Produtos
                System.out.println("\n=== PRODUTOS CADASTRADOS ===");
                System.out.println("----------------------------");
                List<Produto> produtos = session.createQuery("from Produto", Produto.class).list();
                if (produtos.isEmpty()) {
                    System.out.println("Nenhum produto cadastrado.");
                } else {
                    for (Produto produto : produtos) {
                        System.out.println("ID: " + produto.getId());
                        System.out.println("Nome: " + produto.getNome());
                        System.out.println("Preço: " + FORMATO_MOEDA.format(produto.getPreco()));
                        System.out.println("Estoque: " + produto.getEstoque());
                        if (produto.getDescricao() != null) {
                            System.out.println("Descrição: " + produto.getDescricao());
                        }
                        System.out.println("----------------------------");
                    }
                }

                // 3. Relatório de Comandas
                System.out.println("\n=== COMANDAS REGISTRADAS ===");
                System.out.println("----------------------------");
                List<Comanda> comandas = session.createQuery("from Comanda", Comanda.class).list();
                if (comandas.isEmpty()) {
                    System.out.println("Nenhuma comanda registrada.");
                } else {
                    for (Comanda comanda : comandas) {
                        System.out.println("ID da Comanda: " + comanda.getId());
                        System.out.println("Cliente: " + comanda.getCliente().getNome());
                        System.out.println("Data de Abertura: " + comanda.getDataAbertura().format(FORMATO_DATA));
                        if (comanda.getDataFechamento() != null) {
                            System.out.println("Data de Fechamento: " + comanda.getDataFechamento().format(FORMATO_DATA));
                        }
                        System.out.println("Status: " + (comanda.isPago() ? "PAGA" : "EM ABERTO"));
                        System.out.println("Valor Total: " + FORMATO_MOEDA.format(comanda.getValorTotal()));
                        
                        System.out.println("\nItens da Comanda:");
                        for (ItemComanda item : comanda.getItens()) {
                            System.out.printf("- %dx %s (%s cada) = %s%n",
                                item.getQuantidade(),
                                item.getProduto().getNome(),
                                FORMATO_MOEDA.format(item.getPrecoUnitario()),
                                FORMATO_MOEDA.format(item.getSubtotal())
                            );
                        }
                        System.out.println("----------------------------");
                    }
                }

                // 4. Resumo Geral
                System.out.println("\n=== RESUMO GERAL ===");
                System.out.println("Total de Clientes: " + clientes.size());
                System.out.println("Total de Produtos: " + produtos.size());
                System.out.println("Total de Comandas: " + comandas.size());

                // Cálculo do valor total de todas as comandas
                double valorTotal = comandas.stream()
                    .mapToDouble(c -> c.getValorTotal().doubleValue())
                    .sum();
                System.out.println("Valor Total em Comandas: " + FORMATO_MOEDA.format(valorTotal));

                // Comandas em aberto
                long comandasEmAberto = comandas.stream()
                    .filter(c -> !c.isPago())
                    .count();
                System.out.println("Comandas em Aberto: " + comandasEmAberto);

            } finally {
                session.close();
            }

            System.out.println("\n=== FIM DO RELATÓRIO ===");
            HibernateUtil.shutdown();

        } catch (Exception e) {
            System.err.println("Erro ao gerar relatório:");
            e.printStackTrace();
        }
    }
}

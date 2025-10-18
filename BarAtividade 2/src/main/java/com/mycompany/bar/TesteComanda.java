package com.mycompany.bar;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.model.Comanda;
import com.mycompany.bar.model.ItemComanda;
import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TesteComanda {
    public static void main(String[] args) {
        try {
            System.out.println("Iniciando teste de criação de comanda...");
            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction transaction = null;

            try {
                transaction = session.beginTransaction();

                // 1. Criando um cliente para a comanda
                Cliente cliente = new Cliente();
                cliente.setNome("Maria Oliveira");
                cliente.setCpf("987.654.321-00");
                cliente.setTelefone("(11) 98888-8888");
                session.save(cliente);
                System.out.println("Cliente criado com ID: " + cliente.getId());

                // 2. Criando alguns produtos
                Produto cerveja = new Produto();
                cerveja.setNome("Cerveja Pilsen");
                cerveja.setPreco(new BigDecimal("12.00"));
                cerveja.setEstoque(100);
                session.save(cerveja);

                Produto porcao = new Produto();
                porcao.setNome("Porção de Batatas");
                porcao.setPreco(new BigDecimal("25.00"));
                porcao.setEstoque(50);
                session.save(porcao);

                // 3. Criando a comanda
                Comanda comanda = new Comanda();
                comanda.setCliente(cliente);
                comanda.setDataAbertura(LocalDateTime.now());
                comanda.setPago(false);
                comanda.setValorTotal(BigDecimal.ZERO);
                comanda.setItens(new ArrayList<>());
                session.save(comanda);

                // 4. Adicionando itens à comanda
                // Item 1: 2 cervejas
                ItemComanda item1 = new ItemComanda();
                item1.setComanda(comanda);
                item1.setProduto(cerveja);
                item1.setQuantidade(2);
                item1.setPrecoUnitario(cerveja.getPreco());
                item1.setSubtotal(cerveja.getPreco().multiply(new BigDecimal(item1.getQuantidade())));
                session.save(item1);
                comanda.getItens().add(item1);

                // Item 2: 1 porção de batatas
                ItemComanda item2 = new ItemComanda();
                item2.setComanda(comanda);
                item2.setProduto(porcao);
                item2.setQuantidade(1);
                item2.setPrecoUnitario(porcao.getPreco());
                item2.setSubtotal(porcao.getPreco().multiply(new BigDecimal(item2.getQuantidade())));
                session.save(item2);
                comanda.getItens().add(item2);

                // 5. Atualizando o valor total da comanda
                BigDecimal valorTotal = comanda.getItens().stream()
                    .map(ItemComanda::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                comanda.setValorTotal(valorTotal);
                session.update(comanda);

                // Confirmando a transação
                transaction.commit();
                System.out.println("Comanda criada com sucesso!");
                System.out.println("ID da Comanda: " + comanda.getId());
                System.out.println("Valor Total: R$ " + comanda.getValorTotal());
                System.out.println("Quantidade de Itens: " + comanda.getItens().size());

                // Verificando os dados
                Comanda comandaSalva = session.get(Comanda.class, comanda.getId());
                System.out.println("\nDetalhes da Comanda:");
                System.out.println("Cliente: " + comandaSalva.getCliente().getNome());
                System.out.println("Data de Abertura: " + comandaSalva.getDataAbertura());
                System.out.println("Itens:");
                comandaSalva.getItens().forEach(item -> {
                    System.out.println("- " + item.getQuantidade() + "x " + item.getProduto().getNome() + 
                                     " (R$ " + item.getPrecoUnitario() + " cada) = R$ " + item.getSubtotal());
                });

            } catch (Exception e) {
                if (transaction != null) {
                    transaction.rollback();
                }
                System.err.println("Erro durante o teste:");
                e.printStackTrace();
            } finally {
                session.close();
            }

            System.out.println("Teste finalizado.");
            HibernateUtil.shutdown();

        } catch (Exception e) {
            System.err.println("Erro ao conectar ao banco de dados:");
            e.printStackTrace();
        }
    }
}

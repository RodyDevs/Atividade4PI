package com.mycompany.bar;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.model.Produto;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.math.BigDecimal;

public class TesteCadastro {
    public static void main(String[] args) {
        try {
            System.out.println("Iniciando teste de cadastro...");
            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction transaction = null;

            try {
                transaction = session.beginTransaction();

                // Criando e salvando um cliente
                Cliente cliente = new Cliente();
                cliente.setNome("João da Silva");
                cliente.setCpf("123.456.789-00");
                cliente.setTelefone("(11) 99999-9999");
                cliente.setEmail("joao@email.com");
                
                session.save(cliente);
                System.out.println("Cliente salvo com sucesso! ID: " + cliente.getId());

                // Criando e salvando um produto
                Produto produto = new Produto();
                produto.setNome("Cerveja Artesanal");
                produto.setPreco(new BigDecimal("15.90"));
                produto.setDescricao("Cerveja artesanal 500ml");
                produto.setEstoque(50);
                
                session.save(produto);
                System.out.println("Produto salvo com sucesso! ID: " + produto.getId());

                // Confirmando a transação
                transaction.commit();
                System.out.println("Transação completada com sucesso!");

                // Verificando se os dados foram salvos
                Cliente clienteSalvo = session.get(Cliente.class, cliente.getId());
                System.out.println("Cliente recuperado do banco: " + clienteSalvo.getNome());

                Produto produtoSalvo = session.get(Produto.class, produto.getId());
                System.out.println("Produto recuperado do banco: " + produtoSalvo.getNome() + " - R$ " + produtoSalvo.getPreco());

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

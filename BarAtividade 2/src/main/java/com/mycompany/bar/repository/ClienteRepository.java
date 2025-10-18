package com.mycompany.bar.repository;

import com.mycompany.bar.model.Cliente;
import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class ClienteRepository {
    private final Session session;
    
    public ClienteRepository(Session session) {
        this.session = session;
    }
    
    public void salvar(Cliente cliente) {
        Transaction transaction = null;
        try {
            // Verifica se já existe cliente com este CPF
            Cliente clienteExistente = buscarPorCPF(cliente.getCpf());
            if (clienteExistente != null) {
                throw new RuntimeException("CPF já cadastrado no sistema: " + cliente.getCpf());
            }

            transaction = session.beginTransaction();
            session.save(cliente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public Cliente buscarPorCPF(String cpf) {
        return (Cliente) session
            .createQuery("FROM Cliente WHERE cpf = :cpf")
            .setParameter("cpf", cpf)
            .uniqueResult();
    }
    
    public Cliente buscarPorId(Long id) {
        return session.get(Cliente.class, id);
    }
    
    public List<Cliente> buscarTodos() {
        return session.createQuery("FROM Cliente", Cliente.class).list();
    }
    
    public void atualizar(Cliente cliente) {
        Transaction transaction = null;
        try {
            // Verifica se existe outro cliente com o mesmo CPF
            Cliente clienteExistente = buscarPorCPF(cliente.getCpf());
            if (clienteExistente != null && !clienteExistente.getId().equals(cliente.getId())) {
                throw new RuntimeException("CPF já cadastrado para outro cliente");
            }

            transaction = session.beginTransaction();
            session.update(cliente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
    
    public void excluir(Cliente cliente) {
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            session.delete(cliente);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }
}
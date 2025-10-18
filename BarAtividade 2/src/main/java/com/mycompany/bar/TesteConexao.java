package com.mycompany.bar;

import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class TesteConexao {
    public static void main(String[] args) {
        try {
            System.out.println("Tentando conectar ao banco de dados...");
            SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
            Session session = sessionFactory.openSession();
            
            if (session != null) {
                System.out.println("Conexão estabelecida com sucesso!");
                System.out.println("Banco de dados: " + session.createNativeQuery("SELECT DATABASE()").getSingleResult());
                session.close();
            }
            
            HibernateUtil.shutdown();
            System.out.println("Conexão finalizada.");
            
        } catch (Exception e) {
            System.err.println("Erro ao conectar ao banco de dados:");
            e.printStackTrace();
        }
    }
}

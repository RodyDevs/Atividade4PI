package com.mycompany.bar.repository;

import com.mycompany.bar.model.Cliente;
import com.mycompany.bar.util.HibernateUtil;
import org.hibernate.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ClienteRepositoryTest {
    private static Session session;
    private ClienteRepository repository;
    
    @BeforeAll
    static void setUp() {
        session = HibernateUtil.getSessionFactory().openSession();
    }
    
    @BeforeEach
    void init() {
        repository = new ClienteRepository(session);
    }
    
    @Test
    void deveSalvarClienteComSucesso() {
        // Arrange
        Cliente cliente = new Cliente();
        cliente.setNome("João Silva");
        cliente.setCpf("123.456.789-00");
        cliente.setTelefone("(11) 99999-9999");
        cliente.setEmail("joao@email.com");
        
        // Act
        repository.salvar(cliente);
        
        // Assert
        assertNotNull(cliente.getId());
        Cliente clienteSalvo = repository.buscarPorId(cliente.getId());
        assertEquals("João Silva", clienteSalvo.getNome());
    }
    
    @AfterAll
    static void tearDown() {
        session.close();
        HibernateUtil.shutdown();
    }
}

package com.mycompany.bar;

import java.time.LocalDate;

public class Bar {
    public static void main(String[] args) {
        // Criando um cartão comanda
        CartaoComanda cartao = new CartaoComanda(1, "VIP");

        // Criando um cliente
        Cliente cliente = new Cliente(1, "Joao Silva", "12345678900", 
                LocalDate.of(1990, 5, 10), "11999999999", cartao);

        // Criando um funcionário
        Funcionario funcionario = new Funcionario (1, "Carlos Mendes", "98765432100", 
                "11888888888", "Rua das Flores, 100");

        // Criando uma comanda
        Comanda comanda = new Comanda(1, LocalDate.now(), "Cartao de Credito", cliente, funcionario);

        // Criando produtos
        Produto cerveja = new Produto(1, "Cerveja", 8.50, 100, "Garrafa de 600ml");
        Produto batata = new Produto(2, "Porcao de Batata", 25.00, 50, "500g de batata frita");

        // Adicionando itens à comanda
        comanda.adicionarItem(new ItemVenda(1, comanda, cerveja, 2, cerveja.getValor()));
        comanda.adicionarItem(new ItemVenda(2, comanda, batata, 1, batata.getValor()));

        // Exibindo a comanda
        comanda.exibirComanda();
    }
}
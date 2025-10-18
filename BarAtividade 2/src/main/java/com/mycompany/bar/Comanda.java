package com.mycompany.bar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Comanda {
    private int id;
    private LocalDate data;
    private String formaPagamento;
    private Cliente cliente;
    private Funcionario funcionario;
    private List<ItemVenda> itens;
    private CalculadoraTotal calculadora;

    public Comanda(int id, LocalDate data, String formaPagamento, Cliente cliente, Funcionario funcionario) {
        this.id = id;
        this.data = data;
        this.formaPagamento = formaPagamento;
        this.cliente = cliente;
        this.funcionario = funcionario;
        this.itens = new ArrayList<>();
        this.calculadora = new CalculadoraTotal(); // Inicializa a calculadora
    }

    // Adiciona um item à comanda
    public void adicionarItem(ItemVenda item) {
        itens.add(item);
    }

    // Exibe os detalhes da comanda
    public void exibirComanda() {
        System.out.println("=== Comanda ===");
        System.out.println("ID: " + id);
        System.out.println("Data: " + data);
        System.out.println("Forma de Pagamento: " + formaPagamento);
        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("Funcionário: " + funcionario.getNome());
        System.out.println("\nItens:");

        double total = 0;
        for (ItemVenda item : itens) {
            System.out.println(item);
            total += item.getValorTotal();
        }

        System.out.println("\nTotal: R$ " + total);
    }

    // Calcula o total da comanda usando a CalculadoraTotal
    public double calcularTotal() {
        return calculadora.calcular(this.itens);
    }
}

// Classe CalculadoraTotal separada
class CalculadoraTotal {
    public double calcular(List<ItemVenda> itens) {
        return itens.stream().mapToDouble(ItemVenda::getValorTotal).sum();
    }
}
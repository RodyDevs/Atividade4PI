package com.mycompany.bar;


import java.time.LocalDate;

public class Cliente {
    private int id;
    private String nome;
    private String cpf;
    private LocalDate nascimento;
    private String telefone;
    private CartaoComanda cartaoComanda;

    public Cliente(int id, String nome, String cpf, LocalDate nascimento, String telefone, CartaoComanda cartaoComanda) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.nascimento = nascimento;
        this.telefone = telefone;
        this.cartaoComanda = cartaoComanda;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public CartaoComanda getCartaoComanda() {
        return cartaoComanda;
    }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", nome='" + nome + "', cpf='" + cpf + "', nascimento=" + nascimento + 
               ", telefone='" + telefone + "', cartaoComanda=" + cartaoComanda + "}";
    }
}
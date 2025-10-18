package com.mycompany.bar;


public class Produto {
    private int id;
    private String nome;
    private double valor;
    private double estoque;
    private String descricao;

    public Produto(int id, String nome, double valor, double estoque, String descricao) {
        this.id = id;
        this.nome = nome;
        this.valor = valor;
        this.estoque = estoque;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getValor() {
        return valor;
    }

    @Override
    public String toString() {
        return "Produto{id=" + id + ", nome='" + nome + "', valor=" + valor + ", estoque=" + estoque + 
               ", descricao='" + descricao + "'}";
    }
}

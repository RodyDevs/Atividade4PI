package com.mycompany.bar;


public class Funcionario {
    private int id;
    private String nome;
    private String cpf;
    private String telefone;
    private String endereco;

    public Funcionario(int id, String nome, String cpf, String telefone, String endereco) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public String toString() {
        return "Funcionario{id=" + id + ", nome='" + nome + "', cpf='" + cpf + "', telefone='" + telefone + 
               "', endereco='" + endereco + "'}";
    }
}

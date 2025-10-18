package com.mycompany.bar;


public class ItemVenda {
    private int id;
    private Comanda comanda;
    private Produto produto;
    private int quantidade;
    private double valorUnitario;

    public ItemVenda(int id, Comanda comanda, Produto produto, int quantidade, double valorUnitario) {
        this.id = id;
        this.comanda = comanda;
        this.produto = produto;
        this.quantidade = quantidade;
        this.valorUnitario = valorUnitario;
    }

    public double getValorTotal() {
        return quantidade * valorUnitario;
    }

    @Override
    public String toString() {
        return "ItemVenda{id=" + id + ", produto=" + produto.getNome() + ", quantidade=" + quantidade + 
               ", valorUnitario=" + valorUnitario + ", valorTotal=" + getValorTotal() + "}";
    }
}
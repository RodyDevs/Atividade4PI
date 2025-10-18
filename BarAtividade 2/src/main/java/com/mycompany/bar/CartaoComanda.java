package com.mycompany.bar;


public class CartaoComanda {
    private int id;
    private String tipoCartao;

    public CartaoComanda(int id, String tipoCartao) {
        this.id = id;
        this.tipoCartao = tipoCartao;
    }

    public int getId() {
        return id;
    }

    public String getTipoCartao() {
        return tipoCartao;
    }

    @Override
    public String toString() {
        return "CartaoComanda{id=" + id + ", tipoCartao='" + tipoCartao + "'}";
    }
}

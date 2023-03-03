package br.com.bluesoft.desafiov3.desafiov3.pedido.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

/***DESAFIO - Melhorias .***/
/* Solução adicionei hashCode() e junto com a solicitação do item 3)Um desenvolvedor mais sênior revisou o nosso código
e disse que a classe Pedido não está encapsulando corretamente os itens.... Creio que ele estava se referindo ao itens
estar público e assim pode ser alterado em outra parte do código coisa que não queremos, privatizei o mesmo e criei os
métodos para a classe pedido ficar responsável por alterações */
@Entity
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "retirada_na_loja", nullable = false)
    private boolean retiradaNaLoja;

    @Column(name = "forma_pagamento", nullable = false)
    @Enumerated(EnumType.STRING)
    private FormaPagamento formaPagamento;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.PERSIST, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public boolean isRetiradaNaLoja() {
        return retiradaNaLoja;
    }

    public void setRetiradaNaLoja(boolean retiradaNaLoja) {
        this.retiradaNaLoja = retiradaNaLoja;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public void setItens(List<ItemPedido> itens) {
        this.itens = itens;
    }

    public void addItem(ItemPedido item) {
        if (item != null) {
            item.setPedido(this);
            itens.add(item);
            System.out.println(this.id);
        }
    }

    public void removeItem(ItemPedido item) {
        if (item != null) {
            itens.remove(item);
            item.setPedido(null);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Pedido)) {
            return false;
        }
        Pedido pedido = (Pedido) o;
        return Objects.equals(getId(), pedido.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, retiradaNaLoja, formaPagamento, itens);
    }

    @Override
    public String toString() {
        return "Pedido{" +
               "id=" + id +
               ", retiradaNaLoja=" + retiradaNaLoja +
               ", formaPagamento=" + formaPagamento +
               ", itens=" + itens +
               '}';
    }


}

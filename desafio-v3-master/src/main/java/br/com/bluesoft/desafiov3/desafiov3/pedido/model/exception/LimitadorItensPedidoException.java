package br.com.bluesoft.desafiov3.desafiov3.pedido.model.exception;

public class LimitadorItensPedidoException extends Exception{
    public LimitadorItensPedidoException() {
        super("Limite maximo de itens EXCEDIDO!");
    }
}

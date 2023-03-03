package br.com.bluesoft.desafiov3.desafiov3.pedido.business;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.ItemPedido;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.MovimentoEstoque;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.Pedido;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.exception.EstoqueVazioException;
import br.com.bluesoft.desafiov3.desafiov3.pedido.repository.MovimentoEstoqueRepository;

@Service
public class MovimentoEstoqueService {

    private final MovimentoEstoqueRepository movimentoEstoqueRepository;

    public MovimentoEstoqueService(MovimentoEstoqueRepository movimentoEstoqueRepository) {
        this.movimentoEstoqueRepository = movimentoEstoqueRepository;
    }

    /***DESAFIO - Melhorias: Um desenvolvedor mais sênior comentou que existe uma forma mais fácil de saber a quantidade movimentada..."*/
    /*Solução mais concisa e expressiva foi usar o método strem.*/
    @Transactional
    public void movimentarEstoquePedido(final Pedido pedido, boolean simularFalha) throws EstoqueVazioException {
        double quantidadeMovimentada = 0;

        //Mantive somente para analize
        double quantidadeMovimentadaAntiga = 0;
        for (ItemPedido item : pedido.getItens()) {
            quantidadeMovimentadaAntiga = quantidadeMovimentadaAntiga + item.getQuantidade();
            System.out.println("Forma original retornou: " + quantidadeMovimentadaAntiga);
        }
        // --

        quantidadeMovimentada = pedido.getItens().stream().mapToDouble(ItemPedido::getQuantidade).sum();
        System.out.println("Forma nova retornou: " + quantidadeMovimentada);

        MovimentoEstoque movimentoEstoque = new MovimentoEstoque();
        movimentoEstoque.setPedidoId(pedido.getId());
        movimentoEstoque.setQuantidadeReservada(quantidadeMovimentada);

        //NÃO APAGAR ESTE BLOCO DE CÓDIGO DE FALHA!!//
        //Aqui é somente uma simulação de algum problema.
        //Seja no banco, com uma comunicação via API, ou mensageria. Apenas para simular um problema ao movimentar o estoque.
        if (simularFalha) {
            simularFalha();
        }
        //

        movimentoEstoqueRepository.salvarMovimentoEstoque(movimentoEstoque);
    }

    private void simularFalha() throws EstoqueVazioException {
        throw new EstoqueVazioException();
    }

}

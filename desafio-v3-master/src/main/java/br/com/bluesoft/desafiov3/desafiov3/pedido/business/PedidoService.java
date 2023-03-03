package br.com.bluesoft.desafiov3.desafiov3.pedido.business;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.exception.LimitadorItensPedidoException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.FormaPagamento;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.ItemPedido;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.Pedido;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.exception.EstoqueVazioException;
import br.com.bluesoft.desafiov3.desafiov3.pedido.repository.PedidoRepository;
import br.com.bluesoft.desafiov3.desafiov3.pedido.web.form.ItemPedidoFormulario;
import br.com.bluesoft.desafiov3.desafiov3.pedido.web.form.PedidoFormulario;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    private final MovimentoEstoqueService movimentoEstoqueService;

    public PedidoService(PedidoRepository pedidoRepository, MovimentoEstoqueService movimentoEstoqueService) {
        this.pedidoRepository = pedidoRepository;
        this.movimentoEstoqueService = movimentoEstoqueService;
    }
    /***DESAFIO - BUG. De vez em quando, por algum motivo de integração, estamos criando um pedido sem movimentar o estoque!..."*/
    /*Solução como o método movimentarEstoquePedido() já retornava uma exception bastou utilizar a mesma para "Estourar" em caso
    de erro e assim deletando o pedido criado, pois o mesmo não movimentou estoque.*/
    public Pedido novoPedido(PedidoFormulario pedidoFormulario) throws Exception {
        Pedido pedido = new Pedido();
        pedido.setFormaPagamento(pedidoFormulario.getFormaPagamento());
        pedido.setRetiradaNaLoja(pedidoFormulario.isRetiradaNaLoja());
        gravaItens(pedidoFormulario.getItens(),pedido);

        final Pedido pedidoCriado = pedidoRepository.salvarPedido(pedido);

        try {
            movimentoEstoqueService.movimentarEstoquePedido(pedidoCriado, pedidoFormulario.isSimularFalha());
        }catch (EstoqueVazioException ex){
            deletarPedido(pedidoCriado.getId());
            throw new RuntimeException(ex);
        }

        return pedidoCriado;
    }

    public List<Pedido> listarTodos() {
        List<Pedido> lista = pedidoRepository.listarTodos();
        return lista;
    }

    public Map<FormaPagamento, Long> listarQuantidadeDePedidosPorFormaDePagamento() {
        final List<Pedido> todosOsPedidos = pedidoRepository.listarTodos();
        return agruparPedidoPorFormaDePagamento(todosOsPedidos);
    }

    /***DESAFIO - Criar o corpo do método "agruparPedidoPorFormaDePagamento..."*/
    /*Solução foi percorrer a lista de pedidos recebida como parâmetro e para cada pedido,
    obter a forma de pagamento e incrementar um contador correspondente na chave do mapa de formas de pagamento.*/
    private Map<FormaPagamento, Long> agruparPedidoPorFormaDePagamento(List<Pedido> todosOsPedidos) {
        Map<FormaPagamento, Long> totalFormaPagamento = new HashMap<>();
        todosOsPedidos.forEach(pedido -> {
            FormaPagamento pagamento = pedido.getFormaPagamento();
            totalFormaPagamento.compute(pagamento, (key, value) -> value ==null ? 1l : value + 1l);
        });

        return totalFormaPagamento;
    }

    public Pedido buscarPedido(Long pedidoId) {
        return pedidoRepository.buscarPedido(pedidoId);
    }

    public void deletarPedido(Long pedidoId) {
        final Pedido pedido = pedidoRepository.buscarPedido(pedidoId);
        pedidoRepository.deletarPedido(pedido);
    }

    /***DESAFIO - Melhorias - Não devemos criar um pedido com mais de 50 itens.***/
    /*Solução criei uma nova Exception limitadorItens que "Estoura" se a props size da list dor maior que 50 assim não
    * salvando o pedido e retornando erro.*/
    /***DESAFIO - Melhorias no código***/
    /*Separei a lógica de adição dos itens do método novoPedido() para tornar o código mais modular e facilitar a manutenção.*/
    public void gravaItens(List<ItemPedidoFormulario> itens, Pedido pedido) throws LimitadorItensPedidoException {
        if(itens.size() > 50){
            throw new LimitadorItensPedidoException();
        }else {
            for (ItemPedidoFormulario item : itens) {
                ItemPedido itemPedido = new ItemPedido();
                itemPedido.setDescricaoProduto(item.getDescricaoProduto());
                itemPedido.setQuantidade(item.getQuantidade());
                pedido.addItem(itemPedido);
            }
        }
    }
}

package br.com.bluesoft.desafiov3.desafiov3.pedido.web.controller;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.FormaPagamento;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import br.com.bluesoft.desafiov3.desafiov3.pedido.business.PedidoService;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.Pedido;
import br.com.bluesoft.desafiov3.desafiov3.pedido.model.exception.EstoqueVazioException;
import br.com.bluesoft.desafiov3.desafiov3.pedido.web.form.PedidoFormulario;
import br.com.bluesoft.desafiov3.desafiov3.pedido.web.view.PedidoView;

/***DESAFIO - Melhorias .***/
/*Solução adicionei Swagger aplicação, outras soluções que seriam interessantes seria implementar autorização e rever as
nomenclaturas para ficar de acordo com os padrões REST*/
@Api(value = "Person EndPoint", description = "Recupera informações sobre os pedidos", tags = {"Person EndPoint"})
@RestController
@RequestMapping("/pedidos")

public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @ApiOperation(value = "Cria novo Pedido")
    @PostMapping("/novo-pedido")
    public PedidoView novoPedido(@RequestBody PedidoFormulario pedidoFormulario) throws Exception {
        return new PedidoView(pedidoService.novoPedido(pedidoFormulario));
    }

    @ApiOperation(value = "Retorna todos os pedidos")
    @GetMapping("/listar-todos-pedidos")
    public List<Pedido> listarPedidos() {
        return pedidoService.listarTodos();
    }

    @ApiOperation(value = "Retorna o total de pedidos por forma de pagamento")
    @GetMapping("/listar-pedidos-pagamento")
    public Map<FormaPagamento, Long> listarPedidosFormaPagamento() {
        return pedidoService.listarQuantidadeDePedidosPorFormaDePagamento();
    }

    @ApiOperation(value = "Retorna Pedido pedido por ID")
    @GetMapping("/obterPedidoPorId/{pedidoId}")
    public ResponseEntity<?> obterPedidoPorId(@PathVariable Long pedidoId) {
        final Pedido pedido = pedidoService.buscarPedido(pedidoId);

        if (pedido == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(new PedidoView(pedido));
    }
    @ApiOperation(value = "Deleta Pedido")
    @DeleteMapping(value = "/{pedidoId}")
    public void deletarPedido(@PathVariable Long pedidoId) {
        pedidoService.deletarPedido(pedidoId);
    }



}

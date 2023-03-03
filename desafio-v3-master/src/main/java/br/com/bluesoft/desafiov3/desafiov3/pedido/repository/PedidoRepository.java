package br.com.bluesoft.desafiov3.desafiov3.pedido.repository;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.ItemPedido;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;

import br.com.bluesoft.desafiov3.desafiov3.pedido.model.Pedido;

@Repository
public class PedidoRepository {

    @PersistenceContext
    private EntityManager entityManager;

    /***DESAFIO - Bug: O DBA está reportando que os itens do pedido de compras estão sendo criados no
     * banco com a coluna de pedido_id null....."*/
    /*Solução como o pedido não havia ainda um id, após a inserção do mesmo no banco de dados
    * utilizei um for para incluir o id nos itens e persist o pedido novamente*/
    @Transactional
    public Pedido salvarPedido(Pedido pedido) {
        entityManager.persist(pedido);

        pedido.getItens().forEach(item ->{
            item.setPedido(pedido);
        });

        entityManager.persist(pedido);

        return pedido;
    }

    /***DESAFIO - Bug: Quando buscamos todos os pedidos, muitas querys estão sendo executadas no banco de produção..."*/
    /*Solução foi utilizar o comando JOIN FETCH desta forma, os itens do pedido são carregados em uma unica consulta junto
    * com os pedidos */
    public List<Pedido> listarTodos() {
        String sql = "SELECT DISTINCT p from Pedido p JOIN FETCH p.itens";

        final Query query = entityManager.createQuery(sql);

        return query.getResultList();
    }

    public Pedido buscarPedido(Long pedidoId) {
        String sql = "SELECT DISTINCT p FROM Pedido p JOIN FETCH p.itens WHERE p.id = :pedidoId";

        final Query query = entityManager.createQuery(sql);

        query.setParameter("pedidoId", pedidoId);
        try {
            return (Pedido) query.getSingleResult();
        } catch (NoResultException ex) {
            return null;
        }
    }

    /***DESAFIO - Bug: Cliente está reclamando que não consegue excluir pedido...."*/
    /*Solução estava faltando anotação @Transactional.*/
    @Transactional
    public void deletarPedido(Pedido pedido) {
        entityManager.remove(pedido);
    }

}

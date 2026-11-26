package com.baozi.store.controller;

import com.baozi.store.model.*;
import com.baozi.store.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoRepository repository;
    private final ClienteRepository clientes;
    private final ProdutoRepository produtos;
    public record DadosPedido(Long clienteId, Long produtoId, Integer quantidade) {}
    public PedidoController(PedidoRepository repository, ClienteRepository clientes, ProdutoRepository produtos) { this.repository = repository; this.clientes = clientes; this.produtos = produtos; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido criar(@RequestBody DadosPedido dados) {
        if (dados.clienteId() == null || dados.produtoId() == null || dados.quantidade() == null || dados.quantidade() <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do pedido invalidos");
        Cliente cliente = clientes.findById(dados.clienteId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente nao encontrado"));
        Produto produto = produtos.findById(dados.produtoId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto nao encontrado"));
        if (!Boolean.TRUE.equals(produto.getEstoque())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Produto indisponivel");
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setProduto(produto);
        pedido.setQuantidade(dados.quantidade());
        return repository.save(pedido);
    }

    @GetMapping
    public List<Pedido> listar() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Pedido consultar(@PathVariable Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro nao encontrado"));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        consultar(id);
        try { repository.deleteById(id); }
        catch (DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Registro vinculado a um pedido"); }
    }
}

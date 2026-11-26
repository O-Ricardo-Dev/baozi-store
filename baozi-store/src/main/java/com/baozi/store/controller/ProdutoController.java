package com.baozi.store.controller;

import com.baozi.store.model.*;
import com.baozi.store.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoRepository repository;
    public ProdutoController(ProdutoRepository repository) { this.repository = repository; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto criar(@RequestBody Produto dados) {
        if (dados.getNome() == null || dados.getNome().isBlank() || dados.getPreco() == null || dados.getPreco().signum() <= 0 || dados.getEstoque() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do produto invalidos");
        dados.setId(null);
        return repository.save(dados);
    }

    @GetMapping
    public List<Produto> listar() { return repository.findAll(); }

    @GetMapping("/{id}")
    public Produto consultar(@PathVariable Long id) {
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

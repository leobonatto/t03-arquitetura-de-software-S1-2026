package com.fag.lucasmartins.arquitetura_software.service;

import com.fag.lucasmartins.arquitetura_software.model.Produto;
import com.fag.lucasmartins.arquitetura_software.repository.ProdutoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Serviço de Produtos.
 * Responsável por orquestrar a lógica de negócio.
 * Implementa o padrão SRP (Single Responsibility Principle):
 * - Validações de regras de negócio
 * - Orquestração de operações com o modelo de domínio
 * - Interação com o repositório
 * 
 * Implementa DIP (Dependency Inversion Principle):
 * - Depende de abstrações (ProdutoRepository), não de implementações concretas
 */
@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    @Autowired
    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    /**
     * Cria e persiste um novo produto.
     * A lógica de validação e cálculo de preços é delegada ao modelo de domínio rico.
     * 
     * @param nome nome do produto
     * @param preco preço base do produto
     * @param estoque quantidade em estoque
     * @return produto criado e persistido
     */
    public Produto criarProduto(String nome, Double preco, Integer estoque) {
        // Criar o produto usando o factory method (validações acontecem aqui)
        Produto produto = Produto.criar(nome, preco, estoque);
        
        // Persistir no banco de dados
        produtoRepository.save(produto);
        
        return produto;
    }
}

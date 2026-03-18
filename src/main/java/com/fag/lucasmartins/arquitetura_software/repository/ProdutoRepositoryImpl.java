package com.fag.lucasmartins.arquitetura_software.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fag.lucasmartins.arquitetura_software.model.Produto;

/**
 * Implementação do repositório de Produtos usando JdbcTemplate.
 * Responsável exclusivamente por operações de acesso a dados.
 * 
 * Implementa SRP (Single Responsibility Principle):
 * - Apenas lógica de persistência e recuperação de dados
 * - Nenhuma lógica de negócio aqui
 * 
 * Implementa DIP (Dependency Inversion Principle):
 * - Oferece implementação concreto da interface ProdutoRepository
 * - O Service depende da interface, não desta classe
 */
@Repository
public class ProdutoRepositoryImpl implements ProdutoRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public ProdutoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Salva um produto no banco de dados.
     * 
     * @param produto produto a ser salvo
     */
    @Override
    public void save(Produto produto) {
        String sql = "INSERT INTO produto (nome, preco, preco_final, estoque) VALUES (?, ?, ?, ?)";
        
        jdbcTemplate.update(
            sql,
            produto.getNome(),
            produto.getPreco(),
            produto.getPrecoFinal(),
            produto.getEstoque()
        );
    }
}

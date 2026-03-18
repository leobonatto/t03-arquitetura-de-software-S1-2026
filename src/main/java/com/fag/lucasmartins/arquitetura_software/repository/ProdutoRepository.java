package com.fag.lucasmartins.arquitetura_software.repository;

import com.fag.lucasmartins.arquitetura_software.model.Produto;

/**
 * Interface do Repositório de Produtos.
 * Define o contrato para operações de persistência.
 * 
 * PADRÃO: Repository Pattern
 * PRINCÍPIO: DIP (Dependency Inversion Principle)
 * 
 * O Service depende desta interface abstrata, não da implementação.
 * Permitindo trocar a implementação (JDBC, JPA, NoSQL, etc) sem impactar o Service.
 */
public interface ProdutoRepository {

    /**
     * Salva um produto no banco de dados.
     * 
     * @param produto produto a ser salvo
     */
    void save(Produto produto);
}

package com.fag.lucasmartins.arquitetura_software.dto;

/**
 * DTO para requisições de criação de produtos.
 * Representa a camada View (entrada) da aplicação.
 * Responsável por validar e transportar dados do cliente para a aplicação.
 */
public class ProdutoRequestDTO {

    private String nome;
    private Double preco;
    private Integer estoque;

    // Construtor padrão para desserialização JSON
    public ProdutoRequestDTO() {
    }

    public ProdutoRequestDTO(String nome, Double preco, Integer estoque) {
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Double getPreco() {
        return preco;
    }

    public void setPreco(Double preco) {
        this.preco = preco;
    }

    public Integer getEstoque() {
        return estoque;
    }

    public void setEstoque(Integer estoque) {
        this.estoque = estoque;
    }
}

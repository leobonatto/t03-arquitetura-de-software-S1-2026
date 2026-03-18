package com.fag.lucasmartins.arquitetura_software.model;

import java.util.Objects;

/**
 * Modelo de Domínio Rico de Produto.
 * 
 * Encapsula toda a lógica de negócio relacionada a produtos:
 * - Validações de regras de negócio (Premium, Atacado)
 * - Cálculo de preços com descontos
 * - Garantia de invariantes do domínio
 * 
 * CARACTERÍSTICAS:
 * - Imutável (final fields)
 * - Factory method (criar) para construção segura
 * - Encaspulamento de lógica de negócio
 * - Sem dependências externas
 * 
 * REGRAS DE NEGÓCIO IMPLEMENTADAS:
 * 1. Produtos Premium (contém "premium" no nome) devem custar >= R$ 100,00
 * 2. Produtos com estoque >= 50 unidades recebem desconto de 10% (Atacado)
 * 3. Todos os campos são obrigatórios e validados
 */
public class Produto {

    private final String nome;
    private final double preco;
    private final int estoque;
    private final double precoFinal;

    // Construtor privado - uso exclusivo do factory method
    private Produto(String nome, double preco, int estoque, double precoFinal) {
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
        this.precoFinal = precoFinal;
    }

    /**
     * Factory method para criação segura de produtos.
     * Valida todas as regras de negócio antes de criar a instância.
     * Lança DomainException se alguma regra for violada.
     * 
     * @param nome nome do produto (não pode ser nulo ou vazio)
     * @param preco preço base (deve ser > 0)
     * @param estoque quantidade em estoque (deve ser >= 0)
     * @return nova instância de Produto válida
     * @throws DomainException se alguma validação falhar
     */
    public static Produto criar(String nome, Double preco, Integer estoque) {
        // Validar nome
        if (nome == null || nome.trim().isEmpty()) {
            throw new DomainException("Nome do produto é obrigatório");
        }
        
        // Validar preço
        if (preco == null || preco <= 0) {
            throw new DomainException("Preço do produto deve ser maior que zero");
        }
        
        // Validar estoque
        if (estoque == null || estoque < 0) {
            throw new DomainException("Estoque do produto não pode ser negativo");
        }

        String nomeNormalizado = nome.trim();
        
        // Validar regra de negócio: Produtos Premium
        boolean premium = isPremium(nomeNormalizado);
        if (premium && preco < 100.0) {
            throw new DomainException("Produtos Premium não podem custar menos de R$ 100,00.");
        }

        // Calcular preço final com desconto de atacado
        double precoFinal = aplicarDescontoAtacado(preco, estoque);

        return new Produto(nomeNormalizado, preco, estoque, precoFinal);
    }

    /**
     * Verifica se um produto é Premium.
     * Critério: Nome contém a palavra "premium" (case-insensitive)
     * 
     * @param nome nome do produto
     * @return true se é premium, false caso contrário
     */
    private static boolean isPremium(String nome) {
        return nome.toLowerCase().contains("premium");
    }

    /**
     * Aplica desconto de atacado se quantidade for >= 50 unidades.
     * Desconto: 10% do preço base.
     * 
     * @param preco preço base
     * @param estoque quantidade em estoque
     * @return preço final após aplicar desconto (se aplicável)
     */
    private static double aplicarDescontoAtacado(double preco, int estoque) {
        if (estoque >= 50) {
            return preco - (preco * 0.10); // 10% de desconto
        }
        return preco;
    }

    // Getters (apenas leitura - imutável)
    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public double getPrecoFinal() {
        return precoFinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Produto produto = (Produto) o;
        return Double.compare(produto.preco, preco) == 0 && estoque == produto.estoque && Double.compare(produto.precoFinal, precoFinal) == 0 && Objects.equals(nome, produto.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome, preco, estoque, precoFinal);
    }
}

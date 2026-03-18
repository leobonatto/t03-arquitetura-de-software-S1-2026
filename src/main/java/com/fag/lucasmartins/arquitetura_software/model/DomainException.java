package com.fag.lucasmartins.arquitetura_software.model;

/**
 * Exceção de Domínio.
 * Lançada quando há violação de regras de negócio.
 * Diferencia-se de exceções técnicas (IOException, SQLException, etc).
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}

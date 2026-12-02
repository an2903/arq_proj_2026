package com.trokr.exception;

public class TransicaoInvalidaException extends TrokrException {
    public TransicaoInvalidaException(String mensagem) {
        super("PROPOSTA_TRANSICAO_INVALIDA", mensagem);
    }
}
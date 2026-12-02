package com.trokr.exception;

public class RegraNegocioException extends TrokrException {
    public RegraNegocioException(String codigo, String mensagem) {
        super(codigo, mensagem);
    }
}
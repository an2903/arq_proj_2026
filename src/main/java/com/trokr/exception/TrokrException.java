package com.trokr.exception;

public class TrokrException extends RuntimeException {
    private final String codigo;

    protected TrokrException(String codigo, String message) {
        super(message);
        this.codigo = codigo;
    }

    public String getCodigo(){
        return codigo;

}

}

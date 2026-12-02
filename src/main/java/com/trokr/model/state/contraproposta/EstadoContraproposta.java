package com.trokr.model.state.contraproposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;

public interface EstadoContraproposta {
    
    default void enviar(Proposta proposta) {
        throw new TransicaoInvalidaException("Ação 'enviar' não é permitida no estado atual da contraproposta.");
    }

    default void aceitarParaNegociado(Proposta proposta) {
        throw new TransicaoInvalidaException("Ação 'aceitarParaNegociado' não é permitida no estado atual da contraproposta.");
    }

    default void finalizarAcordo(Proposta proposta) {
        throw new TransicaoInvalidaException(
        "Ação 'finalizarAcordo' não é permitida no estado " + proposta.getStatus() + "."
    );
    }

    default void recusar(Proposta proposta) {
        throw new TransicaoInvalidaException("Ação 'recusar' não é permitida no estado atual da contraproposta.");
    }

    default void cancelar(Proposta proposta) {
        throw new TransicaoInvalidaException("Ação 'cancelar' não é permitida no estado atual da contraproposta.");
    }
}
package com.trokr.model.state.proposta;

import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Proposta;

public interface EstadoProposta {
    
    default void solicitarHomologacao(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'solicitarHomologacao' não é permitida no estado atual."); 
    }
    default void enviarParaHomologacao(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'enviarParaHomologacao' não é permitida no estado atual."); 
    }
    default void recusarParaHomologacao(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'recusarParaHomologacao' não é permitida no estado atual."); 
    }
    default void aceitar(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'aceitar' não é permitida no estado atual."); 
    }
    default void cancelar(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'cancelar' não é permitida no estado atual."); 
    }
    default void voltar(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'voltar' não é permitida no estado atual."); 
    }
    default void enviar(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'enviar' não é permitida no estado atual."); 
    } 

    default void aceitarContraproposta(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'aceitarContraproposta' não é permitida no estado atual."); 
    }
    default void negociacaoFalhou(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'negociacaoFalhou' não é permitida no estado atual."); 
    }
    default void finalizarAcordo(Proposta proposta) { 
        throw new TransicaoInvalidaException(
        "Ação 'finalizarAcordo' não é permitida no estado " + proposta.getStatus() + "."
    );
    }
    
    default void recusar(Proposta proposta) { 
        throw new TransicaoInvalidaException("Ação 'recusar' não é permitida no estado atual."); 
    }
}
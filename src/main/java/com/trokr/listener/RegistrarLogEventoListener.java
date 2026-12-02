package com.trokr.listener;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.service.LogEventoService;

@Component
public class RegistrarLogEventoListener {

    private final LogEventoService logEventoService;

    public RegistrarLogEventoListener(LogEventoService logEventoService) {
        this.logEventoService = logEventoService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void aoConcluirTroca(TrocaConcluidaEvent evento) {
        String nomeUsuarioA = evento.getUsuarioA().getNome();
        String nomeUsuarioB = evento.getUsuarioB().getNome();

        Map<String, Object> payload = new HashMap<>();
        payload.put("propostaId", evento.getPropostaId());
        payload.put("usuarioAId", evento.getUsuarioA().getId());
        payload.put("usuarioANome", nomeUsuarioA);
        payload.put("usuarioBId", evento.getUsuarioB().getId());
        payload.put("usuarioBNome", nomeUsuarioB);

        String mensagem = String.format(
                "Troca concluída entre %s e %s (proposta %d).",
                nomeUsuarioA,
                nomeUsuarioB,
                evento.getPropostaId()
        );

        logEventoService.registrarInfo(
                "INFO_GERAL",
                "RegistrarLogEventoListener",
                mensagem,
                payload
        );
    }
}
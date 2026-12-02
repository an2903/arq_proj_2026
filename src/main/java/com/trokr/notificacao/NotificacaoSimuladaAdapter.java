package com.trokr.notificacao;

import com.trokr.exception.NotificacaoIndisponivelException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Random;

@Slf4j
@Component 
@RequiredArgsConstructor
public class NotificacaoSimuladaAdapter implements NotificacaoPort {

    private final SimulacaoNotificacao simulacao;

    @Value("${trokr.notificacao.taxa-falha:0.3}")
    private double taxaFalha;

    @Value("${trokr.notificacao.latencia-ms:150}")
    private long latenciaMs;

    private final Random random = new Random();

    @Override 
    public void notificar(Long usuarioId, String mensagem) {
        if (simulacao.foraDoAr()) {
            throw new NotificacaoIndisponivelException("Serviço de notificação fora do ar", null);
        }

        try {
            Thread.sleep(latenciaMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrompida durante a latência da notificação", e);
        }

        // Simula a falha com base na taxa configurada (ex: 30%)
        if (taxaFalha > 0 && random.nextDouble() < taxaFalha) {
            log.warn("Falha simulada no envio de notificação para o usuário {}", usuarioId);
            throw new NotificacaoIndisponivelException("Serviço temporariamente indisponível", null);
        }

        log.info("Notificação enviada com sucesso para o usuário {}: {}", usuarioId, mensagem);
    }
}
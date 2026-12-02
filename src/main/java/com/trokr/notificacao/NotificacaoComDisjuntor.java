package com.trokr.notificacao;

import com.trokr.exception.NotificacaoIndisponivelException;
import com.trokr.service.LogEventoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@RequiredArgsConstructor
public class NotificacaoComDisjuntor implements NotificacaoPort {

    private final NotificacaoPort proximo;
    private final int limiteFalhas;
    private final Duration tempoAberto;
    private final LogEventoService logEventoService;

    private int falhasSeguidas = 0;
    private Instant abertoAte = null;

    @Override
    public synchronized void notificar(Long usuarioId, String mensagem) {
        // Se estiver ABERTO e o tempo ainda NÃO passou, rejeita logo
        if (abertoAte != null && Instant.now().isBefore(abertoAte)) {
            registrarPendente(usuarioId, mensagem);
            return;
        }

        // Se o código chegou aqui e tem um 'abertoAte' (ou seja, o tempo já passou),
        // significa que estamos no estado MEIO-ABERTO, a testar a ligação.
        boolean meioAberto = abertoAte != null;

        try {
            proximo.notificar(usuarioId, mensagem); // Faz a chamada de teste
            
            if (meioAberto) {
                log.info("Disjuntor FECHADO: o serviço voltou");
            }
            
            // Sucesso! Zera o contador e anula o bloqueio
            falhasSeguidas = 0; 
            abertoAte = null;
            
        } catch (NotificacaoIndisponivelException ex) {
            // Se falhou no estado meio-aberto OU se atingiu o limite de falhas normais
            if (meioAberto || ++falhasSeguidas >= limiteFalhas) {
                abertoAte = Instant.now().plus(tempoAberto);
                log.warn("Disjuntor ABERTO até {}", abertoAte);
            }
            throw ex;
        }
    }

    private void registrarPendente(Long usuarioId, String mensagem) {
        log.warn("Disjuntor aberto: notificação para o usuário {} ficou pendente", usuarioId);
        try {
            // Usa o método registrarInfo que tens no teu LogEventoService
            logEventoService.registrarInfo(
                "NOTIFICACAO_PENDENTE", 
                "NotificacaoComDisjuntor", 
                mensagem, 
                java.util.Map.of("usuarioId", usuarioId)
            );
        } catch (Exception ex) {
            log.error("Não foi possível registrar a pendência", ex);
        }
    }

}

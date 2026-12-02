package com.trokr.notificacao;

import com.trokr.service.LogEventoService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import java.time.Duration;

@Configuration
public class NotificacaoConfig {

    @Bean 
    @Primary
    public NotificacaoPort notificacaoPort(NotificacaoSimuladaAdapter adaptador, LogEventoService logEventoService) {
        
        // 1. Configurações do Disjuntor
        int limiteFalhas = 5;
        Duration tempoAberto = Duration.ofSeconds(30);

        // 2. Monta o Disjuntor (ele envolve o adaptador)
        NotificacaoPort disjuntor = new NotificacaoComDisjuntor(
                adaptador, 
                limiteFalhas, 
                tempoAberto, 
                logEventoService
        );

        // 3. Configurações do Retry
        int maxTentativas = 3;
        long esperaInicialMs = 200L;

        // 4. Monta o Retry por fora (ele envolve o disjuntor)
        // A ordem final de execução: Quem chama -> Retry -> Disjuntor -> Adaptador
        return new NotificacaoComRetry(disjuntor, maxTentativas, esperaInicialMs);
    }
}
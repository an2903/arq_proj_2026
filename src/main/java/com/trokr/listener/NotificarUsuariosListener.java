package com.trokr.listener;

import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.notificacao.NotificacaoPort;
import com.trokr.service.LogEventoService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificarUsuariosListener {

    private final NotificacaoPort notificacaoPort;
    private final LogEventoService logEventoService;

    @EventListener
    public void aoConcluirTroca(TrocaConcluidaEvent evento) {
        System.out.println("=============================================");
        System.out.println("[NOTIFICAÇÃO] Troca concluída com sucesso!");
        System.out.println("De: " + evento.getUsuarioA().getNome() + " (Item: " + evento.getItemA().getTitulo() + ")");
        System.out.println("Para: " + evento.getUsuarioB().getNome() + " (Item: " + evento.getItemB().getTitulo() + ")");
        System.out.println("=============================================");

        String mensagem = "Sua troca foi concluída com sucesso!";

        // Notifica ambos os utilizadores
        List<Long> usuarios = List.of(evento.getUsuarioA().getId(), evento.getUsuarioB().getId());

        for (Long usuarioId : usuarios) {
            try {
                notificacaoPort.notificar(usuarioId, mensagem);
            } catch (Exception ex) {
                log.error("Notificação para o usuário {} falhou definitivamente", usuarioId, ex);
                // Aqui podes registar a falha no teu LogEventoService, se quiseres
            }
        }
    }
}
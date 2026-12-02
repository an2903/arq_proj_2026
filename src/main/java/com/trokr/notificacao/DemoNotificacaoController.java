package com.trokr.notificacao;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(
    name = "Demonstração",
    description = "Simula indisponibilidade e recuperação do serviço de notificação para testes de resiliência"
)
@ConditionalOnProperty(name = "trokr.demo.endpoints", havingValue = "true")
@RestController
@RequestMapping("/demo/notificacao")
@RequiredArgsConstructor
public class DemoNotificacaoController {

    private final SimulacaoNotificacao simulacao;

    @Operation(summary = "Simula o serviço de notificação fora do ar")
    @ApiResponse(responseCode = "200", description = "Serviço marcado como fora do ar")
    @PatchMapping("/fora-do-ar")
    public ResponseEntity<Void> derrubar() {
        simulacao.derrubar();
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Simula o serviço de notificação de volta ao ar")
    @ApiResponse(responseCode = "200", description = "Serviço marcado como disponível")
    @PatchMapping("/no-ar")
    public ResponseEntity<Void> religar() {
        simulacao.religar();
        return ResponseEntity.ok().build();
    }
}
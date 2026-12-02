package com.trokr.controller;

import com.trokr.model.LogEvento;
import com.trokr.repository.LogEventoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Logs", description = "Consulta de eventos e logs de auditoria/pendências do sistema (armazenados no MongoDB)")
@RestController
@RequestMapping("/logs")
public class LogEventoController {

    private final LogEventoRepository logEventoRepository;

    public LogEventoController(LogEventoRepository logEventoRepository) {
        this.logEventoRepository = logEventoRepository;
    }

    @Operation(
        summary = "Lista eventos de log ou filtra por tipo opcionalmente", 
        description = "Permite consultar todos os eventos registados no MongoDB ou filtrar por um tipo específico, como 'NOTIFICACAO_PENDENTE'."
    )
    @GetMapping
    public List<LogEvento> listar(
        @Parameter(
            description = "Tipo do evento de log (opcional)", 
            example = "NOTIFICACAO_PENDENTE"
        ) 
        @RequestParam(required = false) String tipo
    ) {
        if (tipo == null || tipo.trim().isEmpty()) {
            return logEventoRepository.findAll();
        }
        return logEventoRepository.findByTipo(tipo);
    }
}
package com.trokr.controller;

import java.util.List;

import com.trokr.model.Avaliacao;
import com.trokr.model.StatusAvaliacao;
import com.trokr.service.AvaliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.trokr.exception.RegraNegocioException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import com.trokr.dto.AvaliacaoRequestDTO;
import com.trokr.dto.AvaliacaoResponseDTO;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Avaliações", description = "Gestão e preenchimento de avaliações de trocas entre usuários")
@RestController
@RequestMapping("/api/avaliacoes")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    public AvaliacaoController(AvaliacaoService avaliacaoService) {
        this.avaliacaoService = avaliacaoService;
    }

    @Operation(summary = "Busca uma avaliação pelo ID")
    @ApiResponse(responseCode = "200", description = "Avaliação encontrada")
    @ApiResponse(responseCode = "404", description = "Avaliação não encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<AvaliacaoResponseDTO> buscarPorId(
            @Parameter(description = "ID da avaliação", example = "1") @PathVariable Long id) {
        Avaliacao avaliacao = avaliacaoService.buscarPorId(id);
        return ResponseEntity.ok(AvaliacaoResponseDTO.fromEntity(avaliacao));
    }

    @Operation(summary = "Lista todas as avaliações")
    @ApiResponse(responseCode = "200", description = "Lista de avaliações retornada com sucesso")
    @GetMapping
    public ResponseEntity<List<AvaliacaoResponseDTO>> listarTodas() {
        List<AvaliacaoResponseDTO> lista = avaliacaoService.listarTodas().stream()
                .map(AvaliacaoResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @Operation(summary = "Preenche e realiza a avaliação de uma troca pendente")
    @ApiResponse(responseCode = "200", description = "Avaliação realizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Avaliação não encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Avaliação já foi preenchida ou estado inválido",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}")
    public ResponseEntity<?> avaliar(
            @Parameter(description = "ID da avaliação", example = "1") @PathVariable Long id, 
            @Valid @RequestBody AvaliacaoRequestDTO dto) {
        Avaliacao avaliacao = avaliacaoService.buscarPorId(id);

        if (avaliacao.getStatus() != StatusAvaliacao.PENDENTE) {
            throw new RegraNegocioException(
                "AVALIACAO_JA_REALIZADA",
                "Esta avaliação já foi realizada."
            );
        }

        avaliacao.setNota(dto.nota());
        avaliacao.setDescricao(dto.descricao());
        avaliacao.setStatus(StatusAvaliacao.AVALIADA);

        Avaliacao salva = avaliacaoService.salvar(avaliacao);
        
        return ResponseEntity.ok(AvaliacaoResponseDTO.fromEntity(salva));
    }
}
package com.trokr.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trokr.dto.JustificativaDTO;
import com.trokr.dto.MensagemAcaoDTO;
import com.trokr.dto.PropostaRequestDTO;
import com.trokr.dto.PropostaResponseDTO;
import com.trokr.model.Proposta;
import com.trokr.service.PropostaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Propostas", description = "Gestão do ciclo de vida das propostas e negociações de troca (ações fora do estado correto respondem 409)")
@RestController
@RequestMapping("/api/propostas")
public class PropostaController {

    @Autowired
    private PropostaService propostaService;

    @Operation(summary = "Cria uma nova proposta de troca em estado inicial (Rascunho)")
    @ApiResponse(responseCode = "201", description = "Proposta criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados da requisição inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<PropostaResponseDTO> criar(@Valid @RequestBody PropostaRequestDTO dto) {
        Proposta salva = propostaService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(PropostaResponseDTO.fromEntity(salva));
    }

    @Operation(summary = "Envia a proposta para homologação")
    @ApiResponse(responseCode = "200", description = "Proposta enviada para homologação")
    @ApiResponse(responseCode = "409", description = "Transição inválida para o estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{id}/enviar-homologacao")
    public ResponseEntity<PropostaResponseDTO> enviarHomologacao(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.solicitarHomologacao(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Recusa a proposta na fase de homologação")
    @ApiResponse(responseCode = "200", description = "Homologação recusada")
    @ApiResponse(responseCode = "409", description = "Transição inválida para o estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{id}/recusar-homologacao")
    public ResponseEntity<PropostaResponseDTO> recusarHomologacao(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.recusarParaHomologacao(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Aprova a proposta e ativa a negociação")
    @ApiResponse(responseCode = "200", description = "Proposta aprovada com sucesso")
    @ApiResponse(responseCode = "409", description = "Transição inválida para o estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{id}/aprovar")
    public ResponseEntity<PropostaResponseDTO> aprovar(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.aceitar(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Envia a proposta ou contraproposta para análise")
    @ApiResponse(responseCode = "200", description = "Proposta enviada com sucesso")
    @ApiResponse(responseCode = "409", description = "Transição inválida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{id}/enviar")
    public ResponseEntity<PropostaResponseDTO> enviar(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.enviar(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Cria uma contraproposta vinculada a uma proposta existente")
    @ApiResponse(responseCode = "201", description = "Contraproposta criada com sucesso")
    @ApiResponse(responseCode = "404", description = "Proposta pai não encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Transição inválida para o estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping({"/{id}/contraproposta", "/{id}/contrapropostas"})
    public ResponseEntity<PropostaResponseDTO> criarContraproposta(
            @Parameter(description = "ID da proposta original", example = "1") @PathVariable Long id,
            @Valid @RequestBody PropostaRequestDTO dto) {
        Proposta contraproposta = propostaService.criarContraproposta(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(PropostaResponseDTO.fromEntity(contraproposta));
    }

    @Operation(summary = "Cancela a proposta ou contraproposta (exige justificativa)")
    @ApiResponse(responseCode = "200", description = "Proposta cancelada com sucesso")
    @ApiResponse(responseCode = "422", description = "Justificativa obrigatória",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Ação não permitida no estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/{id}/cancelar")
    public ResponseEntity<PropostaResponseDTO> cancelar(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id,
            @RequestBody(required = false) JustificativaDTO dto) {
        String justificativa = (dto != null) ? dto.justificativa() : null;
        Proposta proposta = propostaService.cancelar(id, justificativa);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Aceita a contraproposta enviada")
    @ApiResponse(responseCode = "200", description = "Contraproposta aceita com sucesso")
    @ApiResponse(responseCode = "409", description = "Transição inválida",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}/aceitar-contraproposta")
    public ResponseEntity<PropostaResponseDTO> aceitarContraproposta(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id,
            @RequestBody(required = false) MensagemAcaoDTO dto) {
        String texto = (dto != null) ? dto.mensagem() : null;
        Proposta proposta = propostaService.aceitarContraproposta(id, texto);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Recusa a proposta")
    @ApiResponse(responseCode = "200", description = "Proposta recusada com sucesso")
    @ApiResponse(responseCode = "409", description = "Estado incompatível para recusa",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}/recusar")
    public ResponseEntity<PropostaResponseDTO> recusar(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id,
            @RequestBody(required = false) MensagemAcaoDTO dto) {
        String texto = (dto != null) ? dto.mensagem() : null;
        Proposta proposta = propostaService.recusar(id, texto);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Finaliza a proposta / acordo")
    @ApiResponse(responseCode = "200", description = "Proposta finalizada com sucesso")
    @ApiResponse(responseCode = "409", description = "Transição inválida para o estado atual",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<PropostaResponseDTO> finalizar(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.finalizarAcordo(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Finaliza o acordo da troca (dispara eventos de notificação e conclui a negociação)")
    @ApiResponse(responseCode = "204", description = "Acordo finalizado com sucesso")
    @ApiResponse(responseCode = "409", description = "Conflito de transição ou acordo já finalizado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping("/{id}/finalizar-acordo")
    public ResponseEntity<Void> finalizarAcordo(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        propostaService.finalizarAcordo(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lista as contrapropostas vinculadas a uma proposta raiz")
    @ApiResponse(responseCode = "200", description = "Lista de contrapropostas retornada com sucesso")
    @GetMapping("/{id}/contrapropostas")
    public ResponseEntity<List<PropostaResponseDTO>> listarContrapropostas(
            @Parameter(description = "ID da proposta original", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.buscarPorId(id);
        List<PropostaResponseDTO> contrapropostas = proposta.getContrapropostas()
                .stream()
                .map(PropostaResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(contrapropostas);
    }

    @Operation(summary = "Busca os detalhes de uma proposta pelo ID")
    @ApiResponse(responseCode = "200", description = "Proposta encontrada")
    @ApiResponse(responseCode = "404", description = "Proposta não encontrada",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<PropostaResponseDTO> buscarPorId(
            @Parameter(description = "ID da proposta", example = "1") @PathVariable Long id) {
        Proposta proposta = propostaService.buscarPorId(id);
        return ResponseEntity.ok(PropostaResponseDTO.fromEntity(proposta));
    }

    @Operation(summary = "Lista todas as propostas cadastradas no sistema")
    @GetMapping
    public ResponseEntity<List<PropostaResponseDTO>> listarTodas() {
        List<PropostaResponseDTO> propostas = propostaService.listarTodas()
                .stream()
                .map(PropostaResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(propostas);
    }
}
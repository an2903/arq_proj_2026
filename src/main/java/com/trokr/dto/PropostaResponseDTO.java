package com.trokr.dto;

import com.trokr.model.Proposta;
import com.trokr.model.state.Status;
import io.swagger.v3.oas.annotations.media.Schema;

public record PropostaResponseDTO(
    @Schema(description = "ID da proposta", example = "15")
    Long id,

    @Schema(description = "ID do usuário autor da proposta", example = "5")
    Long usuarioId,

    @Schema(description = "Nome do usuário autor da proposta", example = "Elisa Prado")
    String usuarioNome,

    @Schema(description = "ID do item vinculado à proposta", example = "5")
    Long itemId,

    @Schema(description = "Título do item vinculado à proposta", example = "Revisão de currículo")
    String itemTitulo,

    @Schema(description = "Status atual da proposta no ciclo de vida", example = "NEGOCIADO")
    Status status,

    @Schema(description = "ID da proposta anterior (se for contraproposta)", example = "1")
    Long propostaAnteriorId,

    @Schema(description = "Indica se a proposta é uma contraproposta", example = "false")
    boolean ehContraproposta
) {
    public static PropostaResponseDTO fromEntity(Proposta proposta) {
        return new PropostaResponseDTO(
            proposta.getId(),
            proposta.getUsuario() != null ? proposta.getUsuario().getId() : null,
            proposta.getUsuario() != null ? proposta.getUsuario().getNome() : null,
            proposta.getItem() != null ? proposta.getItem().getId() : null,
            proposta.getItem() != null ? proposta.getItem().getTitulo() : null,
            proposta.getStatus(),
            proposta.getPropostaAnterior() != null ? proposta.getPropostaAnterior().getId() : null,
            proposta.Contraproposta()
        );
    }
}
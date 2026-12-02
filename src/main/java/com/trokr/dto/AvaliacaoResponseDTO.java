package com.trokr.dto;

import com.trokr.model.Avaliacao;
import com.trokr.model.StatusAvaliacao;
import io.swagger.v3.oas.annotations.media.Schema;

public record AvaliacaoResponseDTO(
    @Schema(description = "ID da avaliação", example = "1")
    Long id,

    @Schema(description = "ID do usuário avaliador", example = "5")
    Long avaliadorId,

    @Schema(description = "Nome do usuário avaliador", example = "Elisa Prado")
    String avaliadorNome,

    @Schema(description = "ID do usuário avaliado", example = "6")
    Long avaliadoId,

    @Schema(description = "Nome do usuário avaliado", example = "Fábio Nunes")
    String avaliadoNome,

    @Schema(description = "Status atual da avaliação", example = "AVALIADA")
    StatusAvaliacao status,

    @Schema(description = "Nota atribuída à troca (1 a 5)", example = "5")
    Integer nota,

    @Schema(description = "Comentário ou descrição da avaliação", example = "Troca concluída conforme combinado.")
    String descricao
) {
    public static AvaliacaoResponseDTO fromEntity(Avaliacao avaliacao) {
        return new AvaliacaoResponseDTO(
            avaliacao.getId(),
            avaliacao.getAvaliador().getId(),
            avaliacao.getAvaliador().getNome(),
            avaliacao.getAvaliado().getId(),
            avaliacao.getAvaliado().getNome(),
            avaliacao.getStatus(),
            avaliacao.getNota(),
            avaliacao.getDescricao()
        );
    }
}
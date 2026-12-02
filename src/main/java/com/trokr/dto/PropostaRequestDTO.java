package com.trokr.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PropostaRequestDTO(
    @Schema(
        description = "ID do usuário que está enviando a proposta",
        example = "5",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "O ID do usuário é obrigatório")
    Long usuarioId,

    @Schema(
        description = "ID do item principal ofertado na proposta",
        example = "5",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "O ID do item principal é obrigatório")
    Long itemId,

    @Schema(
        description = "Mensagem ou observação opcional da proposta",
        example = "Tenho interesse em trocar este item pela sua oferta."
    )
    String mensagem,

    @Schema(
        description = "ID da proposta anterior, quando se tratar de uma contraproposta",
        example = "15"
    )
    Long propostaAnteriorId
) {}
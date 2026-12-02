package com.trokr.dto;

import com.trokr.model.CategoriaItem;
import com.trokr.model.NivelExperiencia;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemRequestDTO {

    @Schema(
        description = "Título do item ofertado",
        example = "Revisão de currículo",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "titulo é obrigatório")
    private String titulo;

    @Schema(
        description = "Descrição detalhada do item ofertado",
        example = "Revisão completa de currículo com foco em vagas de tecnologia e feedback estruturado.",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotBlank(message = "descricao é obrigatória")
    private String descricao;

    @Schema(
        description = "ID do usuário proprietário do item",
        example = "5",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "usuarioId é obrigatório")
    private Long usuarioId;

    @Schema(
        description = "Categoria do item (determina os campos específicos aplicáveis)",
        example = "SERVICO",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @NotNull(message = "categoria é obrigatória")
    private CategoriaItem categoria;

    @Schema(
        description = "Peso em gramas (aplicável a itens do tipo PRODUTO)",
        example = "500.0"
    )
    @Positive(message = "pesoGramas deve ser maior que zero")
    private Double pesoGramas;

    @Schema(
        description = "Duração estimada em minutos (aplicável a itens do tipo SERVICO)",
        example = "60"
    )
    @Positive(message = "duracaoMinutos deve ser maior que zero")
    private Integer duracaoMinutos;

    @Schema(
        description = "Nível de experiência (aplicável a itens do tipo EXPERIENCIA)",
        example = "INTERMEDIARIO"
    )
    private NivelExperiencia nivel;
}
package com.trokr.dto;

import com.trokr.model.CategoriaItem;
import com.trokr.model.Item;
import com.trokr.model.NivelExperiencia;
import com.trokr.model.item.ItemExperiencia;
import com.trokr.model.item.ItemProduto;
import com.trokr.model.item.ItemServico;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record ItemResponseDTO(
        @Schema(description = "ID do item", example = "5")
        Long id,

        @Schema(description = "Título do item", example = "Revisão de currículo")
        String titulo,

        @Schema(description = "Descrição detalhada do item", example = "Revisão completa de currículo para vagas de tecnologia.")
        String descricao,

        @Schema(description = "ID do usuário proprietário", example = "5")
        Long usuarioId,

        @Schema(description = "Nome do usuário proprietário", example = "Elisa Prado")
        String usuarioNome,

        @Schema(description = "Data e hora de criação do item", example = "2026-11-30T19:00:00")
        LocalDateTime dataCriacao,

        @Schema(description = "Categoria do item", example = "SERVICO")
        CategoriaItem categoria,

        @Schema(description = "Peso em gramas (quando o item é PRODUTO)", example = "500.0")
        Double pesoGramas,

        @Schema(description = "Duração em minutos (quando o item é SERVICO)", example = "60")
        Integer duracaoMinutos,

        @Schema(description = "Nível de experiência (quando o item é EXPERIENCIA)", example = "INTERMEDIARIO")
        NivelExperiencia nivel
) {

    public static ItemResponseDTO fromEntity(Item item) {
        Double peso = (item instanceof ItemProduto p) ? p.getPeso() : null;
        Integer duracao = (item instanceof ItemServico s) ? s.getDuracao() : null;
        NivelExperiencia nivel = (item instanceof ItemExperiencia e) ? e.getNivel() : null;

        return new ItemResponseDTO(
                item.getId(),
                item.getTitulo(),
                item.getDescricao(),
                item.getUsuarioProprietario().getId(),
                item.getUsuarioProprietario().getNome(),
                item.getDataCriacao(),
                item.getCategoria(),
                peso,
                duracao,
                nivel
        );
    }
}
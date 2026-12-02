package com.trokr.factory;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RegraNegocioException;
import com.trokr.model.Item;
import com.trokr.model.Usuario;
import com.trokr.model.item.ItemExperiencia;
import com.trokr.model.item.ItemProduto;
import com.trokr.model.item.ItemServico;
import org.springframework.stereotype.Component;

@Component
public class ItemFactory {

    public Item criarItem(ItemRequestDTO dto, Usuario usuario) {
        String tipo = dto.getCategoria().name().toUpperCase();

        switch (tipo) {
            case "PRODUTO":
                if (dto.getDuracaoMinutos() != null || dto.getNivel() != null) {
                    throw new RegraNegocioException(
                            "ITEM_CAMPO_INCOMPATIVEL",
                            "Campos de outra categoria não são compatíveis com PRODUTO"
                    );
                }
                if (dto.getPesoGramas() == null) {
                    throw new RegraNegocioException(
                            "ITEM_DADOS_INCOMPLETOS",
                            "PRODUTO exige pesoGramas"
                    );
                }
                return ItemProduto.builder()
                        .titulo(dto.getTitulo())
                        .descricao(dto.getDescricao())
                        .usuarioProprietario(usuario)
                        .categoria(dto.getCategoria())
                        .peso(dto.getPesoGramas())
                        .build();

            case "SERVICO":
                if (dto.getPesoGramas() != null || dto.getNivel() != null) {
                    throw new RegraNegocioException(
                            "ITEM_CAMPO_INCOMPATIVEL",
                            "pesoGramas ou nivel não é compatível com SERVICO"
                    );
                }
                if (dto.getDuracaoMinutos() == null) {
                    throw new RegraNegocioException(
                            "ITEM_DADOS_INCOMPLETOS",
                            "SERVICO exige duracaoMinutos"
                    );
                }
                return ItemServico.builder()
                        .titulo(dto.getTitulo())
                        .descricao(dto.getDescricao())
                        .usuarioProprietario(usuario)
                        .categoria(dto.getCategoria())
                        .duracao(dto.getDuracaoMinutos())
                        .build();

            case "EXPERIENCIA":
                if (dto.getPesoGramas() != null || dto.getDuracaoMinutos() != null) {
                    throw new RegraNegocioException(
                            "ITEM_CAMPO_INCOMPATIVEL",
                            "Campos de outra categoria não são compatíveis com EXPERIENCIA"
                    );
                }
                if (dto.getNivel() == null) {
                    throw new RegraNegocioException(
                            "ITEM_DADOS_INCOMPLETOS",
                            "EXPERIENCIA exige nivel"
                    );
                }
                return ItemExperiencia.builder()
                        .titulo(dto.getTitulo())
                        .descricao(dto.getDescricao())
                        .usuarioProprietario(usuario)
                        .categoria(dto.getCategoria())
                        .nivel(dto.getNivel())
                        .build();

            default:
                throw new IllegalArgumentException("Categoria de item inválida: " + tipo);
        }
    }
}
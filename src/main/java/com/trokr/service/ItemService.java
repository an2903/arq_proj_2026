package com.trokr.service;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.exception.RegraNegocioException;
import com.trokr.exception.ResourceNotFoundException;
import com.trokr.factory.ItemFactory;
import com.trokr.model.Item;
import com.trokr.model.Usuario;
import com.trokr.model.item.ItemExperiencia;
import com.trokr.model.item.ItemProduto;
import com.trokr.model.item.ItemServico;
import com.trokr.repository.ItemRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final UsuarioService usuarioService;
    private final ItemFactory itemFactory;

    public List<Item> listarTodos() {
        return itemRepository.findAll();
    }

    public Item buscarPorId(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado com id " + id));
    }

    public Item criar(ItemRequestDTO dto) {
        Usuario dono = usuarioService.buscarPorId(dto.getUsuarioId());
        Item item = itemFactory.criarItem(dto, dono);
        return itemRepository.save(item);
    }

    public Item atualizar(Long id, ItemRequestDTO dto) {
        Item itemExistente = buscarPorId(id);

        if (dto.getCategoria() != null && dto.getCategoria() != itemExistente.getCategoria()) {
            throw new RegraNegocioException(
                    "ITEM_CATEGORIA_IMUTAVEL",
                    "Não é permitido alterar a categoria de um item após a criação"
            );
        }

        if (itemExistente instanceof ItemProduto p) {
            if (dto.getDuracaoMinutos() != null || dto.getNivel() != null) {
                throw new RegraNegocioException(
                        "ITEM_CAMPO_INCOMPATIVEL",
                        "Campos de outra categoria não são compatíveis com PRODUTO"
                );
            }
            if (dto.getPesoGramas() != null) {
                p.setPeso(dto.getPesoGramas());
            }
        } else if (itemExistente instanceof ItemServico s) {
            if (dto.getPesoGramas() != null || dto.getNivel() != null) {
                throw new RegraNegocioException(
                        "ITEM_CAMPO_INCOMPATIVEL",
                        "Campos de outra categoria não são compatíveis com SERVICO"
                );
            }
            if (dto.getDuracaoMinutos() != null) {
                s.setDuracao(dto.getDuracaoMinutos());
            }
        } else if (itemExistente instanceof ItemExperiencia e) {
            if (dto.getPesoGramas() != null || dto.getDuracaoMinutos() != null) {
                throw new RegraNegocioException(
                        "ITEM_CAMPO_INCOMPATIVEL",
                        "Campos de outra categoria não são compatíveis com EXPERIENCIA"
                );
            }
            if (dto.getNivel() != null) {
                e.setNivel(dto.getNivel());
            }
        }

        itemExistente.setTitulo(dto.getTitulo());
        itemExistente.setDescricao(dto.getDescricao());

        if (dto.getUsuarioId() != null) {
            Usuario dono = usuarioService.buscarPorId(dto.getUsuarioId());
            itemExistente.setUsuarioProprietario(dono);
        }

        return itemRepository.save(itemExistente);
    }

    public void remover(Long id) {
        Item item = buscarPorId(id);
        itemRepository.delete(item);
    }

    public List<Item> buscarItensDoUsuario(Long usuarioId) {
        return itemRepository.findByUsuarioProprietarioId(usuarioId);
    }

    public List<Item> buscarPorTitulo(String titulo) {
        return itemRepository.findByTituloContainingIgnoreCase(titulo);
    }

    public List<Item> buscarPorDescricao(String descricao) {
        return itemRepository.findByDescricaoContainingIgnoreCase(descricao);
    }

    public List<Item> buscarItensMaisRecentes() {
        return itemRepository.findTop5ByOrderByDataCriacaoDesc();
    }

    public List<Item> buscarItensPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return itemRepository.findByDataCriacaoBetween(inicio, fim);
    }
}
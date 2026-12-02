package com.trokr.controller;

import com.trokr.dto.ItemRequestDTO;
import com.trokr.dto.ItemResponseDTO;
import com.trokr.model.Item;
import com.trokr.service.ItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Itens", description = "Catálogo de produtos, serviços e experiências disponíveis para troca")
@RestController
@RequestMapping("/itens")
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "Lista todos os itens disponíveis")
    @GetMapping
    public List<ItemResponseDTO> listar() {
        return itemService.listarTodos().stream()
                .map(ItemResponseDTO::fromEntity)
                .toList();
    }

    @Operation(summary = "Busca um item pelo ID")
    @ApiResponse(responseCode = "200", description = "Item encontrado")
    @ApiResponse(responseCode = "404", description = "Item não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ItemResponseDTO buscarPorId(
            @Parameter(description = "ID do item", example = "1") @PathVariable Long id) {
        return ItemResponseDTO.fromEntity(itemService.buscarPorId(id));
    }

    @Operation(summary = "Cadastra um novo item usando fábricas de domínio")
    @ApiResponse(responseCode = "201", description = "Item criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "422", description = "Erro de regra de negócio nas fábricas de itens",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<ItemResponseDTO> criar(@Valid @RequestBody ItemRequestDTO dto) {
        Item salvo = itemService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ItemResponseDTO.fromEntity(salvo));
    }

    @Operation(summary = "Atualiza um item existente")
    @ApiResponse(responseCode = "200", description = "Item atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Item não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public ItemResponseDTO atualizar(
            @Parameter(description = "ID do item", example = "1") @PathVariable Long id, 
            @Valid @RequestBody ItemRequestDTO dto) {
        Item itemAtualizado = itemService.atualizar(id, dto);
        return ItemResponseDTO.fromEntity(itemAtualizado);
    }

    @Operation(summary = "Remove um item pelo ID")
    @ApiResponse(responseCode = "204", description = "Item removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Item não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID do item", example = "1") @PathVariable Long id) {
        itemService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lista todos os itens pertencentes a um usuário específico")
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Item>> listarItensDoUsuario(
            @Parameter(description = "ID do usuário", example = "1") @PathVariable Long usuarioId) {
        List<Item> itens = itemService.buscarItensDoUsuario(usuarioId);
        return ResponseEntity.ok(itens);
    }

    @Operation(summary = "Busca itens por título")
    @GetMapping("/buscar-titulo")
    public ResponseEntity<List<Item>> buscarPorTitulo(
            @Parameter(description = "Título ou parte dele", example = "Livro") @RequestParam String titulo) {
        List<Item> itens = itemService.buscarPorTitulo(titulo);
        return ResponseEntity.ok(itens);
    }

    @Operation(summary = "Busca itens por trecho na descrição")
    @GetMapping("/buscar-descricao")
    public ResponseEntity<List<Item>> buscarPorDescricao(
            @Parameter(description = "Trecho da descrição", example = "estado de novo") @RequestParam String descricao) {
        List<Item> itens = itemService.buscarPorDescricao(descricao);
        return ResponseEntity.ok(itens);
    }

    @Operation(summary = "Lista os itens adicionados recentemente")
    @GetMapping("/recentes")
    public ResponseEntity<List<Item>> listarRecentes() {
        List<Item> recentes = itemService.buscarItensMaisRecentes();
        return ResponseEntity.ok(recentes);
    }

    @Operation(summary = "Busca itens criados dentro de um intervalo de datas")
    @GetMapping("/periodo")
    public ResponseEntity<List<Item>> buscarPorPeriodo(
            @Parameter(description = "Data de início (ISO)", example = "2026-01-01T00:00:00") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(description = "Data de fim (ISO)", example = "2026-12-31T23:59:59") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        
        List<Item> itens = itemService.buscarItensPorPeriodo(inicio, fim);
        return ResponseEntity.ok(itens);
    }
}
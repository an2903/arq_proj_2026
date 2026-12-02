package com.trokr.controller;

import com.trokr.dto.UsuarioRequestDTO;
import com.trokr.dto.UsuarioResponseDTO;
import com.trokr.model.Usuario;
import com.trokr.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

@Tag(name = "Usuários", description = "Cadastro e consulta de quem participa das trocas")
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(summary = "Lista todos os usuários")
    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listarTodos().stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    @Operation(summary = "Busca um usuário pelo ID", description = "Se o ID não existir, responde 404 com um ProblemDetail.")
    @ApiResponse(responseCode = "200", description = "Usuário encontrado")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(
            @Parameter(description = "ID do usuário", example = "1") @PathVariable Long id) {
        return UsuarioResponseDTO.fromEntity(usuarioService.buscarPorId(id));
    }

    @Operation(summary = "Cadastra um novo usuário")
    @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (Bean Validation)",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setNome(dto.nome());
        usuario.setEmail(dto.email());

        Usuario salvo = usuarioService.criar(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.fromEntity(salvo));
    }

    @Operation(summary = "Atualiza um usuário existente")
    @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @PutMapping("/{id}")
    public UsuarioResponseDTO atualizar(
            @Parameter(description = "ID do usuário", example = "1") @PathVariable Long id, 
            @Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario dadosAtualizados = new Usuario();
        dadosAtualizados.setNome(dto.nome());
        dadosAtualizados.setEmail(dto.email());

        return UsuarioResponseDTO.fromEntity(usuarioService.atualizar(id, dadosAtualizados));
    }

    @Operation(summary = "Remove um usuário pelo ID")
    @ApiResponse(responseCode = "204", description = "Usuário removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(
            @Parameter(description = "ID do usuário", example = "1") @PathVariable Long id) {
        usuarioService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Busca usuários por trecho do nome")
    @GetMapping("/buscar")
    public ResponseEntity<List<Usuario>> buscarPorNome(
            @Parameter(description = "Trecho do nome", example = "Ana") @RequestParam String trecho) {
        List<Usuario> usuarios = usuarioService.buscarPorNome(trecho);
        return ResponseEntity.ok(usuarios);
    }

    @Operation(summary = "Busca um usuário pelo endereço de e-mail")
    @ApiResponse(responseCode = "404", description = "E-mail não encontrado",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/email")
    public ResponseEntity<Usuario> buscarPorEmail(
            @Parameter(description = "Endereço de e-mail", example = "ana@email.com") @RequestParam("endereco") String email) {
        Usuario usuario = usuarioService.buscarPorEmail(email);
        return ResponseEntity.ok(usuario);
    }

    @Operation(summary = "Lista os usuários cadastrados mais recentemente")
    @GetMapping("/recentes")
    public ResponseEntity<List<Usuario>> listarRecentes() {
        List<Usuario> recentes = usuarioService.buscarUsuariosMaisRecentes();
        return ResponseEntity.ok(recentes);
    }

    @Operation(summary = "Verifica se um e-mail já existe cadastrado")
    @GetMapping("/existe")
    public boolean everificarEmailExiste(
            @Parameter(description = "E-mail a verificar", example = "ana@email.com") @RequestParam String email) {
        return usuarioService.verificarEmailExiste(email);
    }
}
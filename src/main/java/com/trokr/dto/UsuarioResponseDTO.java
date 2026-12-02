package com.trokr.dto;

import com.trokr.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        @Schema(description = "ID do usuário", example = "5")
        Long id,

        @Schema(description = "Nome completo do usuário", example = "Elisa Prado")
        String nome,

        @Schema(description = "Endereço de e-mail do usuário", example = "elisa.prado@exemplo.com")
        String email,

        @Schema(description = "Data e hora de cadastro do usuário", example = "2026-11-30T18:30:00")
        LocalDateTime dataCriacao,

        @Schema(description = "Saldo atual de créditos do usuário", example = "100")
        Integer saldoCreditos
) {

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getDataCriacao(),
                usuario.getSaldoCreditos()
        );
    }
}
package com.trokr.repository;

import com.trokr.model.Usuario;

import java.util.Optional;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Uso direto do Spring Data JPA, sem interface/abstração genérica de
// repositório por cima — não há necessidade disso ainda.
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail (String email);
    List<Usuario> findByNomeContainingIgnoreCase(String trecho);
    List<Usuario> findTop5ByOrderByDataCriacaoDesc();

    @Modifying
    @Query("UPDATE Usuario u SET u.saldoCreditos = u.saldoCreditos + :valor WHERE u.id = :id")
    int adicionarCreditos(@Param("id") Long id, @Param("valor") int valor);
}



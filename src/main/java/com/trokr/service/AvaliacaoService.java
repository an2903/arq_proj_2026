package com.trokr.service;

import java.util.List;

import com.trokr.exception.ResourceNotFoundException;
import com.trokr.model.Avaliacao;
import com.trokr.repository.AvaliacaoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;

    public AvaliacaoService(AvaliacaoRepository avaliacaoRepository) {
        this.avaliacaoRepository = avaliacaoRepository;
    }

    public Avaliacao buscarPorId(Long id) {
    return avaliacaoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Avaliação não encontrada com o ID: " + id
            ));
}

    public List<Avaliacao> listarTodas() {
        return avaliacaoRepository.findAll();
    }

    @Transactional
    public Avaliacao salvar(Avaliacao avaliacao) {
        return avaliacaoRepository.save(avaliacao);
    }
    
}
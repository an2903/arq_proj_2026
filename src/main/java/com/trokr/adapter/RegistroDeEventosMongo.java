package com.trokr.adapter;

import org.springframework.stereotype.Component;
import java.util.List;
import com.trokr.repository.LogEventoRepository;

@Component
public class RegistroDeEventosMongo implements RegistroDeEventos {
    private final LogEventoRepository mongoRepository;

    public RegistroDeEventosMongo(LogEventoRepository mongoRepository) {
        this.mongoRepository = mongoRepository;
    }

    @Override
    public void registrar(String tipo, String mensagem, Object payload) {
        // A tua lógica para criar o documento e fazer mongoRepository.insert()
    }

    @Override
    public List<Object> buscarPorTipo(String tipo) {
        // A tua lógica para buscar no mongoRepository
        return List.of(); 
    }
}

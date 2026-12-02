package com.trokr.listener;


import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.model.Usuario;
import com.trokr.repository.UsuarioRepository;
import com.trokr.service.CalculadoraCreditoService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component 
@RequiredArgsConstructor 
public class AtribuirCreditosListener {
     
    private final CalculadoraCreditoService calculadora;
    private final UsuarioRepository usuarioRepository;

    @EventListener 
    public void aoConcluirTroca(TrocaConcluidaEvent evento) {
        // 1. Calcula o valor exato dos créditos usando a sua Strategy
        int creditosParaA = calculadora.calcular(evento.getItemA());
        int creditosParaB = calculadora.calcular(evento.getItemB());

        // 2. Aciona o banco de dados para somar atamicamente
        usuarioRepository.adicionarCreditos(evento.getUsuarioA().getId(), creditosParaA);
        usuarioRepository.adicionarCreditos(evento.getUsuarioB().getId(), creditosParaB);
    }
}

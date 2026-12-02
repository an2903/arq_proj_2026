package com.trokr.event;

import com.trokr.model.Usuario;
import com.trokr.model.Item;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class TrocaConcluidaEvent {
    private final Long propostaId;
    private final Usuario usuarioA;
    private final Usuario usuarioB;
    private final Item itemA;
    private final Item itemB;
    private final LocalDateTime dataConclusao;
}
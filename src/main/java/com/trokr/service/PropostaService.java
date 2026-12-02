package com.trokr.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trokr.config.AtrasoDemo;
import com.trokr.dto.PropostaRequestDTO;
import com.trokr.event.TrocaConcluidaEvent;
import com.trokr.exception.RegraNegocioException;
import com.trokr.exception.ResourceNotFoundException;
import com.trokr.exception.TransicaoInvalidaException;
import com.trokr.model.Item;
import com.trokr.model.Proposta;
import com.trokr.model.Usuario;
import com.trokr.model.state.Status;
import com.trokr.repository.PropostaRepository;

import lombok.RequiredArgsConstructor;

/**
 * <<Facade>>`
 * Este serviço atua como uma Facade no sistema Trokr.
 * Ele coordena o fluxo de finalizar a negociação conectando 3 peças principais:
 * 1. O Repositório (JPA)
 * 2. As Entidades e o State Pattern (para validar regras e mudar estados)
 * 3. O Event Publisher (Observer Pattern) para disparar notificações pós-troca.
 *
 * Deliberadamente, nenhuma regra de transição de estado ou cálculo de créditos
 * foi escrita dentro deste serviço, mantendo-o apenas como um orquestrador.
 */
@Service
@RequiredArgsConstructor
public class PropostaService {

    private final PropostaRepository propostaRepository;
    private final UsuarioService usuarioService;
    private final ItemService itemService;
    private final ApplicationEventPublisher eventPublisher;

    private final AtrasoDemo atrasoDemo;

    public Proposta buscarPorId(Long id) {
        return propostaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Proposta não encontrada com o ID: " + id
                ));
    }

    public List<Proposta> listarTodas() {
        return propostaRepository.findAll();
    }

    @Transactional
    public Proposta criar(PropostaRequestDTO dto) {
        Usuario usuario = usuarioService.buscarPorId(dto.usuarioId());
        Item item = itemService.buscarPorId(dto.itemId());

        Long donoItemId = item.getUsuarioProprietario().getId();
        if (!donoItemId.equals(usuario.getId())) {
            throw new RegraNegocioException(
                    "ITEM_DE_OUTRO_USUARIO",
                    "O item informado não pertence ao usuário que está criando a proposta."
            );
        }

        Proposta proposta = new Proposta();
        proposta.setUsuario(usuario);
        proposta.setItem(item);

        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta criarContraproposta(Long propostaPaiId, PropostaRequestDTO dto) {
        Proposta propostaPai = buscarPorId(propostaPaiId);

        if (propostaPai.getStatus() != Status.ATIVA) {
            throw new TransicaoInvalidaException(
                    "Só é possível criar contraproposta para uma proposta raiz ATIVA."
            );
        }

        Usuario usuario = usuarioService.buscarPorId(dto.usuarioId());
        Item item = itemService.buscarPorId(dto.itemId());

        if (propostaPai.getUsuario().getId().equals(usuario.getId())) {
            throw new RegraNegocioException(
                    "CONTRAPROPOSTA_NA_PROPRIA_PROPOSTA",
                    "O autor da proposta raiz não pode enviar uma contraproposta para si mesmo."
            );
        }

        if (!item.getUsuarioProprietario().getId().equals(usuario.getId())) {
            throw new RegraNegocioException(
                    "ITEM_DE_OUTRO_USUARIO",
                    "O item ofertado na contraproposta não pertence ao usuário informado."
            );
        }

        Proposta contraproposta = new Proposta();
        contraproposta.setPropostaAnterior(propostaPai);
        contraproposta.setUsuario(usuario);
        contraproposta.setItem(item);

        return propostaRepository.save(contraproposta);
    }

    @Transactional
    public Proposta solicitarHomologacao(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.solicitarHomologacao();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta enviar(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.enviar();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta aceitar(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.aceitar();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta aceitarContraproposta(Long id, String mensagem) {
        Proposta proposta = buscarPorId(id);
        if (mensagem != null && !mensagem.isBlank()) {
            proposta.setMensagem(mensagem);
        }
        proposta.aceitarContraproposta();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta recusar(Long id, String mensagem) {
        Proposta proposta = buscarPorId(id);
        proposta.setMensagem(mensagem);
        proposta.recusar();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta recusarParaHomologacao(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.recusarParaHomologacao();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta cancelar(Long id, String justificativa) {
        if (justificativa == null || justificativa.isBlank()) {
            throw new RegraNegocioException(
                    "JUSTIFICATIVA_OBRIGATORIA",
                    "A justificativa é obrigatória para cancelar a proposta."
            );
        }
        Proposta proposta = buscarPorId(id);
        proposta.setMensagem(justificativa);
        proposta.cancelar();
        return propostaRepository.save(proposta);
    }

    @Transactional
    public Proposta cancelar(Long id) {
        return cancelar(id, "Cancelamento solicitado.");
    }

    @Transactional
    public Proposta finalizarAcordo(Long id) {
        Proposta proposta = buscarPorId(id);
        proposta.finalizarAcordo();
        atrasoDemo.aplicar();

        Proposta raizRelacionada = resolverRaizDaTroca(proposta);
        Proposta contrapropostaRelacionada = resolverContrapropostaDaTroca(proposta);

        if (contrapropostaRelacionada != null && contrapropostaRelacionada != proposta) {
            if (contrapropostaRelacionada.getStatus() != Status.FINALIZADO_CONTRA) {
                contrapropostaRelacionada.finalizarAcordo();
                propostaRepository.save(contrapropostaRelacionada);
            }
        }

        if (raizRelacionada != null && raizRelacionada != proposta) {
            if (raizRelacionada.getStatus() != Status.FINALIZADO) {
                raizRelacionada.finalizarAcordo();
                propostaRepository.save(raizRelacionada);
            }
        }

        Proposta salva = propostaRepository.save(proposta);

        TrocaConcluidaEvent evento = construirEventoDeTrocaConcluida(salva, raizRelacionada, contrapropostaRelacionada);
        eventPublisher.publishEvent(evento);

        return salva;
    }

    private Proposta resolverRaizDaTroca(Proposta proposta) {
        return proposta.getPropostaAnterior() != null ? proposta.getPropostaAnterior() : proposta;
    }

    private Proposta resolverContrapropostaDaTroca(Proposta proposta) {
        if (proposta.getPropostaAnterior() != null) {
            return proposta;
        }
        if (proposta.getContrapropostas() == null) {
            return null;
        }
        return proposta.getContrapropostas().stream()
                .filter(c -> c.getStatus() == Status.NEGOCIADO_CONTRA
                        || c.getStatus() == Status.FINALIZADO_CONTRA)
                .findFirst()
                .orElse(null);
    }

    private TrocaConcluidaEvent construirEventoDeTrocaConcluida(
            Proposta propostaAcionada,
            Proposta raiz,
            Proposta contrapropostaAceita) {

        Proposta propostaOriginal = raiz != null ? raiz : propostaAcionada;
        Usuario usuarioDestino = contrapropostaAceita != null
                ? contrapropostaAceita.getUsuario()
                : propostaOriginal.getUsuario();
        Item itemDestino = contrapropostaAceita != null
                ? contrapropostaAceita.getItem()
                : propostaOriginal.getItem();

        return new TrocaConcluidaEvent(
                propostaOriginal.getId(),
                propostaOriginal.getUsuario(),
                usuarioDestino,
                propostaOriginal.getItem(),
                itemDestino,
                LocalDateTime.now()
        );
    }
}
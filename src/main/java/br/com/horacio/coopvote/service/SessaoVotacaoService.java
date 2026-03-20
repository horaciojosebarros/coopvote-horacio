package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.entity.SessaoVotacao;
import br.com.horacio.coopvote.domain.enums.StatusSessao;
import br.com.horacio.coopvote.domain.repository.SessaoVotacaoRepository;
import br.com.horacio.coopvote.dto.request.AbrirSessaoRequest;
import br.com.horacio.coopvote.dto.response.SessaoResponse;
import br.com.horacio.coopvote.exception.ClosedSessionException;
import br.com.horacio.coopvote.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Serviço responsável pela abertura e consulta de sessões de votação.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Service
public class SessaoVotacaoService {

    private static final Logger log = LoggerFactory.getLogger(SessaoVotacaoService.class);
    private static final int DURACAO_PADRAO_SEGUNDOS = 60;

    private final SessaoVotacaoRepository sessaoVotacaoRepository;
    private final PautaService pautaService;

    public SessaoVotacaoService(SessaoVotacaoRepository sessaoVotacaoRepository, PautaService pautaService) {
        this.sessaoVotacaoRepository = sessaoVotacaoRepository;
        this.pautaService = pautaService;
    }

    @Transactional
    public SessaoResponse abrirSessao(Long pautaId, AbrirSessaoRequest request) {
        Pauta pauta = pautaService.buscarEntidade(pautaId);

        sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(pautaId)
                .ifPresent(sessao -> {
                    if (isOpen(sessao)) {
                        throw new ClosedSessionException("Já existe uma sessão aberta para a pauta " + pautaId + ".");
                    }
                });

        int duracaoSegundos = request != null && request.getDuracaoSegundos() != null
                ? request.getDuracaoSegundos()
                : DURACAO_PADRAO_SEGUNDOS;

        LocalDateTime abertaEm = LocalDateTime.now();
        LocalDateTime fechaEm = abertaEm.plusSeconds(duracaoSegundos);

        SessaoVotacao sessao = new SessaoVotacao(pauta, abertaEm, fechaEm, StatusSessao.ABERTA);
        SessaoVotacao salva = sessaoVotacaoRepository.save(sessao);

        log.info("Sessão aberta com sucesso. pautaId={}, sessaoId={}, fechaEm={}", pautaId, salva.getId(), salva.getFechaEm());
        return toResponse(salva);
    }

    @Transactional
    public SessaoResponse consultarSessao(Long pautaId) {
        SessaoVotacao sessao = sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(pautaId)
                .orElseThrow(() -> new NotFoundException("Nenhuma sessão foi encontrada para a pauta " + pautaId + "."));

        refreshStatusIfExpired(sessao);
        return toResponse(sessao);
    }

    @Transactional
    public SessaoVotacao buscarSessaoAbertaParaPauta(Long pautaId) {
        SessaoVotacao sessao = sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(pautaId)
                .orElseThrow(() -> new NotFoundException("Nenhuma sessão foi encontrada para a pauta " + pautaId + "."));

        refreshStatusIfExpired(sessao);
        if (!isOpen(sessao)) {
            throw new ClosedSessionException("A sessão da pauta " + pautaId + " está encerrada.");
        }
        return sessao;
    }

    @Transactional
    public SessaoVotacao buscarUltimaSessaoDaPauta(Long pautaId) {
        SessaoVotacao sessao = sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(pautaId)
                .orElseThrow(() -> new NotFoundException("Nenhuma sessão foi encontrada para a pauta " + pautaId + "."));
        refreshStatusIfExpired(sessao);
        return sessao;
    }

    private void refreshStatusIfExpired(SessaoVotacao sessao) {
        if (sessao.getStatus() == StatusSessao.ABERTA && LocalDateTime.now().isAfter(sessao.getFechaEm())) {
            sessao.setStatus(StatusSessao.ENCERRADA);
            sessaoVotacaoRepository.save(sessao);
            log.info("Sessão encerrada automaticamente por expiração. sessaoId={}", sessao.getId());
        }
    }

    private boolean isOpen(SessaoVotacao sessao) {
        return sessao.getStatus() == StatusSessao.ABERTA && !LocalDateTime.now().isAfter(sessao.getFechaEm());
    }

    private SessaoResponse toResponse(SessaoVotacao sessao) {
        long duracaoSegundos = Duration.between(sessao.getAbertaEm(), sessao.getFechaEm()).getSeconds();
        return new SessaoResponse(
                sessao.getId(),
                sessao.getPauta().getId(),
                sessao.getStatus(),
                sessao.getAbertaEm(),
                sessao.getFechaEm(),
                duracaoSegundos
        );
    }
}

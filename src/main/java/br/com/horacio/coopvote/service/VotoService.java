package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.client.AssociadoVotingPermissionGateway;
import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.entity.SessaoVotacao;
import br.com.horacio.coopvote.domain.entity.Voto;
import br.com.horacio.coopvote.domain.enums.OpcaoVoto;
import br.com.horacio.coopvote.domain.enums.ResultadoVotacao;
import br.com.horacio.coopvote.domain.repository.VotoRepository;
import br.com.horacio.coopvote.dto.request.RegistrarVotoRequest;
import br.com.horacio.coopvote.dto.response.ResultadoVotacaoResponse;
import br.com.horacio.coopvote.dto.response.VotoResponse;
import br.com.horacio.coopvote.exception.DuplicateVoteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Serviço responsável pelo registro de votos e apuração.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Service
public class VotoService {

    private static final Logger log = LoggerFactory.getLogger(VotoService.class);

    private final VotoRepository votoRepository;
    private final PautaService pautaService;
    private final SessaoVotacaoService sessaoVotacaoService;
    private final AssociadoVotingPermissionGateway associadoVotingPermissionGateway;

    public VotoService(VotoRepository votoRepository,
                       PautaService pautaService,
                       SessaoVotacaoService sessaoVotacaoService,
                       AssociadoVotingPermissionGateway associadoVotingPermissionGateway) {
        this.votoRepository = votoRepository;
        this.pautaService = pautaService;
        this.sessaoVotacaoService = sessaoVotacaoService;
        this.associadoVotingPermissionGateway = associadoVotingPermissionGateway;
    }

    @Transactional
    public VotoResponse registrarVoto(Long pautaId, RegistrarVotoRequest request) {
        Pauta pauta = pautaService.buscarEntidade(pautaId);
        SessaoVotacao sessao = sessaoVotacaoService.buscarSessaoAbertaParaPauta(pautaId);

        if (votoRepository.existsByPautaIdAndAssociadoId(pautaId, request.getAssociadoId())) {
            throw new DuplicateVoteException("O associado já votou nesta pauta.");
        }

        associadoVotingPermissionGateway.validate(request.getCpf());

        Voto voto = new Voto(
                pauta,
                sessao,
                request.getAssociadoId(),
                request.getCpf(),
                request.getVoto(),
                LocalDateTime.now()
        );

        try {
            Voto salvo = votoRepository.save(voto);
            log.info("Voto registrado com sucesso. pautaId={}, associadoId={}, voto={}",
                    pautaId, request.getAssociadoId(), request.getVoto());
            return toResponse(salvo);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateVoteException("O associado já votou nesta pauta.");
        }
    }

    @Transactional(readOnly = true)
    public ResultadoVotacaoResponse consultarResultado(Long pautaId) {
        Pauta pauta = pautaService.buscarEntidade(pautaId);
        SessaoVotacao sessao = sessaoVotacaoService.buscarUltimaSessaoDaPauta(pautaId);

        long totalSim = votoRepository.countByPautaIdAndOpcao(pautaId, OpcaoVoto.SIM);
        long totalNao = votoRepository.countByPautaIdAndOpcao(pautaId, OpcaoVoto.NAO);
        long totalVotos = totalSim + totalNao;

        ResultadoVotacao resultado;
        if (totalSim > totalNao) {
            resultado = ResultadoVotacao.APROVADA;
        } else if (totalNao > totalSim) {
            resultado = ResultadoVotacao.REJEITADA;
        } else {
            resultado = ResultadoVotacao.EMPATE;
        }

        return new ResultadoVotacaoResponse(
                pauta.getId(),
                pauta.getTitulo(),
                sessao.getStatus(),
                totalSim,
                totalNao,
                totalVotos,
                resultado
        );
    }

    private VotoResponse toResponse(Voto voto) {
        return new VotoResponse(
                voto.getId(),
                voto.getPauta().getId(),
                voto.getSessao().getId(),
                voto.getAssociadoId(),
                voto.getCpf(),
                voto.getOpcao(),
                voto.getVotadoEm()
        );
    }
}

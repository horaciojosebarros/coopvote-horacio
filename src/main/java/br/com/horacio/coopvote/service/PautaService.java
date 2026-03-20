package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.repository.PautaRepository;
import br.com.horacio.coopvote.dto.request.CriarPautaRequest;
import br.com.horacio.coopvote.dto.response.PautaResponse;
import br.com.horacio.coopvote.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviço responsável pelas operações de pauta.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Service
public class PautaService {

    private static final Logger log = LoggerFactory.getLogger(PautaService.class);

    private final PautaRepository pautaRepository;

    public PautaService(PautaRepository pautaRepository) {
        this.pautaRepository = pautaRepository;
    }

    @Transactional
    public PautaResponse criarPauta(CriarPautaRequest request) {
        Pauta pauta = new Pauta(request.getTitulo(), request.getDescricao(), LocalDateTime.now());
        Pauta salvo = pautaRepository.save(pauta);
        log.info("Pauta criada com sucesso. id={}, titulo={}", salvo.getId(), salvo.getTitulo());
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<PautaResponse> listarPautas() {
        return pautaRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PautaResponse buscarPauta(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Pauta buscarEntidade(Long id) {
        return pautaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pauta não encontrada para o id " + id + "."));
    }

    private PautaResponse toResponse(Pauta pauta) {
        return new PautaResponse(pauta.getId(), pauta.getTitulo(), pauta.getDescricao(), pauta.getCreatedAt());
    }
}

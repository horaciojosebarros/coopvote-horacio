package br.com.horacio.coopvote.domain.repository;

import br.com.horacio.coopvote.domain.entity.SessaoVotacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositório de sessões de votação.
 *
 * @author Horacio Barros
 */
public interface SessaoVotacaoRepository extends JpaRepository<SessaoVotacao, Long> {

    Optional<SessaoVotacao> findTopByPautaIdOrderByAbertaEmDesc(Long pautaId);
}

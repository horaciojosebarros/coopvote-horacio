package br.com.horacio.coopvote.domain.repository;

import br.com.horacio.coopvote.domain.entity.Voto;
import br.com.horacio.coopvote.domain.enums.OpcaoVoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositório de votos.
 *
 * @author Horacio Barros
 */
public interface VotoRepository extends JpaRepository<Voto, Long> {

    boolean existsByPautaIdAndAssociadoId(Long pautaId, String associadoId);

    @Query("select count(v) from Voto v where v.pauta.id = :pautaId and v.opcao = :opcao")
    long countByPautaIdAndOpcao(@Param("pautaId") Long pautaId, @Param("opcao") OpcaoVoto opcao);
}

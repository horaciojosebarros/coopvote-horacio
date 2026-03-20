package br.com.horacio.coopvote.domain.repository;

import br.com.horacio.coopvote.domain.entity.Pauta;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de pauta.
 *
 * @author Horacio Barros
 */
public interface PautaRepository extends JpaRepository<Pauta, Long> {
}

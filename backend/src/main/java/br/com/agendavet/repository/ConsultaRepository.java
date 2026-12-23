package br.com.agendavet.repository;

import br.com.agendavet.domain.Consulta;
import br.com.agendavet.domain.StatusConsulta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long>, JpaSpecificationExecutor<Consulta> {

    @Override
    @EntityGraph(attributePaths = {"animal.tutor", "veterinario"})
    Page<Consulta> findAll(Specification<Consulta> filtro, Pageable pagina);

    @Query("""
            select count(c) > 0 from Consulta c
            where c.veterinario.id = :veterinarioId and c.status <> br.com.agendavet.domain.StatusConsulta.CANCELADA
              and c.inicio < :fim and c.fim > :inicio and (:ignorarId is null or c.id <> :ignorarId)
            """)
    boolean veterinarioOcupado(Long veterinarioId, Instant inicio, Instant fim, Long ignorarId);

    @Query("""
            select count(c) > 0 from Consulta c
            where c.animal.id = :animalId and c.status <> br.com.agendavet.domain.StatusConsulta.CANCELADA
              and c.inicio < :fim and c.fim > :inicio and (:ignorarId is null or c.id <> :ignorarId)
            """)
    boolean animalOcupado(Long animalId, Instant inicio, Instant fim, Long ignorarId);

    @Query("""
            select c.status as status, count(c) as total from Consulta c
            where c.inicio >= :de and c.inicio < :ate group by c.status
            """)
    List<TotalPorStatus> contarPorStatus(Instant de, Instant ate);

    interface TotalPorStatus {
        StatusConsulta getStatus();

        long getTotal();
    }
}

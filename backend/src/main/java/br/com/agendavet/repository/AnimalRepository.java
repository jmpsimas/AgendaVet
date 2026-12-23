package br.com.agendavet.repository;

import br.com.agendavet.domain.Animal;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    @EntityGraph(attributePaths = "tutor")
    Page<Animal> findByNomeContainingIgnoreCase(String nome, Pageable pagina);

    @EntityGraph(attributePaths = "tutor")
    Page<Animal> findByTutorIdAndNomeContainingIgnoreCase(Long tutorId, String nome, Pageable pagina);

    /** Serializa agendamentos simultâneos do mesmo animal. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Animal a where a.id = :id")
    Optional<Animal> buscarComBloqueio(Long id);
}

package br.com.agendavet.repository;

import br.com.agendavet.domain.Veterinario;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {

    Page<Veterinario> findByNomeContainingIgnoreCase(String nome, Pageable pagina);

    Page<Veterinario> findByNomeContainingIgnoreCaseAndEspecialidadesId(
            String nome, Long especialidadeId, Pageable pagina);

    boolean existsByCrmvIgnoreCase(String crmv);

    boolean existsByCrmvIgnoreCaseAndIdNot(String crmv, Long id);

    /** Serializa agendamentos simultâneos do mesmo veterinário. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Veterinario v where v.id = :id")
    Optional<Veterinario> buscarComBloqueio(Long id);
}

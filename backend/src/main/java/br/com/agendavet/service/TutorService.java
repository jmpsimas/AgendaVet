package br.com.agendavet.service;

import br.com.agendavet.domain.Tutor;
import br.com.agendavet.dto.TutorRequest;
import br.com.agendavet.dto.TutorResponse;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import br.com.agendavet.repository.TutorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TutorService {

    private final TutorRepository tutores;

    public TutorService(TutorRepository tutores) {
        this.tutores = tutores;
    }

    public Page<TutorResponse> buscar(String nome, Pageable pagina) {
        return tutores.findByNomeContainingIgnoreCase(nome == null ? "" : nome.strip(), pagina)
                .map(TutorResponse::de);
    }

    public TutorResponse obter(Long id) {
        return TutorResponse.de(exigir(id));
    }

    @Transactional
    public TutorResponse cadastrar(TutorRequest dados) {
        if (tutores.existsByEmailIgnoreCase(dados.email().strip())) {
            throw new ConflitoException("Já existe um tutor com este e-mail.");
        }
        return TutorResponse.de(tutores.save(new Tutor(dados.nome(), dados.email(), dados.telefone())));
    }

    @Transactional
    public TutorResponse atualizar(Long id, TutorRequest dados) {
        Tutor tutor = exigir(id);
        if (tutores.existsByEmailIgnoreCaseAndIdNot(dados.email().strip(), id)) {
            throw new ConflitoException("Já existe um tutor com este e-mail.");
        }
        tutor.atualizar(dados.nome(), dados.email(), dados.telefone());
        return TutorResponse.de(tutor);
    }

    private Tutor exigir(Long id) {
        return tutores.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tutor não encontrado."));
    }
}

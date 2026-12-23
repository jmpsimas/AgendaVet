package br.com.agendavet.service;

import br.com.agendavet.domain.Especialidade;
import br.com.agendavet.domain.Veterinario;
import br.com.agendavet.dto.*;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import br.com.agendavet.repository.EspecialidadeRepository;
import br.com.agendavet.repository.VeterinarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class VeterinarioService {

    private final VeterinarioRepository veterinarios;
    private final EspecialidadeRepository especialidades;

    public VeterinarioService(VeterinarioRepository veterinarios, EspecialidadeRepository especialidades) {
        this.veterinarios = veterinarios;
        this.especialidades = especialidades;
    }

    public Page<VeterinarioResponse> buscar(String nome, Long especialidadeId, Pageable pagina) {
        String trecho = nome == null ? "" : nome.strip();
        Page<Veterinario> encontrados = especialidadeId == null
                ? veterinarios.findByNomeContainingIgnoreCase(trecho, pagina)
                : veterinarios.findByNomeContainingIgnoreCaseAndEspecialidadesId(trecho, especialidadeId, pagina);
        return encontrados.map(VeterinarioResponse::de);
    }

    public VeterinarioResponse obter(Long id) {
        return VeterinarioResponse.de(exigir(id));
    }

    @Transactional
    public VeterinarioResponse cadastrar(VeterinarioRequest dados) {
        if (veterinarios.existsByCrmvIgnoreCase(dados.crmv().strip())) {
            throw new ConflitoException("Já existe um veterinário com este CRMV.");
        }
        Veterinario veterinario = new Veterinario(dados.nome(), dados.crmv(), exigirTodas(dados.especialidadeIds()));
        return VeterinarioResponse.de(veterinarios.save(veterinario));
    }

    @Transactional
    public VeterinarioResponse atualizar(Long id, VeterinarioRequest dados) {
        Veterinario veterinario = exigir(id);
        if (veterinarios.existsByCrmvIgnoreCaseAndIdNot(dados.crmv().strip(), id)) {
            throw new ConflitoException("Já existe um veterinário com este CRMV.");
        }
        veterinario.atualizar(dados.nome(), dados.crmv(), exigirTodas(dados.especialidadeIds()));
        return VeterinarioResponse.de(veterinario);
    }

    public List<EspecialidadeResponse> listarEspecialidades() {
        return especialidades.findAll(Sort.by("nome")).stream().map(EspecialidadeResponse::de).toList();
    }

    @Transactional
    public EspecialidadeResponse cadastrarEspecialidade(EspecialidadeRequest dados) {
        if (especialidades.existsByNomeIgnoreCase(dados.nome().strip())) {
            throw new ConflitoException("Esta especialidade já está cadastrada.");
        }
        return EspecialidadeResponse.de(especialidades.save(new Especialidade(dados.nome())));
    }

    private Veterinario exigir(Long id) {
        return veterinarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veterinário não encontrado."));
    }

    private Set<Especialidade> exigirTodas(Set<Long> ids) {
        List<Especialidade> encontradas = especialidades.findAllById(ids);
        if (encontradas.size() != ids.size()) {
            throw new RecursoNaoEncontradoException("Especialidade não encontrada.");
        }
        return new HashSet<>(encontradas);
    }
}

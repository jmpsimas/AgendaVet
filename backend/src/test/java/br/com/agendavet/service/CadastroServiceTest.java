package br.com.agendavet.service;

import br.com.agendavet.IntegracaoTest;
import br.com.agendavet.dto.*;
import br.com.agendavet.exception.ConflitoException;
import br.com.agendavet.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CadastroServiceTest extends IntegracaoTest {

    @Autowired
    TutorService tutores;
    @Autowired
    AnimalService animais;
    @Autowired
    VeterinarioService veterinarios;

    @Test
    void emailDoTutorEUnicoSemDiferenciarMaiusculasTambemNaEdicao() {
        tutores.cadastrar(new TutorRequest("Um", "um@example.com", "1"));
        Long dois = tutores.cadastrar(new TutorRequest("Dois", "dois@example.com", "2")).id();

        assertThatThrownBy(() -> tutores.cadastrar(new TutorRequest("X", "UM@example.com", "3")))
                .isInstanceOf(ConflitoException.class);
        assertThatThrownBy(() -> tutores.atualizar(dois, new TutorRequest("Dois", "Um@Example.com", "2")))
                .isInstanceOf(ConflitoException.class);
        assertThat(tutores.atualizar(dois, new TutorRequest("Novo nome", "dois@example.com", "2")).nome())
                .isEqualTo("Novo nome");
    }

    @Test
    void animalExigeTutorExistenteEPodeSerFiltradoPorEle() {
        Long tutor = tutores.cadastrar(new TutorRequest("Um", "um@example.com", "1")).id();
        animais.cadastrar(new AnimalRequest(tutor, "Rex", "Cão", " ", null));

        assertThatThrownBy(() -> animais.cadastrar(new AnimalRequest(99L, "Bob", "Cão", null, null)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThat(animais.buscar("re", tutor, PageRequest.of(0, 10)).getContent())
                .extracting(AnimalResponse::nome, AnimalResponse::raca)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Rex", null));
    }

    @Test
    void veterinarioExigeCrmvUnicoEEspecialidadeExistente() {
        Long clinica = veterinarios.cadastrarEspecialidade(new EspecialidadeRequest("Clínica")).id();
        veterinarios.cadastrar(new VeterinarioRequest("Ana", "sp-1", Set.of(clinica)));

        assertThatThrownBy(() -> veterinarios.cadastrar(new VeterinarioRequest("Bia", "SP-1", Set.of(clinica))))
                .isInstanceOf(ConflitoException.class);
        assertThatThrownBy(() -> veterinarios.cadastrar(new VeterinarioRequest("Bia", "SP-2", Set.of(clinica, 99L))))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> veterinarios.cadastrarEspecialidade(new EspecialidadeRequest("CLÍNICA")))
                .isInstanceOf(ConflitoException.class);
    }
}

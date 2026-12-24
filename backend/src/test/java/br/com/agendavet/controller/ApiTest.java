package br.com.agendavet.controller;

import br.com.agendavet.IntegracaoTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class ApiTest extends IntegracaoTest {

    @Autowired
    MockMvc mvc;

    @Test
    void agendaPelaApiEDevolveOsStatusHttpDeCadaFalha() throws Exception {
        enviar("/api/tutores", "{\"nome\":\"Tutor\",\"email\":\"t@example.com\",\"telefone\":\"0000\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/tutores/1"));
        enviar("/api/animais", "{\"tutorId\":1,\"nome\":\"Rex\",\"especie\":\"Cão\"}").andExpect(status().isCreated());
        enviar("/api/especialidades", "{\"nome\":\"Clínica\"}").andExpect(status().isCreated());
        enviar("/api/veterinarios", "{\"nome\":\"Vet\",\"crmv\":\"sp-1\",\"especialidadeIds\":[1]}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.crmv").value("SP-1"));

        String consulta = "{\"animalId\":1,\"veterinarioId\":1,\"inicio\":\"2030-01-11T10:00:00-03:00\","
                + "\"motivo\":\"Rotina\"}";
        enviar("/api/consultas", consulta)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inicio").value("2030-01-11T13:00:00Z"));
        enviar("/api/consultas", consulta)
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        enviar("/api/consultas", consulta.replace("2030-01-11", "2030-01-09"))
                .andExpect(status().isUnprocessableContent());
        enviar("/api/consultas", consulta.replace("\"animalId\":1", "\"animalId\":99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Animal não encontrado."));
        enviar("/api/consultas/1/inicio", "").andExpect(status().isUnprocessableContent());

        mvc.perform(get("/api/consultas?de=2030-01-11&ate=2030-01-11&status=AGENDADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].animalNome").value("Rex"));
    }

    @Test
    void informaCadaCampoInvalido() throws Exception {
        enviar("/api/tutores", "{\"nome\":\" \",\"email\":\"sem-arroba\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.email").value("E-mail inválido."))
                .andExpect(jsonPath("$.campos.telefone").exists());
    }

    @Test
    void filtraSomenteAsConsultasPendentes() throws Exception {
        jdbc.execute("INSERT INTO tutor (nome, email, telefone) VALUES ('T', 't@example.com', '0')");
        jdbc.execute("INSERT INTO animal (tutor_id, nome, especie) VALUES (1, 'Rex', 'Cão')");
        jdbc.execute("INSERT INTO veterinario (nome, crmv) VALUES ('V', 'SP-1')");
        for (String linha : new String[]{"10,'AGENDADA'", "11,'CANCELADA'", "12,'FINALIZADA'", "13,'EM_ATENDIMENTO'"}) {
            String[] p = linha.split(",");
            jdbc.execute("INSERT INTO consulta (animal_id, veterinario_id, inicio, fim, status, motivo) VALUES (1, 1, "
                    + "'2030-01-11 " + p[0] + ":00+00', '2030-01-11 " + p[0] + ":30+00', " + p[1] + ", 'm')");
        }

        mvc.perform(get("/api/consultas?pendentes=true&sort=inicio"))
                .andExpect(jsonPath("$.content[*].status", contains("AGENDADA", "EM_ATENDIMENTO")));
    }

    @Test
    void bloqueiaRequisicoesQueOutroSiteConseguiriaDisparar() throws Exception {
        mvc.perform(post("/api/consultas/1/confirmacao")).andExpect(status().isUnsupportedMediaType());
        mvc.perform(post("/api/consultas/1/inicio").contentType(MediaType.TEXT_PLAIN))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("http://atacante.example/api/tutores")).andExpect(status().isForbidden());
    }

    @Test
    void entradaMalFormadaResulta400() throws Exception {
        enviar("/api/tutores", "{").andExpect(status().isBadRequest());
        mvc.perform(get("/api/consultas?status=OUTRO")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/consultas/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/tutores?sort=inexistente")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/consultas?sort=inexistente")).andExpect(status().isBadRequest());
    }

    @Test
    void publicaADocumentacaoOpenApi() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/consultas/{id}/reagendamento'].post").exists());
    }

    private ResultActions enviar(String caminho, String json) throws Exception {
        return mvc.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}

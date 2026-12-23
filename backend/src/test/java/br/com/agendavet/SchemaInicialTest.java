package br.com.agendavet;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Verifica as restrições que o próprio banco impõe à agenda. */
class SchemaInicialTest {

    private static EmbeddedPostgres postgres;

    @BeforeAll
    static void iniciarBanco() throws IOException {
        postgres = EmbeddedPostgres.start();
        Flyway.configure().dataSource(postgres.getPostgresDatabase()).load().migrate();
    }

    @AfterAll
    static void pararBanco() throws IOException {
        postgres.close();
    }

    @BeforeEach
    void prepararDados() throws SQLException {
        executar("TRUNCATE consulta, animal, tutor, veterinario RESTART IDENTITY CASCADE");
        executar("INSERT INTO tutor (nome, email, telefone) VALUES ('Tutor Teste', 't@example.com', '0000')");
        executar("INSERT INTO animal (tutor_id, nome, especie) VALUES (1, 'Rex', 'Cão'), (1, 'Mimi', 'Gato')");
        executar("INSERT INTO veterinario (nome, crmv) VALUES ('Vet A', 'SP-1'), ('Vet B', 'SP-2')");
        inserirConsulta(1, 1, "10:00", "10:30", "AGENDADA");
    }

    @Test
    void recusaHorarioSobrepostoDoMesmoVeterinario() {
        assertThatThrownBy(() -> inserirConsulta(2, 1, "10:15", "10:45", "AGENDADA"))
                .hasMessageContaining("ex_consulta_veterinario");
    }

    @Test
    void recusaMesmoAnimalEmDoisVeterinariosAoMesmoTempo() {
        assertThatThrownBy(() -> inserirConsulta(1, 2, "10:15", "10:45", "AGENDADA"))
                .hasMessageContaining("ex_consulta_animal");
    }

    @Test
    void aceitaConsultaQueComecaQuandoAOutraTermina() {
        assertThatCode(() -> inserirConsulta(1, 1, "10:30", "11:00", "AGENDADA"))
                .doesNotThrowAnyException();
    }

    @Test
    void consultaCanceladaLiberaOHorario() throws SQLException {
        executar("UPDATE consulta SET status = 'CANCELADA'");

        assertThatCode(() -> inserirConsulta(1, 1, "10:00", "10:30", "AGENDADA"))
                .doesNotThrowAnyException();
    }

    private void inserirConsulta(int animal, int veterinario, String inicio, String fim, String status)
            throws SQLException {
        executar("""
                INSERT INTO consulta (animal_id, veterinario_id, inicio, fim, status, motivo)
                VALUES (%d, %d, '2030-01-10 %s+00', '2030-01-10 %s+00', '%s', 'Rotina')
                """.formatted(animal, veterinario, inicio, fim, status));
    }

    private void executar(String sql) throws SQLException {
        try (Connection conexao = postgres.getPostgresDatabase().getConnection();
             Statement comando = conexao.createStatement()) {
            comando.execute(sql);
        }
    }
}

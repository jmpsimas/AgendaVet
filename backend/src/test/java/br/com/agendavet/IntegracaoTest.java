package br.com.agendavet;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Aplicação completa sobre um PostgreSQL real, com o relógio parado em {@link #AGORA}. */
@SpringBootTest
@Import(IntegracaoTest.RelogioFixo.class)
public abstract class IntegracaoTest {

    /** 09:00 em São Paulo. */
    protected static final Instant AGORA = Instant.parse("2030-01-10T12:00:00Z");

    private static final EmbeddedPostgres POSTGRES = iniciar();

    @Autowired
    protected JdbcTemplate jdbc;

    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry propriedades) {
        propriedades.add("spring.datasource.url", () -> POSTGRES.getJdbcUrl("postgres", "postgres"));
        propriedades.add("spring.datasource.username", () -> "postgres");
        propriedades.add("spring.datasource.password", () -> "postgres");
    }

    @BeforeEach
    void limparBanco() {
        jdbc.execute("TRUNCATE consulta, animal, tutor, veterinario_especialidade, veterinario, especialidade "
                + "RESTART IDENTITY");
    }

    private static EmbeddedPostgres iniciar() {
        try {
            return EmbeddedPostgres.start();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @TestConfiguration
    static class RelogioFixo {
        @Bean
        @Primary
        Clock relogioDeTeste() {
            return Clock.fixed(AGORA, ZoneId.of("America/Sao_Paulo"));
        }
    }
}

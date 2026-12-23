package br.com.agendavet;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.SpringApplication;

import java.io.IOException;

/**
 * Executa a aplicação sem Docker nem PostgreSQL instalado: {@code ./mvnw spring-boot:test-run}.
 * O banco é temporário e os dados se perdem ao encerrar.
 */
public class AgendaVetLocal {

    public static void main(String[] args) throws IOException {
        EmbeddedPostgres postgres = EmbeddedPostgres.start();
        System.setProperty("spring.datasource.url", postgres.getJdbcUrl("postgres", "postgres"));
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "postgres");
        SpringApplication.run(AgendaVetApplication.class, args);
    }
}

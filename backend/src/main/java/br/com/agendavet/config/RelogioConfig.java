package br.com.agendavet.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class RelogioConfig {

    @Bean
    Clock relogio(@Value("${agendavet.fuso-horario}") String fuso) {
        return Clock.system(ZoneId.of(fuso));
    }
}

package br.com.agendavet.service;

import br.com.agendavet.domain.StatusConsulta;
import br.com.agendavet.dto.PainelResponse;
import br.com.agendavet.repository.ConsultaRepository;
import br.com.agendavet.repository.ConsultaRepository.TotalPorStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PainelService {

    private final ConsultaRepository consultas;
    private final Clock relogio;

    public PainelService(ConsultaRepository consultas, Clock relogio) {
        this.consultas = consultas;
        this.relogio = relogio;
    }

    /** Sem data informada, usa o dia corrente no fuso da clínica. */
    public PainelResponse resumo(LocalDate data) {
        LocalDate dia = data == null ? LocalDate.now(relogio) : data;
        Map<StatusConsulta, Long> totais = new EnumMap<>(StatusConsulta.class);
        for (TotalPorStatus t : consultas.contarPorStatus(
                dia.atStartOfDay(relogio.getZone()).toInstant(),
                dia.plusDays(1).atStartOfDay(relogio.getZone()).toInstant())) {
            totais.put(t.getStatus(), t.getTotal());
        }
        long finalizadas = totais.getOrDefault(StatusConsulta.FINALIZADA, 0L);
        long canceladas = totais.getOrDefault(StatusConsulta.CANCELADA, 0L);
        long total = totais.values().stream().mapToLong(Long::longValue).sum();
        return new PainelResponse(dia, total, total - finalizadas - canceladas, finalizadas, canceladas);
    }
}

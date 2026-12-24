package br.com.agendavet.domain;

public enum StatusConsulta {
    AGENDADA, CONFIRMADA, EM_ATENDIMENTO, FINALIZADA, CANCELADA;

    public boolean podeMudarPara(StatusConsulta destino) {
        return switch (this) {
            case AGENDADA -> destino == CONFIRMADA || destino == CANCELADA;
            case CONFIRMADA -> destino == EM_ATENDIMENTO || destino == CANCELADA;
            case EM_ATENDIMENTO -> destino == FINALIZADA;
            case FINALIZADA, CANCELADA -> false;
        };
    }

    /** Ainda não finalizada nem cancelada. */
    public boolean pendente() {
        return this != FINALIZADA && this != CANCELADA;
    }

    public boolean permiteReagendar() {
        return this == AGENDADA || this == CONFIRMADA;
    }
}

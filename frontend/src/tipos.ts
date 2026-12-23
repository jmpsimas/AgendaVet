export type Status = 'AGENDADA' | 'CONFIRMADA' | 'EM_ATENDIMENTO' | 'FINALIZADA' | 'CANCELADA'

export const ROTULOS_STATUS: Record<Status, string> = {
  AGENDADA: 'Agendada',
  CONFIRMADA: 'Confirmada',
  EM_ATENDIMENTO: 'Em atendimento',
  FINALIZADA: 'Finalizada',
  CANCELADA: 'Cancelada',
}

export interface Pagina<T> {
  content: T[]
  page: { number: number; size: number; totalElements: number; totalPages: number }
}

export interface Tutor { id: number; nome: string; email: string; telefone: string }
export interface Animal {
  id: number; tutorId: number; tutorNome: string; nome: string; especie: string
  raca: string | null; dataNascimento: string | null
}
export interface Especialidade { id: number; nome: string }
export interface Veterinario { id: number; nome: string; crmv: string; especialidades: Especialidade[] }
export interface Consulta {
  id: number; animalId: number; animalNome: string; tutorNome: string
  veterinarioId: number; veterinarioNome: string; inicio: string; fim: string; status: Status
  motivo: string; anotacoes: string | null; motivoCancelamento: string | null
}
export interface Resumo { data: string; total: number; pendentes: number; finalizadas: number; canceladas: number }

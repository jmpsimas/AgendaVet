/** Horários são sempre os da clínica, qualquer que seja o fuso do navegador. */
export const FUSO = import.meta.env.VITE_FUSO ?? 'America/Sao_Paulo'

function partes(instante: Date) {
  const p = Object.fromEntries(new Intl.DateTimeFormat('en-CA', {
    timeZone: FUSO, hourCycle: 'h23', year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit',
  }).formatToParts(instante).map((x) => [x.type, x.value]))
  return { dia: `${p.year}-${p.month}-${p.day}`, hora: `${p.hour}:${p.minute}`, segundo: p.second }
}

export const diaDe = (iso: string | Date) => partes(new Date(iso)).dia
export const horaDe = (iso: string) => partes(new Date(iso)).hora
export const hoje = () => diaDe(new Date())

/** Converte data e hora digitadas (fuso da clínica) no instante UTC correspondente. */
export function instanteDe(dia: string, hora: string): string {
  const desejado = Date.parse(`${dia}T${hora}:00Z`)
  const diferenca = (t: number) => {
    const p = partes(new Date(t))
    return Date.parse(`${p.dia}T${p.hora}:${p.segundo}Z`) - t
  }
  // Duas passagens acertam inclusive mudanças de horário de verão.
  let t = desejado - diferenca(desejado)
  t = desejado - diferenca(t)
  return new Date(t).toISOString()
}

/** Formata um dia "AAAA-MM-DD" sem deslocamento de fuso. */
export function formatarDia(dia: string, opcoes: Intl.DateTimeFormatOptions = { day: '2-digit', month: '2-digit', year: 'numeric' }) {
  return new Intl.DateTimeFormat('pt-BR', { ...opcoes, timeZone: 'UTC' }).format(new Date(`${dia}T12:00:00Z`))
}

export function somarMeses(mes: string, quantidade: number): string {
  const [ano, m] = mes.split('-').map(Number)
  return new Date(Date.UTC(ano, m - 1 + quantidade, 1)).toISOString().slice(0, 7)
}

/** Dias do mês precedidos de vazios até o primeiro dia da semana (domingo). */
export function gradeDoMes(mes: string): (string | null)[] {
  const [ano, m] = mes.split('-').map(Number)
  const vazios = new Date(Date.UTC(ano, m - 1, 1)).getUTCDay()
  const total = new Date(Date.UTC(ano, m, 0)).getUTCDate()
  return [
    ...Array<null>(vazios).fill(null),
    ...Array.from({ length: total }, (_, i) => `${mes}-${String(i + 1).padStart(2, '0')}`),
  ]
}

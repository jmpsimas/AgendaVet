import { describe, expect, it } from 'vitest'
import { diaDe, gradeDoMes, horaDe, instanteDe, somarMeses } from './datas.ts'

describe('datas no fuso da clínica', () => {
  it('converte o horário digitado em São Paulo para UTC e de volta', () => {
    const iso = instanteDe('2030-01-10', '23:30')
    expect(iso).toBe('2030-01-11T02:30:00.000Z')
    expect([diaDe(iso), horaDe(iso)]).toEqual(['2030-01-10', '23:30'])
  })

  it('monta o mês alinhado ao dia da semana e vira o ano', () => {
    const grade = gradeDoMes('2030-02') // começa numa sexta
    expect(grade.indexOf('2030-02-01')).toBe(5)
    expect(grade.at(-1)).toBe('2030-02-28')
    expect(somarMeses('2030-12', 1)).toBe('2031-01')
  })
})

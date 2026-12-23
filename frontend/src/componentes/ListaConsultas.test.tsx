// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeAll, describe, expect, it, vi } from 'vitest'
import type { Consulta, Status } from '../tipos.ts'
import { ListaConsultas } from './ListaConsultas.tsx'

const consulta = (status: Status): Consulta => ({
  id: 7, animalId: 1, animalNome: 'Rex', tutorNome: 'Ana', veterinarioId: 1, veterinarioNome: 'Dr. Caio',
  inicio: '2030-01-10T13:00:00Z', fim: '2030-01-10T13:30:00Z', status, motivo: 'Vacina',
  anotacoes: null, motivoCancelamento: null,
})

const responder = (status: number, corpo: unknown) =>
  vi.fn().mockResolvedValue(new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/problem+json' } }))

beforeAll(() => {
  HTMLDialogElement.prototype.showModal = function () { this.open = true }
})
afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

describe('ações da consulta', () => {
  it('oferece só o que o status permite', () => {
    const { rerender } = render(<ListaConsultas consultas={[consulta('CONFIRMADA')]} aoMudar={() => {}} />)
    expect(screen.getAllByRole('button').map((b) => b.textContent))
      .toEqual(['Iniciar atendimento', 'Reagendar', 'Cancelar consulta'])

    rerender(<ListaConsultas consultas={[consulta('FINALIZADA')]} aoMudar={() => {}} />)
    expect(screen.queryByRole('button')).toBeNull()
  })

  it('mantém o diálogo e o texto digitado quando a API recusa', async () => {
    vi.stubGlobal('fetch', responder(400, { detail: 'Verifique os campos informados.', campos: { motivo: 'Motivo muito longo.' } }))
    const aoMudar = vi.fn()
    render(<ListaConsultas consultas={[consulta('AGENDADA')]} aoMudar={aoMudar} />)

    fireEvent.click(screen.getByText('Cancelar consulta'))
    const campo = screen.getByLabelText<HTMLInputElement>('Motivo do cancelamento')
    fireEvent.change(campo, { target: { value: 'Tutor viajou' } })
    fireEvent.click(screen.getByText('Confirmar cancelamento'))

    await waitFor(() => expect(screen.getByText('Motivo muito longo.')).toBeTruthy())
    expect(campo.value).toBe('Tutor viajou')
    expect(campo.getAttribute('aria-invalid')).toBe('true')
    expect(aoMudar).not.toHaveBeenCalled()
  })

  it('mostra o conflito devolvido ao confirmar', async () => {
    vi.stubGlobal('fetch', responder(409, { detail: 'O registro foi alterado.' }))
    render(<ListaConsultas consultas={[consulta('AGENDADA')]} aoMudar={() => {}} />)

    fireEvent.click(screen.getByText('Confirmar'))

    await waitFor(() => expect(screen.getByRole('alert').textContent).toBe('O registro foi alterado.'))
  })
})

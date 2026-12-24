const TRACOS = {
  painel: 'M4 4h7v9H4zM13 4h7v5h-7zM13 11h7v9h-7zM4 15h7v5H4z',
  agenda: 'M4 6h16v14H4zM4 10h16M8 3v5M16 3v5',
  consultas: 'M9 6h11M9 12h11M9 18h11M4 6h1M4 12h1M4 18h1',
  tutores: 'M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21c0-4 3.6-6 8-6s8 2 8 6',
  animais: 'M5 12a2 2 0 1 0 0-4 2 2 0 0 0 0 4zM9.500 7a2 2 0 1 0 0-4 2 2 0 0 0 0 4zM14.500 7a2 2 0 1 0 0-4 2 2 0 0 0 0 4zM19 12a2 2 0 1 0 0-4 2 2 0 0 0 0 4zM12 11c3 0 6 4 5 7-.800 2.200-3 1-5 1s-4.200 1.200-5-1c-1-3 2-7 5-7z',
  veterinarios: 'M6 3v6a4 4 0 0 0 8 0V3M10 13v3a5 5 0 0 0 10 0v-2M20 14a2 2 0 1 0 0-4 2 2 0 0 0 0 4z',
}

export type NomeIcone = keyof typeof TRACOS

export function Icone({ nome }: { nome: NomeIcone }) {
  return (
    <svg className="icone" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      <path d={TRACOS[nome]} />
    </svg>
  )
}

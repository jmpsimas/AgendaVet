import type { Pagina } from './tipos.ts'

export class ErroApi extends Error {
  status: number
  campos: Record<string, string>

  constructor(mensagem: string, status: number, campos: Record<string, string> = {}) {
    super(mensagem)
    this.status = status
    this.campos = campos
  }
}

export async function requisitar<T>(caminho: string, opcoes: { metodo?: string; corpo?: unknown; sinal?: AbortSignal } = {}): Promise<T> {
  let resposta: Response
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: opcoes.metodo ?? 'GET',
      // A API exige JSON em toda escrita (proteção contra CSRF).
      headers: (opcoes.metodo ?? 'GET') === 'GET' ? undefined : { 'Content-Type': 'application/json' },
      body: opcoes.corpo === undefined ? undefined : JSON.stringify(opcoes.corpo),
      signal: opcoes.sinal,
    })
  } catch (erro) {
    if (opcoes.sinal?.aborted) throw erro
    throw new ErroApi('Sem conexão com o servidor. Verifique se a API está em execução.', 0)
  }
  const json = resposta.headers.get('content-type')?.includes('json') ? await resposta.json() : null
  if (!resposta.ok) {
    throw new ErroApi(json?.detail ?? 'Não foi possível concluir a operação. Verifique se a API está em execução.',
      resposta.status, json?.campos)
  }
  return json as T
}

export function consulta(parametros: Record<string, string | number | undefined | null>): string {
  const q = new URLSearchParams()
  for (const [chave, valor] of Object.entries(parametros)) {
    if (valor !== undefined && valor !== null && valor !== '') q.set(chave, String(valor))
  }
  return q.size ? `?${q}` : ''
}

/** Percorre todas as páginas; usado onde a tela precisa da lista completa. */
export async function listarTudo<T>(caminho: string, parametros: Record<string, string | number | undefined> = {}, sinal?: AbortSignal): Promise<T[]> {
  const itens: T[] = []
  for (let page = 0; ; page++) {
    const resposta = await requisitar<Pagina<T>>(caminho + consulta({ ...parametros, page, size: 100 }), { sinal })
    itens.push(...resposta.content)
    if (page + 1 >= resposta.page.totalPages) return itens
  }
}

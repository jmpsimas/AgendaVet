import { useCallback, useEffect, useState } from 'react'

/** Carrega dados quando a chave muda, descartando respostas atrasadas. */
export function useCarregar<T>(chave: string, carregar: (sinal: AbortSignal) => Promise<T>) {
  const [versao, setVersao] = useState(0)
  const pedido = `${chave}#${versao}`
  const [resultado, setResultado] = useState<{ chave: string; pedido: string; dados?: T; erro?: Error }>()

  useEffect(() => {
    const controle = new AbortController()
    carregar(controle.signal).then(
      (dados) => { if (!controle.signal.aborted) setResultado({ chave, pedido, dados }) },
      (erro: Error) => { if (!controle.signal.aborted) setResultado({ chave, pedido, erro }) },
    )
    return () => controle.abort()
    // `carregar` muda a cada render; quem decide a recarga é o pedido.
  }, [pedido])

  return {
    // Ao recarregar a mesma chave, mantém o conteúdo na tela.
    dados: resultado?.chave === chave ? resultado.dados : undefined,
    erro: resultado?.pedido === pedido ? resultado.erro : undefined,
    carregando: resultado?.pedido !== pedido,
    recarregar: useCallback(() => setVersao((v) => v + 1), []),
  }
}

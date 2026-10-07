import { useEffect, useRef } from 'react'
import { useBlocker, type Blocker } from 'react-router-dom'

/**
 * Previne perda acidental de dados em formulários:
 * - navegação interna (react-router) via useBlocker + confirmação nativa;
 * - reload / fechar aba via beforeunload.
 *
 * `dirty` deve ser true apenas quando existirem alterações não salvas.
 */
export function useUnsavedChanges(dirty: boolean, message = 'Existem alterações não salvas. Deseja realmente sair?') {
  const blocker = useBlocker(dirty)
  const messageRef = useRef(message)
  messageRef.current = message

  useEffect(() => {
    if (!dirty) return
    function beforeUnload(event: BeforeUnloadEvent) {
      event.preventDefault()
      event.returnValue = messageRef.current
      return messageRef.current
    }
    window.addEventListener('beforeunload', beforeUnload)
    return () => window.removeEventListener('beforeunload', beforeUnload)
  }, [dirty])

  useEffect(() => {
    if (blocker.state !== 'blocked') return
    // eslint-disable-next-line no-alert
    if (window.confirm(messageRef.current)) {
      blocker.proceed()
    } else {
      blocker.reset()
    }
  }, [blocker])
}

export type { Blocker }

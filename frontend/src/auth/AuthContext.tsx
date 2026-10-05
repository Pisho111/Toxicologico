import { createContext, useContext, useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import type { AuthUser } from '../types/auth'
import { getCurrentUser, login as loginRequest, logout as logoutRequest } from '../services/auth'
import { loadCsrfToken } from '../services/http'

interface AuthContextValue {
  user: AuthUser | null
  loading: boolean
  signIn(challengeId: string, userId: number, password: string): Promise<AuthUser>
  signOut(): Promise<void>
  setUser(user: AuthUser): void
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    const handleExpired = () => setUser(null)
    window.addEventListener('auth:expired', handleExpired)

    void (async () => {
      try {
        await loadCsrfToken()
        const currentUser = await getCurrentUser()
        if (active) setUser(currentUser)
      } catch {
        if (active) setUser(null)
      } finally {
        if (active) setLoading(false)
      }
    })()

    return () => {
      active = false
      window.removeEventListener('auth:expired', handleExpired)
    }
  }, [])

  async function signIn(challengeId: string, userId: number, password: string) {
    const signedInUser = await loginRequest(challengeId, userId, password)
    setUser(signedInUser)
    return signedInUser
  }

  async function signOut() {
    await logoutRequest()
    setUser(null)
    await loadCsrfToken()
  }

  return <AuthContext.Provider value={{ user, loading, signIn, signOut, setUser }}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth precisa estar dentro de AuthProvider.')
  return context
}
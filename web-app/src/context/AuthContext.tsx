import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react'
import { authService } from '../services/authService'
import { extractApiErrorMessage, tokenStorage } from '../services/apiClient'
import type { LoginRequest, RegisterRequest, User, UserRole } from '../types/api'

interface AuthContextValue {
  user: User | null
  token: string | null
  selectedRole: UserRole
  setSelectedRole: (role: UserRole) => void
  isLoading: boolean
  isInitializing: boolean
  isAuthenticated: boolean
  login: (payload: LoginRequest) => Promise<User>
  register: (payload: RegisterRequest) => Promise<User>
  logout: () => Promise<void>
  refreshProfile: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [token, setToken] = useState<string | null>(() => tokenStorage.get())
  const [selectedRole, setSelectedRole] = useState<UserRole>('TENANT')
  const [isLoading, setIsLoading] = useState(false)
  const [isInitializing, setIsInitializing] = useState(true)

  const clearSession = useCallback(() => {
    tokenStorage.clear()
    setToken(null)
    setUser(null)
  }, [])

  const refreshProfile = useCallback(async () => {
    const existingToken = tokenStorage.get()
    if (!existingToken) {
      setUser(null)
      return
    }
    const profile = await authService.getMe()
    setUser(profile)
    setToken(existingToken)
  }, [])

  useEffect(() => {
    let active = true
    const init = async () => {
      const savedToken = tokenStorage.get()
      if (!savedToken) {
        if (active) setIsInitializing(false)
        return
      }
      try {
        const profile = await authService.getMe()
        if (active) {
          setUser(profile)
          setToken(savedToken)
        }
      } catch {
        if (active) {
          clearSession()
        }
      } finally {
        if (active) setIsInitializing(false)
      }
    }
    void init()
    return () => {
      active = false
    }
  }, [clearSession])

  useEffect(() => {
    const handleUnauthorized = () => {
      clearSession()
    }
    window.addEventListener('rentmate:unauthorized', handleUnauthorized)
    return () => window.removeEventListener('rentmate:unauthorized', handleUnauthorized)
  }, [clearSession])

  const login = async (payload: LoginRequest): Promise<User> => {
    setIsLoading(true)
    try {
      const authData = await authService.login(payload)
      tokenStorage.set(authData.token)
      setToken(authData.token)
      setUser(authData.user)
      return authData.user
    } catch (err) {
      throw new Error(extractApiErrorMessage(err, 'Login failed. Please check your credentials.'))
    } finally {
      setIsLoading(false)
    }
  }

  const register = async (payload: RegisterRequest): Promise<User> => {
    setIsLoading(true)
    try {
      const authData = await authService.register(payload)
      tokenStorage.set(authData.token)
      setToken(authData.token)
      setUser(authData.user)
      return authData.user
    } catch (err) {
      throw new Error(extractApiErrorMessage(err, 'Registration failed. Please check your inputs.'))
    } finally {
      setIsLoading(false)
    }
  }

  const logout = async (): Promise<void> => {
    setIsLoading(true)
    try {
      if (tokenStorage.get()) {
        await authService.logout()
      }
    } catch {
      // Even if network logout fails, clear local token so user is signed out cleanly
    } finally {
      clearSession()
      setIsLoading(false)
    }
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        selectedRole,
        setSelectedRole,
        isLoading,
        isInitializing,
        isAuthenticated: Boolean(user && token),
        login,
        register,
        logout,
        refreshProfile
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}

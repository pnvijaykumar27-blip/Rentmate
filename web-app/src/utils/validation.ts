export interface PasswordRulesStatus {
  minLength: boolean
  hasUpper: boolean
  hasLower: boolean
  hasDigit: boolean
  hasSpecial: boolean
  isValid: boolean
}

export function sanitizeMobileInput(raw: string): string {
  return raw.replace(/\D/g, '').slice(0, 10)
}

export function validateMobile(phone: string): string | null {
  if (!phone) return 'Mobile number is required.'
  if (!/^\d{10}$/.test(phone)) {
    return 'Mobile number must be exactly 10 numeric digits (0–9).'
  }
  return null
}

export function validateEmail(email: string): string | null {
  const trimmed = email.trim()
  if (!trimmed) return 'Email address is required.'
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmed)) {
    return 'Please enter a valid email address.'
  }
  return null
}

export function validateLoginIdentifier(identifier: string): string | null {
  const trimmed = identifier.trim()
  if (!trimmed) return 'Email address or 10-digit mobile number is required.'
  if (trimmed.includes('@')) {
    return validateEmail(trimmed)
  }
  const digits = trimmed.replace(/\D/g, '')
  if (digits.length !== 10) {
    return 'Enter a valid email address or 10-digit mobile number.'
  }
  return null
}

export function evaluatePasswordRules(password: string): PasswordRulesStatus {
  const minLength = password.length >= 8
  const hasUpper = /[A-Z]/.test(password)
  const hasLower = /[a-z]/.test(password)
  const hasDigit = /[0-9]/.test(password)
  const hasSpecial = /[^a-zA-Z0-9]/.test(password)

  return {
    minLength,
    hasUpper,
    hasLower,
    hasDigit,
    hasSpecial,
    isValid: minLength && hasUpper && hasLower && hasDigit && hasSpecial
  }
}

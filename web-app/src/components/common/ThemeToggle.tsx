import { Moon, Sun } from 'lucide-react'
import { useTheme } from '../../context/ThemeContext'

export function ThemeToggle() {
  const { isDark, toggleTheme } = useTheme()

  return (
    <button
      type="button"
      onClick={toggleTheme}
      aria-label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      title={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      className="p-2 rounded-xl border border-[#E5E9E8] dark:border-[#354139] bg-white dark:bg-[#242C27] text-[#172B2A] dark:text-[#F1F5F2] hover:bg-[#F5F8F6] dark:hover:bg-[#2E3832] transition-colors"
    >
      {isDark ? <Sun className="w-4 h-4 text-[#4ADE9A]" /> : <Moon className="w-4 h-4 text-[#5B6E6D]" />}
    </button>
  )
}

/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif']
      },
      colors: {
        brand: {
          DEFAULT: '#079B68',
          hover: '#057A52',
          light: '#E8F8F1',
          mint: '#F0FAF5',
          dark: '#4ADE9A',
          darkSurface: '#1B211E',
          darkElevated: '#242C27',
          darkBg: '#121614',
          darkBorder: '#354139'
        }
      },
      boxShadow: {
        card: '0 1px 3px 0 rgba(16, 24, 40, 0.05), 0 1px 2px -1px rgba(16, 24, 40, 0.04)',
        soft: '0 10px 30px -10px rgba(7, 155, 104, 0.14)'
      }
    }
  },
  plugins: []
}

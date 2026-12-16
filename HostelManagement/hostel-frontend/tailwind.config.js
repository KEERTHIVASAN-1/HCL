/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          950: '#000000',
          900: '#111111',
          800: '#1A1A1A',
          700: '#262626',
          600: '#3A3A3A',
          500: '#555555',
        },
        brand: {
          50: '#FFF9E6',
          100: '#F8E9B2',
          200: '#EED47A',
          500: '#F1CC4D',
          600: '#D4AF37',
          700: '#A77D08',
        },
        slate: {
          50: '#FAF9F6',
          100: '#F2EFE8',
          200: '#E4DFD4',
          300: '#D0C9BB',
          400: '#A7A093',
          500: '#7D786F',
          600: '#625E56',
          700: '#46433E',
          800: '#2B2A28',
          900: '#161616',
          950: '#070707',
        },
      },
      fontFamily: {
        sans: ['Inter', 'Segoe UI', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        card: '0 1px 2px rgba(16, 24, 40, 0.05), 0 1px 3px rgba(16, 24, 40, 0.08)',
        panel: '0 8px 24px rgba(15, 23, 42, 0.12)',
      },
    },
  },
  plugins: [],
}

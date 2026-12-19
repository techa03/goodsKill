/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        primary: '#2563eb',
        secondary: '#2563eb',
        accent: '#0e7490',
        danger: '#c92a2a',
        warning: '#b45309',
        success: '#1a7f37',
        info: '#2563eb',
      },
      fontFamily: {
        sans: ['Inter', 'Noto Sans CJK SC', 'PingFang SC', 'Microsoft YaHei', 'system-ui', 'sans-serif'],
        display: ['Inter', 'Noto Sans CJK SC', 'PingFang SC', 'Microsoft YaHei', 'system-ui', 'sans-serif'],
      },
      borderRadius: {
        '2xl': '8px',
        '3xl': '8px',
        '4xl': '10px',
      },
      boxShadow: {
        'card': '0 1px 3px rgba(16, 24, 40, 0.08)',
        'card-hover': '0 4px 14px rgba(16, 24, 40, 0.08)',
      },
      animation: {
        'shimmer': 'shimmer 1.4s linear infinite',
      },
      keyframes: {
        shimmer: {
          '0%': { backgroundPosition: '-200% 0' },
          '100%': { backgroundPosition: '200% 0' },
        },
      },
    },
  },
  plugins: [],
}

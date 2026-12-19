export const STYLE_OPTIONS = [
  { value: 'tool', label: '工具', hint: '克制的工具风' },
  { value: 'ops', label: '运维', hint: '工业 / 终端风' },
  { value: 'shop', label: '商城', hint: '清爽的电商风' }
]

const STORAGE_KEY = 'ui_style'
const DEFAULT_STYLE = 'tool'

export const normalizeStyle = (value) => {
  return STYLE_OPTIONS.some((item) => item.value === value) ? value : DEFAULT_STYLE
}

export const getStyle = () => {
  const fromQuery = new URLSearchParams(window.location.search).get('style')
  if (fromQuery) return normalizeStyle(fromQuery)
  return normalizeStyle(localStorage.getItem(STORAGE_KEY))
}

export const applyStyle = (style) => {
  const next = normalizeStyle(style)
  document.documentElement.setAttribute('data-style', next)
  localStorage.setItem(STORAGE_KEY, next)
  return next
}

export const initStyle = () => {
  // 预览阶段默认以浅色展示三套方案，仍可通过页面上的主题按钮切换深色
  if (!localStorage.getItem('theme')) {
    localStorage.setItem('theme', 'light')
  }
  return applyStyle(getStyle())
}

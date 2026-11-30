import { computed, ref } from 'vue'

const HISTORY_KEY = 'loa-dot:search-history'
const FAVORITES_KEY = 'loa-dot:search-favorites'

const readNames = (key) => {
  try {
    const value = JSON.parse(localStorage.getItem(key) ?? '[]')
    return Array.isArray(value) ? value.filter((name) => typeof name === 'string') : []
  } catch {
    return []
  }
}

const history = ref(readNames(HISTORY_KEY).slice(0, 8))
const favorites = ref([...new Set(readNames(FAVORITES_KEY))])

const persist = (key, value) => {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch (error) {
    console.warn('Could not save search data to localStorage:', error)
  }
}

const searchItems = computed(() => {
  const names = [...new Set([...favorites.value, ...history.value])]
  return names
    .sort((a, b) => Number(favorites.value.includes(b)) - Number(favorites.value.includes(a)))
    .map((name) => ({ name, favorite: favorites.value.includes(name) }))
})

const addHistory = (characterName) => {
  const name = characterName?.trim()
  if (!name) return
  history.value = [name, ...history.value.filter((item) => item !== name)].slice(0, 8)
  persist(HISTORY_KEY, history.value)
}

const removeHistory = (characterName) => {
  history.value = history.value.filter((name) => name !== characterName)
  persist(HISTORY_KEY, history.value)
}

const clearHistory = () => {
  history.value = []
  persist(HISTORY_KEY, history.value)
}

const toggleFavorite = (characterName) => {
  const name = characterName?.trim()
  if (!name) return
  favorites.value = favorites.value.includes(name)
    ? favorites.value.filter((item) => item !== name)
    : [...favorites.value, name]
  persist(FAVORITES_KEY, favorites.value)
}

export function useSearchHistory() {
  return { history, favorites, searchItems, addHistory, removeHistory, clearHistory, toggleFavorite }
}

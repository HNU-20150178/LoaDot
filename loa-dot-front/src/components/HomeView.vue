<template>
  <SearchBox 
    v-model:searchName="searchName"
    :loading="false"
    errorMsg=""
    :items="searchItems"
    @search="goToResult"
    @select-history="searchHistoryItem"
    @remove-history="removeHistory"
    @clear-history="clearHistory"
    @toggle-favorite="toggleFavorite"
  />
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import SearchBox from './SearchBox.vue'
import { useSearchHistory } from '../composables/useSearchHistory'

const searchName = ref('')
const router = useRouter()
const { searchItems, removeHistory, clearHistory, toggleFavorite } = useSearchHistory()

const goToResult = () => {
  if (!searchName.value.trim()) return
  router.push({
    name: 'search-result',
    params: { characterName: searchName.value.trim() }
  })
}

const searchHistoryItem = (name) => {
  searchName.value = name
  goToResult()
}
</script>

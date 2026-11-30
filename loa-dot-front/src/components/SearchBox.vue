<script setup>
import { defineProps, defineEmits, ref, onMounted, onBeforeUnmount } from 'vue'

// Props 정의
const props = defineProps({
  searchName: {
    type: String,
    required: true
  },
  loading: {
    type: Boolean,
    default: false
  },
  errorMsg: {
    type: String,
    default: ''
  },
  items: {
    type: Array,
    default: () => []
  }
})

// Emits 정의
const emit = defineEmits(['update:searchName', 'search', 'select-history', 'remove-history', 'toggle-favorite', 'clear-history'])
const isOpen = ref(false)
const root = ref(null)

const closeOnOutsideClick = (event) => {
  if (!root.value?.contains(event.target)) isOpen.value = false
}

onMounted(() => document.addEventListener('click', closeOnOutsideClick))
onBeforeUnmount(() => document.removeEventListener('click', closeOnOutsideClick))

// 검색 실행
const handleSearch = () => {
  emit('search')
}

// 입력값 업데이트
const updateSearchName = (event) => {
  emit('update:searchName', event.target.value)
}
</script>

<template>
  <div ref="root" class="search-box">
    <input 
      :value="searchName"
      @input="updateSearchName"
      @keyup.enter="handleSearch"
      @focus="isOpen = true"
      type="text" 
      placeholder="캐릭터 닉네임을 입력하세요" 
    />
    <button @click="handleSearch" :disabled="loading">
      {{ loading ? '검색 중...' : '검색' }}
    </button>
    <div v-if="isOpen && items.length" class="history-dropdown">
      <div class="history-heading">
        <span>최근 검색 · 즐겨찾기</span>
        <button class="clear-button" type="button" @click.stop="emit('clear-history')">전체 삭제</button>
      </div>
      <div v-for="item in items" :key="item.name" class="history-item">
        <button class="history-name" type="button" @click.stop="emit('select-history', item.name)">
          {{ item.name }}
        </button>
        <button class="icon-button favorite-button" type="button" :aria-label="item.favorite ? '즐겨찾기 해제' : '즐겨찾기 추가'" @click.stop="emit('toggle-favorite', item.name)">
          {{ item.favorite ? '★' : '☆' }}
        </button>
        <button class="icon-button remove-button" type="button" aria-label="최근 검색에서 삭제" @click.stop="emit('remove-history', item.name)">×</button>
      </div>
    </div>
    <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
  </div>
</template>

<style scoped>
.search-box { 
  display: flex; 
  flex-direction: column; 
  gap: 10px; 
  width: 300px; 
  position: relative;
}

input {
  padding: 15px; 
  border-radius: 8px; 
  border: 1px solid #333;
  background: #1e1e1e; 
  color: white; 
  outline: none; 
  text-align: center;
}

input:focus { 
  border-color: #00d2d3; 
}

.history-dropdown {
  position: absolute;
  z-index: 20;
  top: calc(100% + 4px);
  left: 0;
  width: 100%;
  max-height: 280px;
  overflow-y: auto;
  padding: 8px;
  border: 1px solid rgba(214, 181, 122,  .35);
  border-radius: 10px;
  background: #18212b;
  box-shadow: 0 12px 30px rgba(0, 0, 0, .4);
  box-sizing: border-box;
}
.history-heading, .history-item { display: flex; align-items: center; gap: 6px; }
.history-heading { justify-content: space-between; padding: 4px 6px 8px; color: #d6b57a; font-size: .78rem; }
.history-item { min-height: 36px; border-top: 1px solid rgba(255,255,255,.06); }
.history-name, .icon-button, .clear-button { border: 0; background: transparent; cursor: pointer; }
.history-name { flex: 1; min-width: 0; padding: 7px 6px; color: #e7e1d5; text-align: left; overflow: hidden; text-overflow: ellipsis; }
.icon-button { padding: 5px; font-size: 1rem; }
.favorite-button { color: #d6b57a; }
.remove-button, .clear-button { color: #a9b2bd; }
.clear-button { font-size: .75rem; }
.history-name:hover, .icon-button:hover, .clear-button:hover { color: #f3d69d; }

.search-box > button {
  padding: 15px; 
  border-radius: 8px; 
  border: none;
  background: #00d2d3; 
  color: #121212; 
  font-weight: bold; 
  cursor: pointer;
  transition: 0.3s;
}

.search-box > button:hover { 
  background: #00b5b6; 
}

.search-box > button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.error { 
  color: #ff6b6b; 
  font-size: 0.9rem; 
  margin-top: 10px; 
}
</style>

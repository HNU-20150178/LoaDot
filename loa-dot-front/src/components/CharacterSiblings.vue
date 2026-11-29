<template>
  <section class="expedition-panel" aria-label="원정대 캐릭터">
    <button
      class="expedition-heading"
      type="button"
      :aria-expanded="expeditionExpanded"
      aria-controls="expedition-character-list"
      @click="expeditionExpanded = !expeditionExpanded"
    >
      <span class="expedition-title">
        <span class="expedition-eyebrow">EXPEDITION</span>
        <span class="expedition-heading-text">원정대 캐릭터</span>
      </span>
      <span class="expedition-controls">
        <span class="expedition-count">{{ characterCount }}명</span>
        <svg class="expedition-chevron" :class="{ expanded: expeditionExpanded }" viewBox="0 0 20 20" aria-hidden="true">
          <path d="m5 7.5 5 5 5-5" />
        </svg>
      </span>
    </button>
    <Transition name="expedition-collapse">
      <div v-if="expeditionExpanded" id="expedition-character-list" class="expedition-content">
        <template v-if="groupedSiblings.length">
          <div v-for="group in groupedSiblings" :key="group.serverName" class="server-group">
            <span class="server-name">{{ group.serverName }}</span>
            <div class="sibling-list">
              <button
                v-for="sibling in group.characters"
                :key="`${group.serverName}-${sibling.characterName}`"
                type="button"
                class="sibling-card"
                :class="{ active: sibling.characterName === currentCharacterName }"
                :aria-current="sibling.characterName === currentCharacterName ? 'page' : undefined"
                @click="selectCharacter(sibling.characterName)"
              >
                <span class="sibling-card-meta">
                  <span class="sibling-class">{{ sibling.characterClassName }}</span>
                  <span class="sibling-level">{{ sibling.itemAvgLevel }}</span>
                </span>
                <span class="sibling-name">{{ sibling.characterName }}</span>
              </button>
            </div>
          </div>
        </template>
        <p v-else class="siblings-empty">원정대 캐릭터 정보가 없습니다.</p>
      </div>
    </Transition>
  </section>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  siblings: { type: [Array, null], default: () => [] },
  currentCharacterName: { type: String, default: '' },
  currentServerName: { type: String, default: '' }
})

const emit = defineEmits(['select-character'])
const expeditionExpanded = ref(false)

const itemLevelValue = (value) => {
  const parsed = Number.parseFloat(String(value ?? '').replaceAll(',', ''))
  return Number.isFinite(parsed) ? parsed : 0
}

const normalizeSibling = (sibling) => ({
  serverName: sibling.serverName ?? sibling.ServerName,
  characterName: sibling.characterName ?? sibling.CharacterName,
  characterClassName: sibling.characterClassName ?? sibling.CharacterClassName,
  itemAvgLevel: sibling.itemAvgLevel ?? sibling.ItemAvgLevel,
  characterLevel: sibling.characterLevel ?? sibling.CharacterLevel,
  itemMaxLevel: sibling.itemMaxLevel ?? sibling.ItemMaxLevel
})

const groupedSiblings = computed(() => {
  const groups = new Map()
  const siblings = Array.isArray(props.siblings) ? props.siblings : []

  for (const rawSibling of siblings) {
    if (!rawSibling || typeof rawSibling !== 'object') continue
    const sibling = normalizeSibling(rawSibling)
    if (!sibling.characterName) continue
    const serverName = sibling.serverName || '기타'
    if (props.currentServerName && serverName !== props.currentServerName) continue
    if (!groups.has(serverName)) groups.set(serverName, [])
    groups.get(serverName).push(sibling)
  }

  return [...groups].map(([serverName, characters]) => ({
    serverName,
    characters: characters.sort((a, b) => itemLevelValue(b.itemAvgLevel) - itemLevelValue(a.itemAvgLevel))
  }))
})

const characterCount = computed(() => groupedSiblings.value.reduce((count, group) => count + group.characters.length, 0))

const selectCharacter = (name) => {
  if (name) emit('select-character', name)
}
</script>

<style scoped>
.expedition-panel { grid-column: 1 / -1; min-width: 0; padding: 16px; border: 1px solid var(--loa-border); border-radius: 12px; background: linear-gradient(135deg, rgba(245,158,11,.055), transparent 55%), var(--loa-panel); box-shadow: inset 0 1px 0 rgba(255,255,255,.025); }
.expedition-heading { display: flex; width: 100%; align-items: center; justify-content: space-between; gap: 12px; padding: 0; border: 0; color: inherit; background: transparent; cursor: pointer; text-align: left; }
.expedition-title { display: block; }
.expedition-controls { display: inline-flex; align-items: center; gap: 10px; }
.expedition-eyebrow { display: block; margin: 0 0 2px; color: var(--loa-gold-soft); font-size: 9px; font-weight: 750; letter-spacing: .16em; }
.expedition-heading-text { display: block; color: var(--loa-text); font-size: 15px; font-weight: 750; }
.expedition-count { padding: 3px 9px; border: 1px solid rgba(234,179,8,.2); border-radius: 999px; color: var(--loa-gold-soft); background: rgba(234,179,8,.07); font-size: 11px; }
.expedition-chevron { width: 18px; height: 18px; fill: none; stroke: var(--loa-muted); stroke-linecap: round; stroke-linejoin: round; stroke-width: 1.8; transition: transform .2s ease, stroke .2s ease; }
.expedition-heading:hover .expedition-chevron { stroke: var(--loa-gold-soft); }
.expedition-chevron.expanded { transform: rotate(180deg); }
.expedition-content { overflow: hidden; padding-top: 14px; }
.siblings-empty { margin: 0; padding: 12px; border: 1px dashed var(--loa-border-strong); border-radius: 8px; color: var(--loa-muted); font-size: 12px; text-align: center; }
.expedition-collapse-enter-active, .expedition-collapse-leave-active { transition: opacity .18s ease, max-height .22s ease; }
.expedition-collapse-enter-from, .expedition-collapse-leave-to { max-height: 0; opacity: 0; }
.expedition-collapse-enter-to, .expedition-collapse-leave-from { max-height: 1000px; opacity: 1; }
.server-group { display: flex; align-items: flex-start; gap: 12px; }
.server-group + .server-group { margin-top: 10px; padding-top: 10px; border-top: 1px solid var(--loa-border); }
.server-name { flex: 0 0 60px; padding-top: 8px; color: var(--loa-muted); font-size: 11px; font-weight: 650; }
.sibling-list { display: flex; flex: 1; flex-wrap: wrap; gap: 8px; min-width: 0; }
.sibling-card { display: flex; flex: 0 1 190px; flex-direction: column; gap: 5px; min-width: 150px; max-width: 100%; padding: 9px 11px; border: 1px solid var(--loa-border); border-radius: 9px; color: var(--loa-text); background: linear-gradient(145deg, rgba(255,255,255,.025), transparent 55%), var(--loa-slot); cursor: pointer; text-align: left; transition: border-color .16s ease, background .16s ease, transform .16s ease, box-shadow .16s ease; }
.sibling-card:hover { border-color: rgba(234,179,8,.45); background-color: rgba(234,179,8,.06); transform: translateY(-1px); }
.sibling-card.active { border-color: rgba(234,179,8,.72); background: linear-gradient(125deg, rgba(245,158,11,.14), rgba(234,179,8,.045)), var(--loa-slot); box-shadow: inset 0 0 0 1px rgba(234,179,8,.1); }
.sibling-card-meta { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.sibling-name { overflow: hidden; font-size: 12px; font-weight: 750; text-overflow: ellipsis; white-space: nowrap; }
.sibling-class { overflow: hidden; color: var(--loa-muted); font-size: 10px; text-overflow: ellipsis; white-space: nowrap; }
.sibling-level { flex: 0 0 auto; color: var(--loa-gold-soft); font-size: 11px; font-weight: 750; white-space: nowrap; }

@media (max-width: 600px) {
  .expedition-panel { padding: 13px; }
  .expedition-controls { gap: 7px; }
  .server-group { display: block; }
  .server-name { display: block; padding: 0 0 7px; }
  .sibling-list { gap: 6px; }
  .sibling-card { flex-basis: 150px; min-width: 130px; padding: 8px; }
}
</style>

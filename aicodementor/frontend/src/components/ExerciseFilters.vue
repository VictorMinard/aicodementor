<script setup lang="ts">
import { ref } from 'vue'

const emit = defineEmits<{
  (e: 'search-triggered', filters: { subject: string, difficulty: string }): void
}>()

const subject = ref('')
const difficulty = ref('')

function onSearch() {
  emit('search-triggered', {
    subject: subject.value,
    difficulty: difficulty.value
  })
}
</script>

<template>
  <div class="box mb-5 has-background-light">
    <div class="columns is-vcentered">
      <div class="column">
        <div class="field">
          <label class="label">Sujet / Concept</label>
          <div class="control has-icons-left">
            <input
                class="input"
                type="text"
                placeholder="Ex: boucles, stream..."
                v-model="subject"
                @keyup.enter="onSearch"
            >
            <span class="icon is-small is-left">
              <i class="fas fa-search"></i>
            </span>
          </div>
        </div>
      </div>

      <div class="column is-narrow">
        <div class="field">
          <label class="label">Niveau</label>
          <div class="control has-icons-left">
            <div class="select">
              <select v-model="difficulty" @change="onSearch">
                <option value="">Tout voir</option>
                <option value="L1">L1</option>
                <option value="L2">L2</option>
                <option value="L3">L3</option>
                <option value="M1">M1</option>
                <option value="M2">M2</option>
              </select>
            </div>
            <span class="icon is-small is-left">
              <i class="fas fa-layer-group"></i>
            </span>
          </div>
        </div>
      </div>

      <div class="column is-narrow">
        <div class="field">
          <label class="label">&nbsp;</label>
          <div class="control">
            <button class="button is-primary" @click="onSearch">
              Rechercher
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
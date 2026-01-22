<script setup lang="ts">
import type { ExerciseWithStatus } from '@/types'
import { RouterLink } from 'vue-router'

defineProps<{
  exercise: ExerciseWithStatus
}>()

function getButtonText(status: ExerciseWithStatus['status']) {
  switch (status) {
    case 'finished':
      return 'Revoir'
    case 'in-progress':
      return 'Continuer'
    case 'not-started':
    default:
      return 'Commencer'
  }
}
</script>

<template>
  <div class="card">
    <div class="card-content">
      <div class="content">
        <p class="title is-4">{{ exercise.title }}</p>
        <p class="subtitle is-6">
          Difficulté : <span class="tag is-info">{{ exercise.difficulty }}</span>
        </p>
      </div>
    </div>
    <footer class="card-footer">
      <RouterLink
          :to="'/exercise/' + exercise.id"
          class="card-footer-item"
      >
        {{ getButtonText(exercise.status) }}
      </RouterLink>
    </footer>
  </div>
</template>

<style scoped>
.card {
  margin-bottom: 1.5rem;
}
</style>
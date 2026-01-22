<script setup lang="ts">
import { onMounted, computed, ref } from 'vue'
import { useExerciseStore } from '@/stores/exerciseStore'
import { useSubmissionStore } from '@/stores/submissionStore'
import { useUserStore } from '@/stores/userStore'
import { storeToRefs } from 'pinia'
import ExerciseCard from '@/components/ExerciseCard.vue'
import ExerciseFilters from '@/components/ExerciseFilters.vue' // <<<< 1. IMPORT ICI
import type { ExerciseWithStatus, ExerciseStatus, Student } from '@/types'

const props = defineProps<{ id: string }>()
const exerciseStore = useExerciseStore()
const { exercises, isLoading } = storeToRefs(exerciseStore)
const submissionStore = useSubmissionStore()
const { submissions } = storeToRefs(submissionStore)
const userStore = useUserStore()
const studentName = ref('')

function handleSearch(filters: { subject: string, difficulty: string }) {
  exerciseStore.searchExercises(filters.difficulty, filters.subject)
}

const enhancedExercises = computed((): ExerciseWithStatus[] => {
  return exercises.value.map(exercise => {
    const submission = submissions.value.find(sub => sub.exerciseID === exercise.id)
    if (!submission) {
      return { ...exercise, status: 'not-started', submissionId: null }
    }
    const status: ExerciseStatus = submission.finished ? 'finished' : 'in-progress'
    return { ...exercise, status: status, submissionId: submission.id }
  })
})

onMounted(async () => {
  exerciseStore.fetchExercises()
  submissionStore.fetchSubmissions(props.id)

  if (userStore.currentUser && userStore.currentUser.id === Number(props.id)) {
    studentName.value = userStore.currentUser.firstName
  } else {
    try {
      const response = await fetch(`/api/students/${props.id}`)
      if (response.ok) {
        const student: Student = await response.json()
        studentName.value = student.firstName
      }
    } catch (e) {
      studentName.value = "Étudiant #" + props.id
    }
  }
})
</script>

<template>
  <div class="exercise-list container is-fluid section">

    <div class="level mb-6">
      <div class="level-left">
        <div class="level-item">
          <div>
            <p class="subtitle is-5 mb-1">
              Étudiant :
              <span class="has-text-primary has-text-weight-bold" v-if="studentName">
                {{ studentName }}
              </span>
            </p>
            <h1 class="title is-2">
              Exercices Disponibles
            </h1>
          </div>
        </div>
      </div>
    </div>

    <ExerciseFilters @search-triggered="handleSearch" />
    <div v-if="isLoading" class="notification is-light">Chargement...</div>

    <div v-else-if="enhancedExercises.length > 0" class="columns is-multiline">
      <div v-for="ex in enhancedExercises" :key="ex.id" class="column is-one-third">
        <ExerciseCard :exercise="ex" />
      </div>
    </div>

    <div v-else class="notification is-warning">
      Aucun exercice ne correspond à votre recherche.
    </div>
  </div>
</template>
<script setup lang="ts">
import {onMounted, ref} from 'vue'
import {useUserStore} from '@/stores/userStore'
import {useRouter} from 'vue-router'
import type {Exercise} from '@/types'
import ConfirmModal from '@/components/ConfirmModal.vue'
import {useToast} from "vue-toastification" // Pour les notifications

const userStore = useUserStore()
const router = useRouter()
const toast = useToast()
const exercises = ref<Exercise[]>([])
const isLoading = ref(false)
const showDeleteModal = ref(false)
const exerciseToDeleteId = ref<number | null>(null)

async function fetchTeacherExercises() {
  if (!userStore.currentUser) return

  isLoading.value = true
  try {
    const response = await fetch(`/api/teachers/${userStore.currentUser.id}/exercises`)
    if (response.ok) {
      exercises.value = await response.json()
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur de chargement des exercices.")
  } finally {
    isLoading.value = false
  }
}

function goToCreate() {
  router.push('/create-exercise')
}

function goToEdit(id: number) {
  router.push(`/edit-exercise/${id}`)
}

function askToDelete(id: number) {
  exerciseToDeleteId.value = id
  showDeleteModal.value = true
}

async function confirmDelete() {
  showDeleteModal.value = false
  if (exerciseToDeleteId.value === null) return
  try {
    const response = await fetch(`/api/exercises/${exerciseToDeleteId.value}`, {
      method: 'DELETE'
    })
    if (response.ok) {
      exercises.value = exercises.value.filter(ex => ex.id !== exerciseToDeleteId.value)
      toast.success("Exercice supprimé avec succès.")
    } else {
      toast.error("Erreur lors de la suppression.")
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur réseau.")
  } finally {
    exerciseToDeleteId.value = null
  }
}

onMounted(() => {
  if (!userStore.currentUser) {
    router.push('/')
    return
  }
  fetchTeacherExercises()
})
</script>

<template>
  <div class="teacher-dashboard container is-fluid section">

    <div class="level mb-6">
      <div class="level-left">
        <div class="level-item">
          <div>
            <p class="subtitle is-5 mb-1">
              Professeur :
              <span class="has-text-primary has-text-weight-bold" v-if="userStore.currentUser">
                {{ userStore.currentUser.firstName }}
              </span>
            </p>
            <h1 class="title is-2">
              Mes Exercices
            </h1>
          </div>
        </div>
      </div>
      <div class="level-right">
        <div class="level-item">
          <button class="button is-success is-medium" @click="goToCreate">
            <span class="icon"><i class="fas fa-magic"></i></span>
            <span>Générer un exercice</span>
          </button>
        </div>
      </div>
    </div>

    <div v-if="isLoading" class="notification is-light">Chargement...</div>

    <div v-else-if="exercises.length > 0" class="columns is-multiline">
      <div v-for="ex in exercises" :key="ex.id" class="column is-one-third">
        <div class="card h-100">
          <header class="card-header">
            <p class="card-header-title">
              {{ ex.title }}
            </p>
            <button class="card-header-icon" aria-label="difficulty">
              <span class="tag is-info">{{ ex.difficulty }}</span>
            </button>
          </header>
          <div class="card-content">
            <div class="content">
              {{ ex.description.length > 100 ? ex.description.substring(0, 100) + '...' : ex.description }}
            </div>
          </div>
          <footer class="card-footer">
            <a href="#" class="card-footer-item has-text-info" @click.prevent="goToEdit(ex.id)">
              <span class="icon is-small mr-1"><i class="fas fa-edit"></i></span>
              Éditer
            </a>
            <a href="#" class="card-footer-item has-text-danger" @click.prevent="askToDelete(ex.id)">
              <span class="icon is-small mr-1"><i class="fas fa-trash"></i></span>
              Supprimer
            </a>
          </footer>
        </div>
      </div>
    </div>

    <div v-else class="notification is-warning">
      Vous n'avez créé aucun exercice pour le moment. Commencez par en générer un !
    </div>

    <ConfirmModal
        :is-open="showDeleteModal"
        title="Supprimer l'exercice"
        message="Êtes-vous sûr de vouloir supprimer cet exercice ? Cette action est irréversible et supprimera également toutes les soumissions des étudiants liées."
        type="is-danger"
        @confirm="confirmDelete"
        @cancel="showDeleteModal = false"
    />

  </div>
</template>

<style scoped>
/* Force la carte à prendre toute la hauteur */
.h-100 {
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* Pousse le footer vers le bas */
.card-content {
  flex-grow: 1;
}
</style>
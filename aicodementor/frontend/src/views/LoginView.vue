<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const identifiant = ref('')
const role = ref<'student' | 'teacher'>('student')
const userStore = useUserStore()
const router = useRouter()
const isLoading = ref(false)
const errorMessage = ref('')

async function handleSubmit() {
  if (!identifiant.value) {
    errorMessage.value = "Veuillez entrer un identifiant."
    return
  }
  isLoading.value = true
  errorMessage.value = ''
  const success = await userStore.loginOrCreateUser(identifiant.value, role.value)
  if (success && userStore.currentUser) {
    const userId = userStore.currentUser.id
    if (role.value === 'student') {
      if (!userId) {
        errorMessage.value = "Erreur: ID utilisateur non trouvé après connexion."
        isLoading.value = false
        return
      }
      router.push({ name: 'student-dashboard', params: { id: userId } })
    } else {
      router.push('/teacher-dashboard')
    }
  } else {
    errorMessage.value = "Une erreur est survenue lors de la création de l'utilisateur."
    isLoading.value = false
  }
}
</script>

<template>
  <div class="columns is-centered">
    <div class="column is-half">
      <div class="box">
        <h1 class="title is-2 has-text-centered">Bienvenue</h1>

        <form @submit.prevent="handleSubmit">
          <div class="field">
            <label class="label">Identifiant</label>
            <div class="control">
              <input
                  v-model="identifiant"
                  class="input"
                  type="text"
                  placeholder="Entrez votre nom d'utilisateur"
              >
            </div>
          </div>

          <div class="field has-text-centered">
            <label class="label">Vous êtes :</label>
            <div class="buttons has-addons is-centered">
              <button
                  type="button"
                  :class="['button', { 'is-primary': role === 'student' }]"
                  @click="role = 'student'"
              >
                Étudiant
              </button>
              <button
                  type="button"
                  :class="['button', { 'is-primary': role === 'teacher' }]"
                  @click="role = 'teacher'"
              >
                Enseignant
              </button>
            </div>
          </div>

          <div class="field">
            <button
                type="submit"
                :class="['button is-primary is-fullwidth', { 'is-loading': isLoading }]"
            >
              Entrer
            </button>
          </div>

          <div v-if="errorMessage" class="notification is-danger is-light">
            {{ errorMessage }}
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<style scoped>
.box {
  margin-top: 5rem;
}
</style>
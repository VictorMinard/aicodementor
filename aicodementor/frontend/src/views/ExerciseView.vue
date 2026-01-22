<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useExerciseStore } from '@/stores/exerciseStore'
import { useUserStore } from '@/stores/userStore'
import { useSubmissionStore } from '@/stores/submissionStore'
import { storeToRefs } from 'pinia'
import { RouterLink } from 'vue-router'
import type { Submission } from '@/types'
import { VueMonacoEditor } from '@guolao/vue-monaco-editor'
import { useToast } from "vue-toastification"

const props = defineProps<{ id: string }>()
const exerciseStore = useExerciseStore()
const userStore = useUserStore()
const submissionStore = useSubmissionStore()
const toast = useToast()
const { currentExercise, isLoading } = storeToRefs(exerciseStore)
const { submissions } = storeToRefs(submissionStore)
const codeContent = ref('')
const existingSubmission = ref<Submission | null>(null)
const isSubmitting = ref(false)
const tips = ref('')
const isGeneratingTips = ref(false)
const activeTab = ref<'code' | 'tests' | 'console'>('code')
const testResult = ref<{ success: boolean; output: string; errors: string[]; } | null>(null)
const editorOptions = {automaticLayout: true, formatOnType: true, formatOnPaste: true, minimap: { enabled: false }, fontSize: 14}

onMounted(async () => {
  await exerciseStore.fetchExerciseById(props.id)
  if (userStore.currentUser) {
    await submissionStore.fetchSubmissions(userStore.currentUser.id)
    const found = submissions.value.find(s => s.exerciseID === Number(props.id))
    if (found) {
      existingSubmission.value = found
      codeContent.value = found.solutionSend || ''
    } else if (currentExercise.value) {
      codeContent.value = currentExercise.value.template
    }
  }
})

async function askForTips() {
  if (!testResult.value || testResult.value.success) return
  isGeneratingTips.value = true
  tips.value = ''
  try {
    const response = await fetch('/api/llm/tips', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({statement: currentExercise.value?.description || '', code: codeContent.value, errors: testResult.value.errors.join('\n') + '\n' + testResult.value.output})})
    if (response.ok) {
      tips.value = await response.text()
    } else {
      toast.error("Impossible de générer un indice.")
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur réseau.")
  } finally {
    isGeneratingTips.value = false
  }
}

async function submitAndTest() {
  if (!userStore.currentUser) return toast.error("Vous devez être connecté.")
  const testsCode = currentExercise.value?.uniTests
  if (!testsCode) return toast.error("Erreur : Pas de tests associés.")
  isSubmitting.value = true
  testResult.value = null
  tips.value = ''
  try {
    const response = await fetch('/api/execute/tests', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ solution: codeContent.value, tests: testsCode })})
    const result = await response.json()
    testResult.value = result
    activeTab.value = 'console'
    const isSuccess = result.success
    const payload: Partial<Submission> = {studentID: userStore.currentUser.id, exerciseID: Number(props.id), solutionSend: codeContent.value, finished: isSuccess}
    if (existingSubmission.value) payload.id = existingSubmission.value.id
    const saved = await submissionStore.saveSubmission(payload)
    if (saved) existingSubmission.value = saved
    if (isSuccess) {
      toast.success("BRAVO ! Exercice validé.")
    } else {
      toast.error("Certains tests ont échoué. Regardez la console.")
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur système.")
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <div class="exercise-view container is-fluid section">
    <div class="mb-5">
      <RouterLink
          v-if="userStore.currentUser"
          :to="{ name: 'student-dashboard', params: { id: userStore.currentUser.id } }"
          class="button is-link is-light"
      >
        <span class="icon is-small"><i class="fas fa-arrow-left"></i></span>
        <span>Retour</span>
      </RouterLink>
    </div>

    <div v-if="isLoading" class="notification is-light">Chargement...</div>

    <div v-else-if="currentExercise" class="columns is-desktop">

      <div class="column is-half" style="max-height: 85vh; overflow-y: auto;">
        <div class="content">
          <h1 class="title is-2">{{ currentExercise.title }}</h1>
          <div class="tags mb-4">
            <span class="tag is-info is-light">{{ currentExercise.difficulty }}</span>
            <span v-if="existingSubmission?.finished" class="tag is-success">Validé</span>
            <span v-else class="tag is-warning">En cours</span>
          </div>
          <h3 class="title is-4">Énoncé</h3>
          <p class="exercise-description">{{ currentExercise.description }}</p>
        </div>
      </div>

      <div class="column is-half">

        <div class="tabs is-boxed mb-0">
          <ul>
            <li :class="{'is-active': activeTab === 'code'}">
              <a @click="activeTab = 'code'">
                <span class="icon is-small"><i class="fas fa-code"></i></span>
                <span>Code</span>
              </a>
            </li>
            <li :class="{'is-active': activeTab === 'console'}">
              <a @click="activeTab = 'console'">
                <span class="icon is-small"><i class="fas fa-terminal"></i></span>
                <span>Résultats</span>
                <span v-if="testResult" class="tag is-rounded ml-2" :class="testResult.success ? 'is-success' : 'is-danger'">
                  {{ testResult.success ? '✓' : '!' }}
                </span>
              </a>
            </li>
          </ul>
        </div>

        <div style="height: 600px; border-top: 0; position: relative; display: flex; flex-direction: column;">

          <vue-monaco-editor
              v-show="activeTab === 'code'"
              v-model:value="codeContent"
              theme="vs-dark"
              language="java"
              :options="editorOptions"
          />

          <div v-if="activeTab === 'console'" class="console-view p-4" style="overflow-y: auto; height: 100%; background-color: #1e1e1e; color: #d4d4d4; font-family: monospace;">

            <div v-if="!testResult">
              <p class="has-text-grey">Aucun résultat. Cliquez sur "Soumettre & Tester".</p>
            </div>

            <div v-else>
              <div class="notification is-light mb-4" :class="testResult.success ? 'is-success' : 'is-danger'">
                <strong>{{ testResult.success ? 'SUCCÈS' : 'ÉCHEC' }}</strong>
                <p v-if="testResult.success">Tous les tests sont passés avec succès !</p>
                <p v-else>Votre code ne passe pas tous les tests.</p>
              </div>

              <div v-if="testResult.errors && testResult.errors.length > 0" class="mb-4">
                <h4 class="title is-6 has-text-danger mb-2">Erreurs / Tests échoués :</h4>
                <div v-for="(err, index) in testResult.errors" :key="index" class="box has-background-danger-light p-3 mb-2" style="border-left: 4px solid #f14668;">
                  {{ err }}
                </div>
              </div>

              <div v-if="testResult.output">
                <h4 class="title is-6 has-text-white mb-2">Sortie Console :</h4>
                <pre class="has-background-black has-text-success">{{ testResult.output }}</pre>
              </div>
            </div>
          </div>

          <transition name="fade">
            <div v-if="testResult && !testResult.success" class="mt-4 mb-5">

              <div v-if="!tips">
                <button
                    class="button is-info is-light is-fullwidth"
                    @click="askForTips"
                    :class="{'is-loading': isGeneratingTips}"
                >
                  <span class="icon"><i class="fas fa-lightbulb"></i></span>
                  <span>J'ai besoin d'un indice</span>
                </button>
              </div>

              <div v-else class="notification is-info is-light">
                <button class="delete" @click="tips = ''"></button>
                <div class="media">
                  <div class="media-left">
                    <span class="icon is-large"><i class="fas fa-user-astronaut fa-2x"></i></span>
                  </div>
                  <div class="media-content">
                    <strong>Conseil du Mentor :</strong>
                    <p style="white-space: pre-wrap;">{{ tips }}</p>
                  </div>
                </div>
              </div>

            </div>
          </transition>

        </div>

        <button
            class="button is-primary is-fullwidth mt-3 is-medium"
            @click="submitAndTest"
            :class="{'is-loading': isSubmitting}"
        >
          <span class="icon"><i class="fas fa-play"></i></span>
          <span>Soumettre & Tester</span>
        </button>

      </div>
    </div>

    <div v-else class="notification is-danger">Impossible de charger l'exercice.</div>
  </div>
</template>

<style scoped>
.container.is-fluid { padding: 1.5rem; }
.exercise-description { white-space: pre-line; }
.tabs { margin-bottom: 0 !important; }
.console-view pre { white-space: pre-wrap; word-wrap: break-word; }
</style>
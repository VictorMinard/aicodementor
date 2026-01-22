<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useExerciseStore } from '@/stores/exerciseStore'
import { useRouter } from 'vue-router'
import { storeToRefs } from 'pinia'
import { VueMonacoEditor } from '@guolao/vue-monaco-editor'
import ConfirmModal from '@/components/ConfirmModal.vue'
import {useToast} from "vue-toastification";
import {useUserStore} from "@/stores/userStore.ts";

const props = defineProps<{ id: string }>()
const router = useRouter()
const exerciseStore = useExerciseStore()
const { currentExercise } = storeToRefs(exerciseStore)
const showRegenModal = ref(false)
const toast = useToast();
const userStore = useUserStore()
const showRegenSolutionModal = ref(false)
const isRegeneratingSolution = ref(false)
const title = ref('')
const description = ref('')
const difficulty = ref('L1')
const template = ref('')
const concepts = ref('')
const solution = ref('')
const savedUnitTests = ref('')
const savedTeacherId = ref(0)
const activeTab = ref<'template' | 'solution' | 'tests'>('template')
const isTesting = ref(false)
const isRegenerating = ref(false)
const editorOptions = {automaticLayout: true, formatOnType: true, formatOnPaste: true, minimap: { enabled: false }, fontSize: 14, scrollBeyondLastLine: false}

onMounted(async () => {
  await exerciseStore.fetchExerciseById(props.id)
  if (currentExercise.value) {
    title.value = currentExercise.value.title
    description.value = currentExercise.value.description
    difficulty.value = currentExercise.value.difficulty
    template.value = currentExercise.value.template
    concepts.value = currentExercise.value.concepts || ''
    solution.value = currentExercise.value.solution || ''
    savedUnitTests.value = currentExercise.value.uniTests || ''
    savedTeacherId.value = currentExercise.value.teacherID || 0
  }
})

function askToRegenerateSolution() {
  if (!description.value || !template.value) {
    toast.error("Il faut un énoncé et un squelette pour générer une solution.")
    return
  }
  showRegenSolutionModal.value = true
}

async function confirmRegenerateSolution() {
  showRegenSolutionModal.value = false
  isRegeneratingSolution.value = true
  try {
    const response = await fetch('/api/llm/regenerate-solution', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({statement: description.value, codeSkeleton: template.value})})
    if (response.ok) {
      const data = await response.json()
      solution.value = data.solution
      toast.success("Solution régénérée !")
    } else {
      toast.error("Erreur lors de la régénération")
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur réseau")
  } finally {
    isRegeneratingSolution.value = false
  }
}

async function runTests() {
  if (!solution.value || !savedUnitTests.value) {
    toast.error("Impossible de tester : Solution ou Tests manquants.")
    return
  }
  isTesting.value = true
  try {
    const response = await fetch('/api/execute/tests', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({solution: solution.value, tests: savedUnitTests.value})})
    const result = await response.json()
    if (result.success) {
      toast.success("SUCCÈS !\nTout est correct.\n\n" + result.output)
    } else {
      let msg = "ÉCHEC\n"
      if (result.errors && result.errors.length > 0) {
        msg += "Erreurs :\n" + result.errors.join('\n')
      }
      if (result.output) {
        msg += "\nLogs:\n" + result.output
      }
      toast.error(msg)
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur système lors de l'exécution.")
  } finally {
    isTesting.value = false
  }
}

function askToRegenerate() {
  if (!solution.value) {
    toast.error("Pas de solution pour baser les tests !")
    return
  }
  showRegenModal.value = true
}

async function confirmRegenerateTests() {
  showRegenModal.value = false
  isRegenerating.value = true
  try {
    const response = await fetch('/api/llm/regenerate-tests', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({solution: solution.value, tests: savedUnitTests.value || "// Pas de tests précédents"})})
    if (response.ok) {
      const data = await response.json()
      savedUnitTests.value = data.unitTests
      toast.success("Tests régénérés !")
    } else {
      const errorText = await response.text()
      toast.error("Erreur lors de la régénération")
    }
  } catch (e) {
    console.error(e)
    toast.error("Erreur réseau")
  } finally {
    isRegenerating.value = false
  }
}

async function updateExercise() {
  if (!userStore.currentUser) {
    toast.error("Vous devez être connecté pour sauvegarder !")
    return
  }
  const updatedExercise = {title: title.value, description: description.value, difficulty: difficulty.value, template: template.value, solution: solution.value, uniTests: savedUnitTests.value, concepts : concepts.value, state: true, teacherID: savedTeacherId.value}

  try {
    const response = await fetch(`/api/exercises/${props.id}`, {method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(updatedExercise)})
    if (response.ok) {
      toast.success("Exercice mis à jour !")
      router.push('/teacher-dashboard')
    } else {
      toast.error("Erreur lors de la mise à jour")
    }
  } catch (e) {
    console.error(e)
  }
}
</script>

<template>
  <div class="container is-fluid section">
    <h1 class="title">Éditer l'exercice</h1>

    <div v-if="currentExercise" class="box">
      <div class="columns">
        <div class="column is-half">
          <div class="field">
            <label class="label">Titre</label>
            <div class="control">
              <input class="input" type="text" v-model="title">
            </div>
          </div>

          <div class="field">
            <label class="label">Concepts / Mots-clés (pour la recherche)</label>
            <div class="control">
              <input class="input" type="text" v-model="concepts" placeholder="Ex: boucles, récursivité, tableaux">
            </div>
          </div>

          <div class="field">
            <label class="label">Difficulté</label>
            <div class="control">
              <div class="select">
                <select v-model="difficulty">
                  <option>L1</option>
                  <option>L2</option>
                  <option>L3</option>
                  <option>M1</option>
                  <option>M2</option>
                </select>
              </div>
            </div>
          </div>

          <div class="field">
            <label class="label">Énoncé</label>
            <div class="control">
              <textarea class="textarea" rows="12" v-model="description"></textarea>
            </div>
          </div>
        </div>

        <div class="column is-half">
          <div class="tabs is-boxed mb-0">
            <ul>
              <li :class="{'is-active': activeTab === 'template'}">
                <a @click="activeTab = 'template'">
                  <span class="icon is-small"><i class="fas fa-code"></i></span>
                  <span>Squelette</span>
                </a>
              </li>
              <li :class="{'is-active': activeTab === 'solution'}">
                <a @click="activeTab = 'solution'">
                  <span class="icon is-small"><i class="fas fa-check"></i></span>
                  <span>Solution</span>
                </a>
              </li>
              <li :class="{'is-active': activeTab === 'tests'}">
                <a @click="activeTab = 'tests'">
                  <span class="icon is-small"><i class="fas fa-vial"></i></span>
                  <span>Tests</span>
                </a>
              </li>
            </ul>
          </div>

          <div class="field">
            <div class="control" style="height: 500px; border: 1px solid #dbdbdb; border-top: 0;">

              <vue-monaco-editor
                  v-if="activeTab === 'template'"
                  v-model:value="template"
                  theme="vs-dark"
                  language="java"
                  :options="editorOptions"
              />

              <vue-monaco-editor
                  v-if="activeTab === 'solution'"
                  v-model:value="solution"
                  theme="vs-dark"
                  language="java"
                  :options="editorOptions"
              />
              <div v-if="activeTab === 'solution'" class="level mt-2">
                <div class="level-left">
                  <p class="help">Solution générée par l'IA.</p>
                </div>
                <div class="level-right">
                  <button
                      class="button is-info is-small"
                      @click="askToRegenerateSolution"
                      :class="{'is-loading': isRegeneratingSolution}"
                  >
                    <span class="icon"><i class="fas fa-magic"></i></span>
                    <span>Régénérer Solution</span>
                  </button>
                </div>
              </div>

              <vue-monaco-editor
                  v-if="activeTab === 'tests'"
                  v-model:value="savedUnitTests"
                  theme="vs-dark"
                  language="java"
                  :options="editorOptions"
              />

            </div>

            <div v-if="activeTab === 'tests'" class="level mt-2">
              <div class="level-left">
                <p class="help">Vérifiez que les tests passent avec la solution actuelle.</p>
              </div>
              <div class="level-right">
                <button
                    class="button is-warning is-small"
                    @click="runTests"
                    :class="{'is-loading': isTesting}"
                >
                  <span class="icon"><i class="fas fa-play"></i></span>
                  <span>Vérifier les tests (Run)</span>
                </button>
                <button
                    v-if="activeTab === 'tests'"
                    class="button is-info is-small mr-2"
                    @click="askToRegenerate"
                    :class="{'is-loading': isRegenerating}"
                >
                  <span class="icon"><i class="fas fa-sync"></i></span>
                  <span>Régénérer Tests</span>
                </button>

              </div>
            </div>

            <p class="help" v-if="activeTab === 'template'">Ce que l'étudiant verra.</p>
            <p class="help" v-else-if="activeTab === 'solution'">La solution de référence.</p>

          </div>
        </div>
      </div>

      <div class="buttons is-right">
        <button class="button" @click="router.push('/teacher-dashboard')">Annuler</button>
        <button class="button is-primary" @click="updateExercise">Enregistrer les modifications</button>
      </div>
    </div>

    <div v-else class="notification is-warning">Chargement des données...</div>
    <ConfirmModal
        :is-open="showRegenModal"
        title="Régénération par l'IA"
        message="Attention, cela va écraser les tests actuels par une nouvelle version générée par l'IA basée sur votre solution. Voulez-vous continuer ?"
        type="is-warning"
        @confirm="confirmRegenerateTests"
        @cancel="showRegenModal = false"
    />
    <ConfirmModal
        :is-open="showRegenSolutionModal"
        title="Régénération de la Solution"
        message="Attention, l'IA va écraser la solution actuelle en se basant sur l'énoncé et le squelette. Vos modifications manuelles sur la solution seront perdues."
        type="is-warning"
        @confirm="confirmRegenerateSolution"
        @cancel="showRegenSolutionModal = false"
    />

  </div>
</template>

<style scoped>
.tabs { margin-bottom: 0 !important; }
</style>
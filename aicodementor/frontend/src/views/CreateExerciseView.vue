<script setup lang="ts">
import {ref} from 'vue'
import {useUserStore} from '@/stores/userStore'
import {useRouter} from 'vue-router'
import {VueMonacoEditor} from '@guolao/vue-monaco-editor'
import {useToast} from "vue-toastification";
import ConfirmModal from '@/components/ConfirmModal.vue'

const userStore = useUserStore()
const router = useRouter()
const toast = useToast();
const showRegenModal = ref(false)
const prompt = ref('')
const isLoading = ref(false)
const generatedResult = ref<any>(null)
const showRegenSolutionModal = ref(false)
const exerciseTitle = ref('')
const editableStatement = ref('')
const editableCode = ref('')
const editableSolution = ref('')
const editableTests = ref('')
const editableDifficulty = ref('')
const editableConcepts = ref('')
const isRegeneratingSolution = ref(false)
const activeTab = ref<'template' | 'solution' | 'tests'>('template')
const editorOptions = {
  automaticLayout: true,
  formatOnType: true,
  formatOnPaste: true,
  minimap: {enabled: false},
  fontSize: 14,
  scrollBeyondLastLine: false
}
const isRegenerating = ref(false)
const isTesting = ref(false)

function askToRegenerateSolution() {
  if (!editableStatement.value || !editableCode.value) {
    toast.error("Il faut un énoncé et un squelette pour générer une solution.")
    return
  }
  showRegenSolutionModal.value = true
}

async function confirmRegenerateSolution() {
  showRegenSolutionModal.value = false

  isRegeneratingSolution.value = true
  try {
    const response = await fetch('/api/llm/regenerate-solution', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({statement: editableStatement.value, codeSkeleton: editableCode.value})})
    if (response.ok) {
      const data = await response.json()
      editableSolution.value = data.solution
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

function askToRegenerate() {
  if (!editableSolution.value) {
    toast.error("Pas de solution pour baser les tests !")
    return
  }
  showRegenModal.value = true
}

async function confirmRegenerateTests() {
  showRegenModal.value = false
  isRegenerating.value = true
  try {
    const response = await fetch('/api/llm/regenerate-tests', {method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({solution: editableSolution.value, tests: editableTests.value || "// Pas de tests précédents"})})
    if (response.ok) {
      const data = await response.json()
      editableTests.value = data.unitTests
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

async function generateExercise() {
  if (!prompt.value) return
  isLoading.value = true
  generatedResult.value = null
  activeTab.value = 'template'
  try {
    const response = await fetch('/api/llm/generate', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({text: prompt.value})})
    if (!response.ok) throw new Error("Erreur de génération")
    const data = await response.json()
    generatedResult.value = data
    exerciseTitle.value = "Exercice sur : " + prompt.value
    editableConcepts.value = prompt.value
    editableStatement.value = data.statement
    editableCode.value = data.codeSkeleton
    editableSolution.value = data.solution
    editableTests.value = data.unitTests
    const validDifficulties = ['L1', 'L2', 'L3', 'M1', 'M2']
    editableDifficulty.value = validDifficulties.includes(data.difficulty) ? data.difficulty : 'L1'
  } catch (e) {
    console.error(e)
    toast.error("Erreur lors de la génération.")
  } finally {
    isLoading.value = false
  }
}

async function saveExercise() {
  if (!userStore.currentUser) {
    toast.error("Vous devez être connecté pour sauvegarder !")
    return
  }
  const exerciseToSave = {title: exerciseTitle.value, description: editableStatement.value, difficulty: editableDifficulty.value, template: editableCode.value, concepts: editableConcepts.value, solution: editableSolution.value, uniTests: editableTests.value, state: true, teacherID: userStore.currentUser.id}
  try {
    const response = await fetch('/api/exercises', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify(exerciseToSave)})
    if (response.ok) {
      toast.success("Exercice créé avec succès !")
      router.push('/teacher-dashboard')
    } else {
      toast.error("Erreur lors de la sauvegarde")
    }
  } catch (e) {
    console.error(e)
  }
}

async function runTests() {
  if (!editableSolution.value || !editableTests.value) {
    toast.error("Il faut une solution et des tests pour vérifier !")
    return
  }
  isTesting.value = true
  try {
    const response = await fetch('/api/execute/tests', {method: 'POST', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({solution: editableSolution.value, tests: editableTests.value})})
    const result = await response.json()
    if (result.success) {
      toast.success("SUCCÈS !\n" + result.output)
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
</script>

<template>
  <div class="container is-fluid section">
    <h1 class="title is-2 mb-5">Générateur d'Exercices (IA)</h1>

    <div class="box">
      <div class="field">
        <label class="label">Sujet de l'exercice</label>
        <div class="control">
          <textarea
              class="textarea"
              rows="2"
              placeholder="Ex: Les boucles while..."
              v-model="prompt"
          ></textarea>
        </div>
      </div>
      <div class="field">
        <button
            class="button is-primary"
            @click="generateExercise"
            :class="{'is-loading': isLoading}"
            :disabled="!prompt || isLoading"
        >
          <span class="icon"><i class="fas fa-magic"></i></span>
          <span>Générer</span>
        </button>
      </div>
    </div>

    <div v-if="generatedResult" class="box has-background-white-ter">
      <h2 class="title is-4">Personnalisation avant publication</h2>

      <div class="columns">
        <div class="column is-half">
          <div class="field">
            <label class="label">Titre</label>
            <div class="control">
              <input class="input" type="text" v-model="exerciseTitle">
            </div>
          </div>

          <div class="field">
            <label class="label">Concepts / Mots-clés (pour la recherche)</label>
            <div class="control">
              <input class="input" type="text" v-model="editableConcepts" placeholder="Ex: boucles, récursivité, tableaux">
            </div>
          </div>

          <div class="field">
            <label class="label">Difficulté</label>
            <div class="control">
              <div class="select">
                <select v-model="editableDifficulty">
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
              <textarea class="textarea" rows="15" v-model="editableStatement"></textarea>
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
                  v-model:value="editableCode"
                  theme="vs-dark"
                  language="java"
                  :options="editorOptions"
              />

              <vue-monaco-editor
                  v-if="activeTab === 'solution'"
                  v-model:value="editableSolution"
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
                  v-model:value="editableTests"
                  theme="vs-dark"
                  language="java"
                  :options="editorOptions"
              />

            </div>
            <div v-if="activeTab === 'tests'" class="level mt-2">
              <div class="level-left">
                <p class="help">Vérifiez que les tests correspondent à la solution.</p>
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

            <p class="help" v-if="activeTab === 'template'">Code vu par l'étudiant.</p>
            <p class="help" v-else-if="activeTab === 'solution'">Réponse complète.</p>
            <p class="help" v-else>Tests JUnit qui valideront la réponse de l'étudiant.</p>
          </div>
        </div>
      </div>

      <div class="field is-grouped is-grouped-right">
        <div class="control">
          <button class="button is-text" @click="generatedResult = null">Annuler</button>
        </div>
        <div class="control">
          <button class="button is-success is-medium" @click="saveExercise">
            <span class="icon"><i class="fas fa-check"></i></span>
            <span>Valider et Sauvegarder</span>
          </button>
        </div>
      </div>
    </div>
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
.tabs {
  margin-bottom: 0 !important;
}
</style>
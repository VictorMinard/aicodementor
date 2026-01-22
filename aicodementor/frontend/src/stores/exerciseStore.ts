import { defineStore } from "pinia";
import type {Exercise} from "@/types.ts";
import { ref } from 'vue'

export const useExerciseStore = defineStore('exercises', () => {
    const exercises = ref<Exercise[]>([])
    const currentExercise = ref<Exercise | null>(null)
    const isLoading = ref(false)

    async function fetchExercises() {
        try {
            const response = await fetch('/api/exercises')
            const data: Exercise[] = await response.json()
            exercises.value = data.filter(ex => ex.state)
        } catch (error) {
            console.error(error)
        }
    }

    async function searchExercises(difficulty: string, subject: string) {
        isLoading.value = true
        try {
            const params = new URLSearchParams()
            if (difficulty) params.append('difficulty', difficulty)
            if (subject) params.append('subject', subject)
            const response = await fetch(`/api/exercises/search?${params.toString()}`)
            const data: Exercise[] = await response.json()
            exercises.value = data.filter(ex => ex.state)
        } catch (error) {
            console.error(error)
        } finally {
            isLoading.value = false
        }
    }

    async function fetchExerciseById(exerciseId: string) {
        if (!exerciseId) return
        isLoading.value = true
        currentExercise.value = null
        try {
            const response = await fetch(`/api/exercises/${exerciseId}`)
            if (!response.ok) {
                throw new Error("Impossible de charger l'exercice")
            }
            currentExercise.value = await response.json()
        } catch (error) {
            console.error(error)
        } finally {
            isLoading.value = false
        }
    }
    return { exercises, fetchExercises, currentExercise, isLoading, fetchExerciseById, searchExercises }
})
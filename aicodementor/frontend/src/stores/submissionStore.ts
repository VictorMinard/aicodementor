import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Submission } from '@/types'

export const useSubmissionStore = defineStore('submissions', () => {
    const submissions = ref<Submission[]>([])
    const isLoading = ref(false)

    async function fetchSubmissions(studentId: string | number) {
        if (!studentId) return
        isLoading.value = true
        try {
            const response = await fetch(`/api/students/${studentId}/submissions`)
            if (!response.ok) {
                throw new Error('Erreur lors de la récupération des soumissions')
            }
            const data: Submission[] = await response.json()
            submissions.value = data
        } catch (error) {
            console.error(error)
            submissions.value = []
        } finally {
            isLoading.value = false
        }
    }

    async function saveSubmission(submission: Partial<Submission>) {
        isLoading.value = true
        try {
            let url = '/api/submissions'
            let method = 'POST'
            if (submission.id) {
                url += `/${submission.id}`
                method = 'PUT'
            }
            const response = await fetch(url, {method: method, headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(submission)})
            if (!response.ok) throw new Error('Erreur lors de la sauvegarde')
            return await response.json()
        } catch (error) {
            console.error(error)
            return null
        } finally {
            isLoading.value = false
        }
    }
    return { submissions, isLoading, fetchSubmissions, saveSubmission }
})
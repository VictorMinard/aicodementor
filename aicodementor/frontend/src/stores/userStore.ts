import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Student } from '@/types' // Assurez-vous d'exporter Student de types.ts
import type { Teacher } from '@/types' // Assurez-vous d'exporter Teacher de types.ts

export const useUserStore = defineStore('user', () => {
    const currentUser = ref<Student | Teacher | null>(null)
    const userRole = ref<'student' | 'teacher' | null>(null)

    async function loginOrCreateUser(identifiant: string, role: 'student' | 'teacher'): Promise<boolean> {
        let endpoint = ''
        let body = ''
        if (role === 'student') {
            endpoint = '/api/students'
            body = JSON.stringify({firstName: identifiant, lastName: identifiant, adress: "Adresse par défaut"})
        } else {
            endpoint = '/api/teachers'
            body = JSON.stringify({firstName: identifiant, lastName: identifiant})
        }
        try {
            const response = await fetch(endpoint, {method: 'POST', headers: {'Content-Type': 'application/json'}, body: body})
            if (!response.ok) {
                console.error("Échec de la création de l'utilisateur", await response.text())
                return false
            }
            const createdUser: Student | Teacher = await response.json()
            currentUser.value = createdUser
            userRole.value = role
            sessionStorage.setItem('user', JSON.stringify(createdUser))
            sessionStorage.setItem('role', role)
            return true
        } catch (error) {
            console.error("Erreur lors de la connexion/création:", error)
            return false
        }
    }
    return { currentUser, userRole, loginOrCreateUser }
})
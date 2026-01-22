import { createRouter, createWebHistory } from 'vue-router'
import StudentDashboard from '../views/StudentDashboard.vue'
import TeacherDashboard from "@/views/TeacherDashboard.vue";
import LoginView from "@/views/LoginView.vue";
import ExerciseView from "../views/ExerciseView.vue"
import CreateExerciseView from "@/views/CreateExerciseView.vue";
import EditExerciseView from "@/views/EditExerciseView.vue";


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: LoginView
    },
    {
      path: '/student/:id',
      name: 'student-dashboard',
      component: StudentDashboard,
      props: true
    },
    {
      path: '/teacher-dashboard',
      name: 'teacher-dashboard',
      component: TeacherDashboard
    },
    {
      path: '/exercise/:id',
      name: 'exercise-view',
      component: ExerciseView,
      props: true
    },
    {
      path: '/create-exercise',
      name: 'create-exercise',
      component: CreateExerciseView
    },
    {
      path: '/edit-exercise/:id',
      name: 'edit-exercise',
      component: EditExerciseView,
      props: true
    }
  ]
})

export default router

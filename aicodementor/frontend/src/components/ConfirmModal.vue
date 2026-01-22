<script setup lang="ts">
defineProps<{
  isOpen: boolean;
  title: string;
  message: string;
  type?: 'is-info' | 'is-danger' | 'is-warning' | 'is-success';
}>()

const emit = defineEmits(['confirm', 'cancel'])
</script>

<template>
  <div class="modal" :class="{ 'is-active': isOpen }">
    <div class="modal-background" @click="$emit('cancel')"></div>
    <div class="modal-card">
      <header class="modal-card-head" :class="type || 'is-info'">
        <p class="modal-card-title has-text-white">{{ title }}</p>
        <button class="delete" aria-label="close" @click="$emit('cancel')"></button>
      </header>
      <section class="modal-card-body">
        {{ message }}
      </section>
      <footer class="modal-card-foot" style="justify-content: flex-end;">
        <button class="button" @click="$emit('cancel')">Annuler</button>
        <button class="button" :class="type || 'is-info'" @click="$emit('confirm')">
          Confirmer
        </button>
      </footer>
    </div>
  </div>
</template>

<style scoped>
.modal-card-head.is-warning { background-color: #ffe08a; }
.modal-card-head.is-danger { background-color: #f14668; }
.modal-card-head.is-success { background-color: #48c774; }
.modal-card-head.is-info { background-color: #3e8ed0; }
</style>
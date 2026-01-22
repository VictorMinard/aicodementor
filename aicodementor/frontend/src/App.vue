<script setup lang="ts">
import { RouterView } from 'vue-router'
</script>

<template>
  <nav class="navbar is-primary" role="navigation" aria-label="main navigation">
    <div class="navbar-brand">
      <a class="navbar-item" href="/">
        <strong class="title">AICodeMentor</strong>
      </a>
    </div>
  </nav>

  <section class="section">
    <div class="container">
      <RouterView />
    </div>
  </section>
</template>

<style scoped>
.section {
  padding-top: 1.5rem;
}
</style>

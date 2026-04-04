<template>
  <div id="app" class="sui-wrapper">
    <ribbon></ribbon>

    <!-- Sidebar — hidden on auth pages -->
    <app-sidebar v-if="showSidebar" />

    <!-- Main content -->
    <div class="sui-main" :class="{ 'p-0': !showSidebar }">
      <router-view></router-view>

      <b-modal id="login-page" v-model="loginModalOpen" hide-footer lazy>
        <template #modal-title>
          <span data-cy="loginTitle" id="login-title" v-text="t$('login.title')"></span>
        </template>
        <login-form></login-form>
      </b-modal>

      <jhi-footer v-if="showSidebar"></jhi-footer>
    </div>
  </div>
</template>

<script lang="ts" src="./app.component.ts"></script>

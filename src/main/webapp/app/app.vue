<template>
  <div id="app" class="font-outfit">
    <ribbon />

    <template v-if="showSidebar">
      <div class="min-h-screen xl:flex">
        <app-sidebar />
        <app-backdrop />
        <div
          class="flex-1 transition-all duration-300 ease-in-out min-w-0"
          :class="isExpanded || isHovered ? 'lg:ml-[270px]' : 'lg:ml-[90px]'"
        >
          <app-header />
          <div class="p-4 mx-auto max-w-screen-2xl md:p-6">
            <router-view />
          </div>
        </div>
      </div>
    </template>

    <template v-else>
      <router-view />
    </template>

    <b-modal id="login-page" v-model="loginModalOpen" hide-footer lazy>
      <template #modal-title>
        <span data-cy="loginTitle" id="login-title" v-text="t$('login.title')"></span>
      </template>
      <login-form />
    </b-modal>
  </div>
</template>

<script lang="ts" src="./app.component.ts"></script>

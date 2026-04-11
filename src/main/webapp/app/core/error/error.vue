<template>
  <div class="relative flex flex-col items-center justify-center min-h-screen p-6 overflow-hidden z-1">
    <CommonGridShape />
    <div class="mx-auto w-full max-w-[472px] text-center">
      <h1 class="mb-6 font-bold text-gray-800 text-title-md dark:text-white/90 xl:text-title-2xl" v-text="t$('error.title')"></h1>

      <!-- Generic error -->
      <div
        v-if="errorMessage"
        class="mb-6 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
      >
        {{ errorMessage }}
      </div>

      <!-- 403 Forbidden -->
      <div
        v-if="error403"
        class="mb-6 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
        v-text="t$('error.http.403')"
      ></div>

      <!-- 404 Not Found -->
      <div v-if="error404" class="mb-6">
        <p class="text-6xl font-bold text-gray-300 dark:text-gray-700 mb-4">404</p>
        <p class="text-base text-gray-700 dark:text-gray-400" v-text="t$('error.http.404')"></p>
      </div>

      <router-link
        to="/"
        class="inline-flex items-center justify-center rounded-lg border border-gray-300 bg-white px-5 py-3.5 text-sm font-medium text-gray-700 shadow-theme-xs hover:bg-gray-50 hover:text-gray-800 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-400 dark:hover:bg-white/[0.03] dark:hover:text-gray-200"
      >
        Back to Home Page
      </router-link>
    </div>
  </div>
</template>

<script lang="ts" src="./error.component.ts"></script>

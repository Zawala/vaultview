<template>
  <div class="mx-auto max-w-2xl">
    <div class="rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-white/[0.03]" v-if="user">
      <h2 class="mb-6 text-xl font-semibold text-gray-800 dark:text-white/90">
        {{ t$('userManagement.detail.title') }}
        <span class="text-brand-500">[{{ user.login }}]</span>
      </h2>

      <dl class="space-y-4">
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.login') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90 flex items-center gap-2">
            <span>{{ user.login }}</span>
            <span
              v-if="user.activated"
              class="inline-flex rounded-full bg-success-50 px-2.5 py-0.5 text-xs font-medium text-success-700 dark:bg-success-500/10 dark:text-success-400"
              >{{ t$('userManagement.activated') }}</span
            >
            <span
              v-if="!user.activated"
              class="inline-flex rounded-full bg-error-50 px-2.5 py-0.5 text-xs font-medium text-error-700 dark:bg-error-500/10 dark:text-error-400"
              >{{ t$('userManagement.deactivated') }}</span
            >
          </dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.firstName') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.firstName }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.lastName') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.lastName }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.email') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.email }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.langKey') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.langKey }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.createdBy') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.createdBy }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.createdDate') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">
            <span v-if="user.createdDate">{{ formatDate(user.createdDate) }}</span>
          </dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.lastModifiedBy') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">{{ user.lastModifiedBy }}</dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.lastModifiedDate') }}</dt>
          <dd class="text-sm text-gray-800 dark:text-white/90">
            <span v-if="user.lastModifiedDate">{{ formatDate(user.lastModifiedDate) }}</span>
          </dd>
        </div>
        <div class="flex flex-col sm:flex-row sm:gap-4">
          <dt class="w-48 shrink-0 text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('userManagement.profiles') }}</dt>
          <dd class="flex flex-wrap gap-1.5">
            <span
              v-for="authority of user.authorities"
              :key="authority"
              class="inline-flex rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-medium text-blue-700 dark:bg-blue-500/10 dark:text-blue-400"
              >{{ authority }}</span
            >
          </dd>
        </div>
      </dl>

      <div class="mt-6">
        <router-link custom v-slot="{ navigate }" :to="{ name: 'JhiUser' }">
          <button
            @click="navigate"
            class="inline-flex items-center gap-2 rounded-lg border border-gray-300 bg-white px-4 py-2.5 text-sm font-medium text-gray-700 shadow-theme-xs hover:bg-gray-50 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-300 dark:hover:bg-gray-700"
          >
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
            </svg>
            {{ t$('entity.action.back') }}
          </button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./user-management-view.component.ts"></script>

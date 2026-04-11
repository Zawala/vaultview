<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-800 dark:text-white/90" data-cy="healthPageHeading">{{ t$('health.title') }}</h2>
      <button
        class="inline-flex items-center gap-2 rounded-lg bg-brand-500 px-4 py-2.5 text-sm font-medium text-white shadow-theme-xs hover:bg-brand-600 transition"
        @click="refresh()"
        :disabled="updatingHealth"
      >
        <font-awesome-icon icon="sync" :spin="updatingHealth" />
        {{ t$('health.refreshButton') }}
      </button>
    </div>

    <div class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800">
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
          <thead>
            <tr class="bg-gray-50 dark:bg-white/[0.03]">
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('health.table.service') }}</th>
              <th class="px-5 py-3 text-center text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('health.table.status') }}</th>
              <th class="px-5 py-3 text-center text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('health.details.details') }}</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
            <tr v-for="health of healthData" :key="health.name" class="hover:bg-gray-50/50 dark:hover:bg-white/[0.02]">
              <td class="px-5 py-4 text-sm text-gray-800 dark:text-white/90">
                {{ t$('health.indicator.' + baseName(health.name)) }} {{ subSystemName(health.name) }}
              </td>
              <td class="px-5 py-4 text-center">
                <span class="inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium" :class="getBadgeClass(health.status)">
                  {{ t$('health.status.' + health.status) }}
                </span>
              </td>
              <td class="px-5 py-4 text-center">
                <a
                  class="cursor-pointer text-brand-500 hover:text-brand-600"
                  @click="showHealth(health)"
                  v-if="health.details || health.error"
                >
                  <font-awesome-icon icon="eye" />
                </a>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Health detail modal -->
    <div v-if="showHealthModal" class="fixed inset-0 z-[99999] flex items-center justify-center">
      <div class="fixed inset-0 bg-gray-400/50 backdrop-blur-sm" @click="showHealthModal = false"></div>
      <div class="relative w-full max-w-lg rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-gray-900">
        <div class="flex items-center justify-between mb-4">
          <h4 v-if="currentHealth" class="text-lg font-semibold text-gray-800 dark:text-white/90">
            {{ t$('health.indicator.' + baseName(currentHealth.name)) }} {{ subSystemName(currentHealth.name) }}
          </h4>
          <button @click="showHealthModal = false" class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
              <path d="M15 5L5 15M5 5l10 10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
            </svg>
          </button>
        </div>
        <health-modal :current-health="currentHealth"></health-modal>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./health.component.ts"></script>

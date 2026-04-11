<template>
  <div>
    <div v-if="currentHealth && currentHealth.details">
      <h5 class="mb-3 text-sm font-semibold text-gray-800 dark:text-white/90">{{ t$('health.details.properties') }}</h5>
      <div class="overflow-x-auto">
        <table class="min-w-full" aria-describedby="Health">
          <thead>
            <tr class="border-b border-gray-200 dark:border-gray-800">
              <th class="px-4 py-2 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">
                {{ t$('health.details.name') }}
              </th>
              <th class="px-4 py-2 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">
                {{ t$('health.details.value') }}
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
            <tr v-for="(item, index) in currentHealth.details.details" :key="index">
              <td class="px-4 py-2 text-sm text-gray-800 dark:text-white/90">{{ index }}</td>
              <td class="px-4 py-2 text-sm text-gray-600 dark:text-gray-400">{{ readableValue(item) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
    <div v-if="currentHealth && currentHealth.error">
      <h4 class="mb-2 text-sm font-semibold text-error-600 dark:text-error-400">{{ t$('health.details.error') }}</h4>
      <pre class="rounded-lg bg-gray-50 p-4 text-xs text-gray-800 dark:bg-gray-800 dark:text-gray-300 overflow-x-auto">{{
        currentHealth.error
      }}</pre>
    </div>
  </div>
</template>

<script lang="ts" src="./health-modal.component.ts"></script>

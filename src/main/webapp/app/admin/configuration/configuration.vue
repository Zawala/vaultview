<template>
  <div>
    <div class="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <h2 id="configuration-page-heading" class="text-xl font-semibold text-gray-800 dark:text-white/90" data-cy="configurationPageHeading">
        {{ t$('configuration.title') }}
      </h2>
    </div>

    <div v-if="allConfiguration && configuration">
      <div class="mb-6">
        <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('configuration.filter') }}</label>
        <input
          type="text"
          v-model="filtered"
          class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:text-white/90 sm:max-w-md"
        />
      </div>

      <h3 class="mb-4 text-lg font-semibold text-gray-800 dark:text-white/90">Spring configuration</h3>
      <div class="mb-8 overflow-hidden rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
        <div class="overflow-x-auto">
          <table class="min-w-full" aria-describedby="Configuration">
            <thead>
              <tr class="border-b border-gray-200 dark:border-gray-800">
                <th
                  @click="changeOrder('prefix')"
                  class="cursor-pointer w-2/5 px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200"
                >
                  {{ t$('configuration.table.prefix') }}
                </th>
                <th
                  @click="changeOrder('properties')"
                  class="cursor-pointer w-3/5 px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200"
                >
                  {{ t$('configuration.table.properties') }}
                </th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
              <tr v-for="entry in filteredConfiguration" :key="entry.prefix" class="hover:bg-gray-50 dark:hover:bg-white/[0.02]">
                <td class="px-5 py-3 text-sm font-medium text-gray-800 dark:text-white/90 align-top">{{ entry.prefix }}</td>
                <td class="px-5 py-3">
                  <div v-for="key in keys(entry.properties)" :key="key" class="flex gap-4 py-1 text-sm">
                    <span class="w-1/3 text-gray-600 dark:text-gray-400 font-mono text-xs break-all">{{ key }}</span>
                    <span class="w-2/3 text-right">
                      <span
                        class="inline-block rounded bg-gray-100 px-2 py-0.5 text-xs text-gray-700 dark:bg-gray-700 dark:text-gray-300 break-all"
                        >{{ entry.properties[key] }}</span
                      >
                    </span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div v-for="key in keys(allConfiguration)" :key="key" class="mb-8">
        <h4 class="mb-3 text-base font-semibold text-gray-800 dark:text-white/90">{{ key }}</h4>
        <div class="overflow-hidden rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
          <div class="overflow-x-auto">
            <table class="min-w-full" aria-describedby="Properties">
              <thead>
                <tr class="border-b border-gray-200 dark:border-gray-800">
                  <th class="w-2/5 px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">Property</th>
                  <th class="w-3/5 px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">Value</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
                <tr v-for="item of allConfiguration[key]" :key="item.key" class="hover:bg-gray-50 dark:hover:bg-white/[0.02]">
                  <td class="px-5 py-3 text-sm text-gray-600 dark:text-gray-400 font-mono text-xs break-all">{{ item.key }}</td>
                  <td class="px-5 py-3">
                    <span
                      class="inline-block rounded bg-gray-100 px-2 py-0.5 text-xs text-gray-700 dark:bg-gray-700 dark:text-gray-300 break-all"
                      >{{ item.val }}</span
                    >
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./configuration.component.ts"></script>

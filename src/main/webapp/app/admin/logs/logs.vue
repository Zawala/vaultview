<template>
  <div>
    <div class="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <h2 id="logs-page-heading" class="text-xl font-semibold text-gray-800 dark:text-white/90" data-cy="logsPageHeading">
        {{ t$('logs.title') }}
      </h2>
    </div>

    <div v-if="loggers">
      <p class="mb-4 text-sm text-gray-600 dark:text-gray-400">{{ t$('logs.nbloggers', { total: loggers.length }) }}</p>

      <div class="mb-6">
        <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('logs.filter') }}</label>
        <input
          type="text"
          v-model="filtered"
          class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:text-white/90 sm:max-w-md"
        />
      </div>

      <div class="overflow-hidden rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
        <div class="overflow-x-auto">
          <table class="min-w-full" aria-describedby="Logs">
            <thead>
              <tr class="border-b border-gray-200 dark:border-gray-800">
                <th
                  @click="changeOrder('name')"
                  class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200"
                >
                  {{ t$('logs.table.name') }}
                </th>
                <th
                  @click="changeOrder('level')"
                  class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200"
                >
                  {{ t$('logs.table.level') }}
                </th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
              <tr v-for="logger in filteredLoggers" :key="logger.name" class="hover:bg-gray-50 dark:hover:bg-white/[0.02]">
                <td class="px-5 py-3 text-xs text-gray-600 dark:text-gray-400 font-mono break-all">{{ logger.name }}</td>
                <td class="px-5 py-3">
                  <div class="flex flex-wrap gap-1">
                    <button
                      @click="updateLevel(logger.name, 'TRACE')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'TRACE'
                          ? 'bg-brand-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      TRACE
                    </button>
                    <button
                      @click="updateLevel(logger.name, 'DEBUG')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'DEBUG'
                          ? 'bg-success-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      DEBUG
                    </button>
                    <button
                      @click="updateLevel(logger.name, 'INFO')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'INFO'
                          ? 'bg-blue-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      INFO
                    </button>
                    <button
                      @click="updateLevel(logger.name, 'WARN')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'WARN'
                          ? 'bg-warning-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      WARN
                    </button>
                    <button
                      @click="updateLevel(logger.name, 'ERROR')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'ERROR'
                          ? 'bg-error-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      ERROR
                    </button>
                    <button
                      @click="updateLevel(logger.name, 'OFF')"
                      class="rounded px-2.5 py-1 text-xs font-medium transition-colors"
                      :class="
                        logger.level === 'OFF'
                          ? 'bg-gray-500 text-white'
                          : 'bg-gray-100 text-gray-600 hover:bg-gray-200 dark:bg-gray-700 dark:text-gray-300 dark:hover:bg-gray-600'
                      "
                    >
                      OFF
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./logs.component.ts"></script>

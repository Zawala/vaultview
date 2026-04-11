<template>
  <div>
    <div class="mb-4 flex flex-wrap gap-2">
      <button
        @click="threadDumpFilter = ''"
        class="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-white bg-brand-500 hover:bg-brand-600"
      >
        All <span class="rounded-full bg-white/20 px-1.5 py-0.5 text-[10px]">{{ threadDumpData.threadDumpAll }}</span>
      </button>
      <button
        @click="threadDumpFilter = 'RUNNABLE'"
        class="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-white bg-success-500 hover:bg-success-600"
      >
        Runnable <span class="rounded-full bg-white/20 px-1.5 py-0.5 text-[10px]">{{ threadDumpData.threadDumpRunnable }}</span>
      </button>
      <button
        @click="threadDumpFilter = 'WAITING'"
        class="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-white bg-blue-500 hover:bg-blue-600"
      >
        Waiting <span class="rounded-full bg-white/20 px-1.5 py-0.5 text-[10px]">{{ threadDumpData.threadDumpWaiting }}</span>
      </button>
      <button
        @click="threadDumpFilter = 'TIMED_WAITING'"
        class="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-white bg-warning-500 hover:bg-warning-600"
      >
        Timed Waiting <span class="rounded-full bg-white/20 px-1.5 py-0.5 text-[10px]">{{ threadDumpData.threadDumpTimedWaiting }}</span>
      </button>
      <button
        @click="threadDumpFilter = 'BLOCKED'"
        class="inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium text-white bg-error-500 hover:bg-error-600"
      >
        Blocked <span class="rounded-full bg-white/20 px-1.5 py-0.5 text-[10px]">{{ threadDumpData.threadDumpBlocked }}</span>
      </button>
    </div>

    <div class="mb-4">
      <label class="mb-1 block text-xs font-medium text-gray-700 dark:text-gray-300">Filter</label>
      <input
        type="text"
        v-model="threadDumpFilter"
        class="h-10 w-full rounded-lg border border-gray-300 bg-transparent px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:text-white/90"
      />
    </div>

    <div v-for="(entry, key1) of filteredThreadDump" :key="key1" class="mb-4">
      <div class="flex items-center gap-2 mb-2">
        <span class="inline-flex rounded-full px-2.5 py-0.5 text-xs font-medium text-white" :class="getBadgeClass(entry.threadState)">{{
          entry.threadState
        }}</span>
        <span class="text-sm font-medium text-gray-800 dark:text-white/90">{{ entry.threadName }}</span>
        <span class="text-xs text-gray-500 dark:text-gray-400">(ID {{ entry.threadId }})</span>
        <button @click="entry.show = !entry.show" class="text-xs text-brand-500 hover:text-brand-600 ml-auto">
          <span v-if="!entry.show" v-text="t$('metrics.jvm.threads.dump.show')"></span>
          <span v-else v-text="t$('metrics.jvm.threads.dump.hide')"></span>
        </button>
      </div>

      <div v-if="entry.show" class="mb-2 rounded-lg border border-gray-200 bg-gray-50 p-3 dark:border-gray-700 dark:bg-gray-800">
        <div
          v-for="(st, key2) of entry.stackTrace"
          :key="key2"
          class="text-xs text-gray-600 dark:text-gray-400 font-mono break-all leading-5"
        >
          {{ st.className }}.{{ st.methodName }}(<code class="text-brand-600 dark:text-brand-400"
            >{{ st.fileName }}:{{ st.lineNumber }}</code
          >)
        </div>
      </div>

      <div class="overflow-x-auto">
        <table class="min-w-full text-xs" aria-describedby="Metrics">
          <thead>
            <tr class="border-b border-gray-200 dark:border-gray-700">
              <th
                class="px-3 py-2 text-left font-medium text-gray-500 dark:text-gray-400"
                v-text="t$('metrics.jvm.threads.dump.blockedtime')"
              ></th>
              <th
                class="px-3 py-2 text-left font-medium text-gray-500 dark:text-gray-400"
                v-text="t$('metrics.jvm.threads.dump.blockedcount')"
              ></th>
              <th
                class="px-3 py-2 text-left font-medium text-gray-500 dark:text-gray-400"
                v-text="t$('metrics.jvm.threads.dump.waitedtime')"
              ></th>
              <th
                class="px-3 py-2 text-left font-medium text-gray-500 dark:text-gray-400"
                v-text="t$('metrics.jvm.threads.dump.waitedcount')"
              ></th>
              <th
                class="px-3 py-2 text-left font-medium text-gray-500 dark:text-gray-400"
                v-text="t$('metrics.jvm.threads.dump.lockname')"
              ></th>
            </tr>
          </thead>
          <tbody>
            <tr class="border-b border-gray-100 dark:border-gray-800">
              <td class="px-3 py-2 text-gray-600 dark:text-gray-400">{{ entry.blockedTime }}</td>
              <td class="px-3 py-2 text-gray-600 dark:text-gray-400">{{ entry.blockedCount }}</td>
              <td class="px-3 py-2 text-gray-600 dark:text-gray-400">{{ entry.waitedTime }}</td>
              <td class="px-3 py-2 text-gray-600 dark:text-gray-400">{{ entry.waitedCount }}</td>
              <td class="px-3 py-2 text-gray-600 dark:text-gray-400 max-w-[200px] truncate" :title="entry.lockName">
                <code class="text-xs">{{ entry.lockName }}</code>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./metrics-modal.component.ts"></script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h2 class="text-xl font-semibold text-gray-800 dark:text-white/90" data-cy="metricsPageHeading">{{ t$('metrics.title') }}</h2>
      <button
        class="inline-flex items-center gap-2 rounded-lg bg-brand-500 px-4 py-2.5 text-sm font-medium text-white shadow-theme-xs hover:bg-brand-600 transition"
        @click="refresh()"
      >
        <font-awesome-icon icon="sync" />
        {{ t$('metrics.refreshButton') }}
      </button>
    </div>

    <!-- JVM Metrics -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">{{ t$('metrics.jvm.title') }}</h3>
    <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6" v-if="!updatingMetrics">
      <!-- Memory -->
      <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
        <h4 class="text-sm font-semibold text-gray-800 dark:text-white/90 mb-3">{{ t$('metrics.jvm.memory.title') }}</h4>
        <div v-for="(entry, key) of metrics.jvm" :key="key" class="mb-3">
          <div class="text-xs text-gray-500 dark:text-gray-400 mb-1">
            <span v-if="entry.max !== -1"
              >{{ key }} ({{ formatNumber1(entry.used / 1048576) }}M / {{ formatNumber1(entry.max / 1048576) }}M)</span
            >
            <span v-else>{{ key }} {{ formatNumber1(entry.used / 1048576) }}M</span>
          </div>
          <div class="text-xs text-gray-400 dark:text-gray-500 mb-1">Committed: {{ formatNumber1(entry.committed / 1048576) }}M</div>
          <div v-if="entry.max !== -1" class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
            <div class="h-2 rounded-full bg-success-500" :style="{ width: (entry.used * 100) / entry.max + '%' }"></div>
          </div>
        </div>
      </div>

      <!-- Threads -->
      <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
        <h4 class="text-sm font-semibold text-gray-800 dark:text-white/90 mb-3">{{ t$('metrics.jvm.threads.title') }}</h4>
        <div class="space-y-2.5">
          <div>
            <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mb-1">
              <span>{{ t$('metrics.jvm.threads.runnable') }}</span
              ><span>{{ threadStats.threadDumpRunnable }}</span>
            </div>
            <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
              <div
                class="h-2 rounded-full bg-success-500"
                :style="{ width: (threadStats.threadDumpRunnable * 100) / (threadStats.threadDumpAll || 1) + '%' }"
              ></div>
            </div>
          </div>
          <div>
            <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mb-1">
              <span>{{ t$('metrics.jvm.threads.timedwaiting') }}</span
              ><span>{{ threadStats.threadDumpTimedWaiting }}</span>
            </div>
            <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
              <div
                class="h-2 rounded-full bg-warning-500"
                :style="{ width: (threadStats.threadDumpTimedWaiting * 100) / (threadStats.threadDumpAll || 1) + '%' }"
              ></div>
            </div>
          </div>
          <div>
            <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mb-1">
              <span>{{ t$('metrics.jvm.threads.waiting') }}</span
              ><span>{{ threadStats.threadDumpWaiting }}</span>
            </div>
            <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
              <div
                class="h-2 rounded-full bg-warning-500"
                :style="{ width: (threadStats.threadDumpWaiting * 100) / (threadStats.threadDumpAll || 1) + '%' }"
              ></div>
            </div>
          </div>
          <div>
            <div class="flex justify-between text-xs text-gray-500 dark:text-gray-400 mb-1">
              <span>{{ t$('metrics.jvm.threads.blocked') }}</span
              ><span>{{ threadStats.threadDumpBlocked }}</span>
            </div>
            <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
              <div
                class="h-2 rounded-full bg-error-500"
                :style="{ width: (threadStats.threadDumpBlocked * 100) / (threadStats.threadDumpAll || 1) + '%' }"
              ></div>
            </div>
          </div>
        </div>
        <div class="mt-3 text-sm text-gray-600 dark:text-gray-400">
          Total: {{ threadStats.threadDumpAll }}
          <a class="cursor-pointer text-brand-500 hover:text-brand-600 ml-2" @click="openModal()">
            <font-awesome-icon icon="eye" />
          </a>
        </div>
      </div>

      <!-- System -->
      <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
        <h4 class="text-sm font-semibold text-gray-800 dark:text-white/90 mb-3">System</h4>
        <div class="space-y-2 text-sm text-gray-600 dark:text-gray-400">
          <div class="flex justify-between">
            <span>Uptime</span><span>{{ convertMillisecondsToDuration(metrics.processMetrics['process.uptime']) }}</span>
          </div>
          <div class="flex justify-between">
            <span>Start time</span><span>{{ formatDate(metrics.processMetrics['process.start.time']) }}</span>
          </div>
          <div class="flex justify-between">
            <span>Process CPU</span><span>{{ formatNumber2(100 * metrics.processMetrics['process.cpu.usage']) }}%</span>
          </div>
          <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
            <div class="h-2 rounded-full bg-success-500" :style="{ width: 100 * metrics.processMetrics['process.cpu.usage'] + '%' }"></div>
          </div>
          <div class="flex justify-between">
            <span>System CPU</span><span>{{ formatNumber2(100 * metrics.processMetrics['system.cpu.usage']) }}%</span>
          </div>
          <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
            <div class="h-2 rounded-full bg-success-500" :style="{ width: 100 * metrics.processMetrics['system.cpu.usage'] + '%' }"></div>
          </div>
          <div class="flex justify-between">
            <span>CPU count</span><span>{{ metrics.processMetrics['system.cpu.count'] }}</span>
          </div>
          <div class="flex justify-between">
            <span>Load avg 1m</span><span>{{ formatNumber2(metrics.processMetrics['system.load.average.1m']) }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- GC -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">{{ t$('metrics.jvm.gc.title') }}</h3>
    <div v-if="!updatingMetrics && isObjectExisting(metrics, 'garbageCollector')" class="mb-6">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
        <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
          <div class="text-xs text-gray-500 dark:text-gray-400 mb-2">
            GC Live/Max Data Size ({{ formatNumber1(metrics.garbageCollector['jvm.gc.live.data.size'] / 1048576) }}M /
            {{ formatNumber1(metrics.garbageCollector['jvm.gc.max.data.size'] / 1048576) }}M)
          </div>
          <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
            <div
              class="h-2 rounded-full bg-success-500"
              :style="{
                width: (100 * metrics.garbageCollector['jvm.gc.live.data.size']) / metrics.garbageCollector['jvm.gc.max.data.size'] + '%',
              }"
            ></div>
          </div>
        </div>
        <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
          <div class="text-xs text-gray-500 dark:text-gray-400 mb-2">
            GC Promoted/Allocated ({{ formatNumber1(metrics.garbageCollector['jvm.gc.memory.promoted'] / 1048576) }}M /
            {{ formatNumber1(metrics.garbageCollector['jvm.gc.memory.allocated'] / 1048576) }}M)
          </div>
          <div class="h-2 w-full rounded-full bg-gray-100 dark:bg-gray-800">
            <div
              class="h-2 rounded-full bg-success-500"
              :style="{
                width:
                  (100 * metrics.garbageCollector['jvm.gc.memory.promoted']) / metrics.garbageCollector['jvm.gc.memory.allocated'] + '%',
              }"
            ></div>
          </div>
        </div>
        <div class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03]">
          <div class="text-sm text-gray-600 dark:text-gray-400 space-y-1">
            <div class="flex justify-between">
              <span>Classes loaded</span><span>{{ metrics.garbageCollector.classesLoaded }}</span>
            </div>
            <div class="flex justify-between">
              <span>Classes unloaded</span><span>{{ metrics.garbageCollector.classesUnloaded }}</span>
            </div>
          </div>
        </div>
      </div>
      <div class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800">
        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
            <thead>
              <tr class="bg-gray-50 dark:bg-white/[0.03]">
                <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400"></th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                  {{ t$('metrics.servicesstats.table.count') }}
                </th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                  {{ t$('metrics.servicesstats.table.mean') }}
                </th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                  {{ t$('metrics.servicesstats.table.min') }}
                </th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p50</th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p75</th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p95</th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p99</th>
                <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                  {{ t$('metrics.servicesstats.table.max') }}
                </th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
              <tr>
                <td class="px-5 py-3 text-sm text-gray-800 dark:text-white/90">jvm.gc.pause</td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ metrics.garbageCollector['jvm.gc.pause'].count }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause'].mean) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause']['0.0']) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause']['0.5']) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause']['0.75']) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause']['0.95']) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause']['0.99']) }}
                </td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                  {{ formatNumber2(metrics.garbageCollector['jvm.gc.pause'].max) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- HTTP Requests -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">{{ t$('metrics.jvm.http.title') }}</h3>
    <div
      v-if="!updatingMetrics && isObjectExisting(metrics, 'http.server.requests')"
      class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800 mb-6"
    >
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
          <thead>
            <tr class="bg-gray-50 dark:bg-white/[0.03]">
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">
                {{ t$('metrics.jvm.http.table.code') }}
              </th>
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">
                {{ t$('metrics.jvm.http.table.count') }}
              </th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                {{ t$('metrics.jvm.http.table.mean') }}
              </th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">
                {{ t$('metrics.jvm.http.table.max') }}
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
            <tr v-for="(entry, key) of metrics['http.server.requests']['percode']" :key="key">
              <td class="px-5 py-3 text-sm text-gray-800 dark:text-white/90">{{ key }}</td>
              <td class="px-5 py-3">
                <div class="flex items-center gap-2">
                  <div class="h-2 flex-1 rounded-full bg-gray-100 dark:bg-gray-800">
                    <div
                      class="h-2 rounded-full bg-success-500"
                      :style="{ width: (entry.count * 100) / metrics['http.server.requests']['all'].count + '%' }"
                    ></div>
                  </div>
                  <span class="text-sm text-gray-600 dark:text-gray-400">{{ formatNumber1(entry.count) }}</span>
                </div>
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ formatNumber2(filterNaN(entry.mean)) }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ formatNumber2(entry.max) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Endpoints -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">Endpoints requests (time in millisecond)</h3>
    <div v-if="!updatingMetrics" class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800 mb-6">
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
          <thead>
            <tr class="bg-gray-50 dark:bg-white/[0.03]">
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">Method</th>
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">Endpoint url</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Count</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Mean</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
            <template v-for="(entry, entryKey) of metrics.services">
              <tr v-for="(method, methodKey) of entry" :key="entryKey + '-' + methodKey">
                <td class="px-5 py-3 text-sm text-gray-800 dark:text-white/90">{{ methodKey }}</td>
                <td class="px-5 py-3 text-sm text-gray-600 dark:text-gray-400">{{ entryKey }}</td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ method.count }}</td>
                <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ formatNumber2(method.mean) }}</td>
              </tr>
            </template>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Cache -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">{{ t$('metrics.cache.title') }}</h3>
    <div
      v-if="!updatingMetrics && isObjectExisting(metrics, 'cache')"
      class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800 mb-6"
    >
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
          <thead>
            <tr class="bg-gray-50 dark:bg-white/[0.03]">
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">{{ t$('metrics.cache.cachename') }}</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Hits</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Misses</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Gets</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Puts</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Removals</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Evictions</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Hit %</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Miss %</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
            <tr v-for="(entry, key) of metrics.cache" :key="key">
              <td class="px-5 py-3 text-sm text-gray-800 dark:text-white/90">{{ key }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ entry['cache.gets.hit'] }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ entry['cache.gets.miss'] }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ entry['cache.gets.hit'] + entry['cache.gets.miss'] }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ entry['cache.puts'] }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ entry['cache.removals'] }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ entry['cache.evictions'] }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(filterNaN((100 * entry['cache.gets.hit']) / (entry['cache.gets.hit'] + entry['cache.gets.miss']))) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(filterNaN((100 * entry['cache.gets.miss']) / (entry['cache.gets.hit'] + entry['cache.gets.miss']))) }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- DataSource -->
    <h3 class="text-lg font-semibold text-gray-800 dark:text-white/90 mb-4">{{ t$('metrics.datasource.title') }}</h3>
    <div
      v-if="!updatingMetrics && isObjectExistingAndNotEmpty(metrics, 'databases')"
      class="overflow-hidden rounded-2xl border border-gray-200 dark:border-gray-800 mb-6"
    >
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200 dark:divide-gray-800">
          <thead>
            <tr class="bg-gray-50 dark:bg-white/[0.03]">
              <th class="px-5 py-3 text-left text-sm font-medium text-gray-500 dark:text-gray-400">
                {{ t$('metrics.datasource.usage') }} (active: {{ metrics.databases.active.value }}, min: {{ metrics.databases.min.value }},
                max: {{ metrics.databases.max.value }}, idle: {{ metrics.databases.idle.value }})
              </th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Count</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Mean</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Min</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p50</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p75</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p95</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">p99</th>
              <th class="px-5 py-3 text-right text-sm font-medium text-gray-500 dark:text-gray-400">Max</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-200 dark:divide-gray-800">
            <tr v-for="name in ['acquire', 'creation', 'usage']" :key="name">
              <td class="px-5 py-3 text-sm text-gray-800 dark:text-white/90 capitalize">{{ name }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">{{ metrics.databases[name].count }}</td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(filterNaN(metrics.databases[name].mean)) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(metrics.databases[name]['0.0']) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(metrics.databases[name]['0.5']) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(metrics.databases[name]['0.75']) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(metrics.databases[name]['0.95']) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(metrics.databases[name]['0.99']) }}
              </td>
              <td class="px-5 py-3 text-sm text-right text-gray-600 dark:text-gray-400">
                {{ formatNumber2(filterNaN(metrics.databases[name].max)) }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Thread dump modal -->
    <div v-if="showMetricsModal" class="fixed inset-0 z-[99999] flex items-center justify-center">
      <div class="fixed inset-0 bg-gray-400/50 backdrop-blur-sm" @click="showMetricsModal = false"></div>
      <div
        class="relative w-full max-w-3xl max-h-[80vh] overflow-y-auto rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-gray-900"
      >
        <div class="flex items-center justify-between mb-4">
          <h4 class="text-lg font-semibold text-gray-800 dark:text-white/90">{{ t$('metrics.jvm.threads.dump.title') }}</h4>
          <button @click="showMetricsModal = false" class="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300">
            <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
              <path d="M15 5L5 15M5 5l10 10" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
            </svg>
          </button>
        </div>
        <metrics-modal :thread-dump="threadData"></metrics-modal>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./metrics.component.ts"></script>

<template>
  <div>
    <!-- Page title -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-white">Wallet Dashboard</h1>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">Overview of wallets, balances, and ledger activity</p>
    </div>

    <!-- Stat cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4 mb-6">
      <div
        v-for="card in statCards"
        :key="card.label"
        class="rounded-2xl border border-gray-200 bg-white p-5 dark:border-gray-800 dark:bg-white/[0.03] md:p-6"
      >
        <div class="flex items-center justify-center w-12 h-12 rounded-xl" :class="card.iconBg">
          <component :is="card.icon" :size="22" :class="card.iconColor" />
        </div>
        <div class="flex items-end justify-between mt-5">
          <div>
            <span class="text-sm text-gray-500 dark:text-gray-400">{{ card.label }}</span>
            <h4 class="mt-1 font-bold text-gray-800 text-title-sm dark:text-white/90">
              <span v-if="loading" class="inline-block w-16 h-7 bg-gray-100 dark:bg-gray-800 rounded animate-pulse"></span>
              <span v-else>{{ card.value }}</span>
            </h4>
          </div>
          <span class="text-xs font-medium text-gray-500 dark:text-gray-400">{{ card.change }}</span>
        </div>
      </div>
    </div>

    <!-- Charts row -->
    <div class="grid grid-cols-12 gap-4 mb-6">
      <!-- Bar chart: transaction breakdown -->
      <div
        class="col-span-12 xl:col-span-5 overflow-hidden rounded-2xl border border-gray-200 bg-white px-5 pt-5 dark:border-gray-800 dark:bg-white/[0.03] sm:px-6 sm:pt-6"
      >
        <div class="mb-4">
          <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Transaction Breakdown</h3>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5" v-html="barChartDescription"></p>
        </div>
        <div v-if="barChartReady" class="-mx-2">
          <VueApexCharts type="bar" height="200" :options="barChartOptions" :series="barChartSeries" />
        </div>
        <div v-else class="h-[200px] flex items-center justify-center">
          <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
        </div>
        <!-- Legend -->
        <div class="grid grid-cols-2 gap-3 mt-4 pb-5">
          <div v-for="item in barLegend" :key="item.label" class="flex items-center gap-2.5">
            <div class="flex items-center justify-center w-8 h-8 rounded-lg" :class="item.bg">
              <component :is="item.icon" :size="14" :class="item.color" />
            </div>
            <div>
              <p class="text-xs text-gray-500 dark:text-gray-400 uppercase font-semibold tracking-wide">{{ item.label }}</p>
              <p class="text-sm font-bold text-gray-800 dark:text-white">{{ item.value }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Line chart: 7-day volume -->
      <div
        class="col-span-12 xl:col-span-7 overflow-hidden rounded-2xl border border-gray-200 bg-white px-5 pt-5 dark:border-gray-800 dark:bg-white/[0.03] sm:px-6 sm:pt-6"
      >
        <div class="mb-4">
          <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Multi-Currency Volume</h3>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">{{ lineChartDescription }}</p>
        </div>
        <div v-if="lineChartReady" class="-mx-2">
          <VueApexCharts type="area" height="220" :options="lineChartOptions" :series="lineChartSeries" />
        </div>
        <div v-else class="h-[220px] flex items-center justify-center">
          <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
        </div>
      </div>
    </div>

    <!-- Table + Timeline -->
    <div class="grid grid-cols-12 gap-4">
      <div class="col-span-12 xl:col-span-8">
        <recent-transactions />
      </div>
      <div class="col-span-12 xl:col-span-4">
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] h-full">
          <div class="px-5 pt-5 pb-2 sm:px-6 sm:pt-6">
            <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Ledger Activity</h3>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5" v-html="timelineDescription"></p>
          </div>
          <div class="px-5 pb-5 sm:px-6">
            <div v-if="loading" class="space-y-3">
              <div v-for="i in 4" :key="i" class="flex items-start gap-3">
                <div class="w-8 h-8 rounded-full bg-gray-100 dark:bg-gray-800 animate-pulse flex-shrink-0"></div>
                <div class="flex-1 space-y-1.5">
                  <div class="h-3 bg-gray-100 dark:bg-gray-800 rounded animate-pulse w-3/4"></div>
                  <div class="h-2.5 bg-gray-100 dark:bg-gray-800 rounded animate-pulse w-1/2"></div>
                </div>
              </div>
            </div>
            <ul v-else-if="timelineItems.length" class="space-y-4">
              <li v-for="item in timelineItems" :key="item.id" class="flex items-start gap-3">
                <div class="flex items-center justify-center w-8 h-8 rounded-full flex-shrink-0" :class="timelineDotClass(item.color)">
                  <component :is="item.iconComp" :size="14" class="text-white" />
                </div>
                <div class="min-w-0">
                  <p class="text-sm font-medium text-gray-800 dark:text-white/90 truncate">{{ item.title }}</p>
                  <p class="text-xs text-gray-400 mt-0.5">{{ item.time }}</p>
                </div>
              </li>
            </ul>
            <p v-else class="text-sm text-gray-400 py-4 text-center">No recent activity</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./dashboard.component.ts"></script>

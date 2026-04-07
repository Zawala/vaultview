<template>
  <div>
    <!-- Page title -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-white">{{ title }}</h1>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">{{ subtitle }}</p>
    </div>

    <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
      <!-- Card header -->
      <div class="flex items-center justify-between flex-wrap gap-3 px-5 py-4 sm:px-6 border-b border-gray-100 dark:border-gray-800">
        <div>
          <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">{{ title }}</h3>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
            <span v-if="!loading">{{ totalCount.toLocaleString() }} entries total</span>
            <span v-else>Loading…</span>
          </p>
        </div>
        <!-- Filters -->
        <div class="flex items-center flex-wrap gap-2">
          <select
            v-model="filterType"
            class="h-9 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 text-sm text-gray-700 dark:text-gray-300 focus:outline-none focus:ring-2 focus:ring-brand-500/40"
          >
            <option value="">All types</option>
            <option v-for="t in entryTypes" :key="t" :value="t">{{ t }}</option>
          </select>
          <select
            v-model="filterDirection"
            class="h-9 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-900 px-3 text-sm text-gray-700 dark:text-gray-300 focus:outline-none focus:ring-2 focus:ring-brand-500/40"
          >
            <option value="">All directions</option>
            <option value="CREDIT">CREDIT</option>
            <option value="DEBIT">DEBIT</option>
          </select>
          <input
            v-model="filterPhone"
            type="text"
            placeholder="Filter by wallet…"
            class="h-9 w-44 rounded-lg border border-gray-200 dark:border-gray-700 bg-transparent px-3 text-sm text-gray-700 dark:text-gray-300 placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-500/40"
          />
        </div>
      </div>

      <!-- Body -->
      <div class="px-5 pb-5 sm:px-6 pt-0">
        <!-- Loading -->
        <div v-if="loading" class="py-10 flex items-center justify-center">
          <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
        </div>

        <!-- Error -->
        <div v-else-if="error" class="py-10 text-center text-sm text-error-500">Failed to load entries. Please refresh.</div>

        <!-- Empty -->
        <div v-else-if="displayEntries.length === 0" class="py-10 text-center text-sm text-gray-400 dark:text-gray-500">
          No entries found.
        </div>

        <!-- Table -->
        <div v-else class="overflow-x-auto">
          <table class="min-w-full" style="min-width: 820px">
            <thead>
              <tr class="border-b border-gray-100 dark:border-gray-800">
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">#</th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Wallet
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Type</th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Direction
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Amount
                </th>
                <th
                  v-if="showBalanceAfter"
                  class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide"
                >
                  Balance After
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Reference
                </th>
                <th class="py-3 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Date / Time
                </th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
              <tr v-for="e in displayEntries" :key="e.id" class="hover:bg-gray-50 dark:hover:bg-white/[0.02] transition-colors">
                <!-- ID -->
                <td class="py-3 pr-4">
                  <span class="font-mono text-xs text-gray-400 dark:text-gray-500">{{ e.id }}</span>
                </td>

                <!-- Wallet -->
                <td class="py-3 pr-4">
                  <span class="font-mono text-sm text-gray-700 dark:text-gray-300">{{ e.walletPhoneNumber }}</span>
                </td>

                <!-- Type badge -->
                <td class="py-3 pr-4">
                  <span
                    class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
                    :class="typeBadgeClass(e.entryType)"
                    >{{ e.entryType }}</span
                  >
                </td>

                <!-- Direction badge -->
                <td class="py-3 pr-4">
                  <span
                    class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
                    :class="
                      e.direction === 'CREDIT'
                        ? 'bg-success-50 text-success-700 dark:bg-success-500/10 dark:text-success-400'
                        : 'bg-error-50 text-error-700 dark:bg-error-500/10 dark:text-error-400'
                    "
                    >{{ e.direction === 'CREDIT' ? '↑ CREDIT' : '↓ DEBIT' }}</span
                  >
                </td>

                <!-- Amount -->
                <td class="py-3 pr-4">
                  <span
                    class="font-mono text-sm font-bold"
                    :class="e.direction === 'CREDIT' ? 'text-success-600 dark:text-success-400' : 'text-error-600 dark:text-error-400'"
                    >{{ e.direction === 'CREDIT' ? '+' : '-' }}{{ e.currency }}&nbsp;{{ formatAmount(e.amount) }}</span
                  >
                </td>

                <!-- Balance After -->
                <td v-if="showBalanceAfter" class="py-3 pr-4">
                  <span
                    class="font-mono text-sm"
                    :class="e.balanceAfter >= 0 ? 'text-success-600 dark:text-success-400' : 'text-error-600 dark:text-error-400'"
                    >{{ e.currency }} {{ formatAmount(e.balanceAfter) }}</span
                  >
                </td>

                <!-- Reference -->
                <td class="py-3 pr-4 max-w-[160px]">
                  <span class="font-mono text-xs text-gray-500 dark:text-gray-400 block truncate" :title="e.referenceId">{{
                    e.referenceId
                  }}</span>
                </td>

                <!-- Date -->
                <td class="py-3">
                  <span class="text-sm text-gray-500 dark:text-gray-400 whitespace-nowrap">{{ formatDate(e.createdAt) }}</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div v-if="!loading && !error" class="flex items-center justify-between pt-4 mt-2 border-t border-gray-100 dark:border-gray-800">
          <span class="text-xs text-gray-400 dark:text-gray-500">
            Page {{ currentPage + 1 }} of {{ totalPages }} &middot; {{ totalCount.toLocaleString() }} entries
          </span>
          <div class="flex gap-2">
            <button
              :disabled="currentPage === 0"
              @click="prevPage"
              class="h-8 px-3 rounded-lg border border-gray-200 dark:border-gray-700 text-xs font-semibold text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
            >
              ← Prev
            </button>
            <button
              :disabled="currentPage >= totalPages - 1"
              @click="nextPage"
              class="h-8 px-3 rounded-lg border border-gray-200 dark:border-gray-700 text-xs font-semibold text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
            >
              Next →
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import axios from 'axios';
import { computed, onMounted, ref } from 'vue';

const props = withDefaults(
  defineProps<{
    title?: string;
    subtitle?: string;
    showBalanceAfter?: boolean;
  }>(),
  {
    title: 'Ledger Entries',
    subtitle: 'Append-only record of every money movement',
    showBalanceAfter: false,
  },
);

interface LedgerEntryDetail {
  id: number;
  walletPhoneNumber: string;
  entryType: string;
  currency: string;
  direction: string;
  amount: number;
  balanceAfter: number;
  referenceId: string;
  createdAt: string;
}

const PAGE_SIZE = 20;
const entryTypes = ['DEPOSIT', 'PAYMENT', 'WITHDRAWAL', 'REVERSAL', 'FEE', 'ADJUSTMENT'];

const rawEntries = ref<LedgerEntryDetail[]>([]);
const totalCount = ref(0);
const currentPage = ref(0);
const loading = ref(true);
const error = ref(false);

const filterType = ref('');
const filterDirection = ref('');
const filterPhone = ref('');

const totalPages = computed(() => Math.max(1, Math.ceil(totalCount.value / PAGE_SIZE)));

const displayEntries = computed(() => {
  let list = rawEntries.value;
  if (filterType.value) list = list.filter(e => e.entryType === filterType.value);
  if (filterDirection.value) list = list.filter(e => e.direction === filterDirection.value);
  if (filterPhone.value.trim()) {
    const q = filterPhone.value.trim().toLowerCase();
    list = list.filter(e => e.walletPhoneNumber.toLowerCase().includes(q));
  }
  return list;
});

const load = async (page: number) => {
  loading.value = true;
  error.value = false;
  try {
    const [entriesRes, countRes] = await Promise.all([
      axios.get<LedgerEntryDetail[]>('/api/ledger/entries', { params: { page, size: PAGE_SIZE } }),
      page === 0 ? axios.get<number>('/api/ledger/count') : Promise.resolve(null),
    ]);
    rawEntries.value = entriesRes.data;
    if (countRes) totalCount.value = countRes.data;
  } catch (e) {
    error.value = true;
    console.error('Failed to load ledger entries', e);
  } finally {
    loading.value = false;
  }
};

const prevPage = () => {
  if (currentPage.value > 0) {
    currentPage.value--;
    load(currentPage.value);
  }
};

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) {
    currentPage.value++;
    load(currentPage.value);
  }
};

const formatAmount = (val: number): string =>
  Math.abs(Number(val)).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const formatDate = (iso: string): string => {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('en-GB', {
    day: '2-digit',
    month: 'short',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false,
  });
};

const typeBadgeClass = (type: string): string => {
  const map: Record<string, string> = {
    DEPOSIT: 'bg-success-50 text-success-700 dark:bg-success-500/10 dark:text-success-400',
    PAYMENT: 'bg-brand-50 text-brand-700 dark:bg-brand-500/10 dark:text-brand-400',
    WITHDRAWAL: 'bg-orange-50 text-orange-700 dark:bg-orange-500/10 dark:text-orange-400',
    REVERSAL: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
    FEE: 'bg-orange-50 text-orange-700 dark:bg-orange-500/10 dark:text-orange-400',
    ADJUSTMENT: 'bg-brand-50 text-brand-700 dark:bg-brand-500/10 dark:text-brand-400',
  };
  return map[type] ?? 'bg-gray-100 text-gray-600 dark:bg-gray-800 dark:text-gray-400';
};

onMounted(() => load(0));
</script>

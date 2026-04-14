<template>
  <div>
    <!-- Page title -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-gray-800 dark:text-white">Wallets</h1>
      <p class="text-sm text-gray-500 dark:text-gray-400 mt-1">All registered wallets and their per-currency cached balances</p>
    </div>

    <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
      <!-- Card header -->
      <div class="flex items-center justify-between flex-wrap gap-3 px-5 py-4 sm:px-6 border-b border-gray-100 dark:border-gray-800">
        <div>
          <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Wallet Registry</h3>
          <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
            <span v-if="!loading">{{ wallets.length.toLocaleString() }} wallets total</span>
            <span v-else>Loading…</span>
          </p>
        </div>
        <div>
          <input
            v-model="search"
            type="text"
            placeholder="Filter by phone…"
            class="h-9 rounded-lg border border-gray-200 dark:border-gray-700 bg-transparent px-3 text-sm text-gray-700 dark:text-gray-300 placeholder:text-gray-400 focus:outline-none focus:ring-2 focus:ring-brand-500/40 w-52"
          />
        </div>
      </div>

      <!-- Body -->
      <div class="px-5 pb-5 sm:px-6 pt-0">
        <!-- Loading skeleton -->
        <div v-if="loading" class="py-10 flex items-center justify-center">
          <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
        </div>

        <!-- Error -->
        <div v-else-if="error" class="py-10 text-center text-sm text-error-500">Failed to load wallets. Please refresh.</div>

        <!-- Empty -->
        <div v-else-if="filtered.length === 0" class="py-10 text-center text-sm text-gray-400 dark:text-gray-500">No wallets found.</div>

        <!-- Table -->
        <div v-else class="overflow-x-auto">
          <table class="min-w-full">
            <thead>
              <tr class="border-b border-gray-100 dark:border-gray-800">
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Phone Number
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Status
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Balances
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Tx Touches
                </th>
                <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                  Created
                </th>
                <th class="py-3 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Owner</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
              <tr
                v-for="w in paged"
                :key="w.phoneNumber"
                class="hover:bg-gray-50 dark:hover:bg-white/[0.02] transition-colors cursor-pointer"
                @click="$router.push({ name: 'WalletDetail', params: { phoneNumber: w.phoneNumber } })"
              >
                <!-- Phone -->
                <td class="py-3 pr-4">
                  <span class="font-mono text-sm font-medium text-gray-800 dark:text-white/90 tracking-wide">{{ w.phoneNumber }}</span>
                </td>

                <!-- Status -->
                <td class="py-3 pr-4">
                  <span
                    class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
                    :class="statusBadgeClass(w.status)"
                    >{{ w.status }}</span
                  >
                </td>

                <!-- Balances -->
                <td class="py-3 pr-4">
                  <div v-if="w.balances.length === 0" class="text-xs text-gray-400">No balances</div>
                  <div v-else class="flex flex-wrap gap-1">
                    <span
                      v-for="b in w.balances"
                      :key="b.currency"
                      class="inline-flex items-center rounded-full px-2 py-0.5 font-mono text-xs font-semibold"
                      :class="
                        b.balance >= 0
                          ? 'bg-success-50 text-success-700 dark:bg-success-500/10 dark:text-success-400'
                          : 'bg-error-50 text-error-700 dark:bg-error-500/10 dark:text-error-400'
                      "
                      >{{ b.currency }} {{ formatAmount(b.balance) }}</span
                    >
                  </div>
                </td>

                <!-- Tx touches -->
                <td class="py-3 pr-4">
                  <span class="text-sm text-gray-600 dark:text-gray-400 tabular-nums">{{ w.version ?? 0 }}</span>
                </td>

                <!-- Created -->
                <td class="py-3 pr-4">
                  <span class="text-sm text-gray-500 dark:text-gray-400 whitespace-nowrap">{{ formatDate(w.createdDate) }}</span>
                </td>

                <!-- Owner -->
                <td class="py-3">
                  <span class="text-sm text-gray-500 dark:text-gray-400">{{ w.createdBy ?? '—' }}</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div
          v-if="!loading && !error && totalPages > 1"
          class="flex items-center justify-between pt-4 mt-2 border-t border-gray-100 dark:border-gray-800"
        >
          <span class="text-xs text-gray-400 dark:text-gray-500">
            Page {{ currentPage + 1 }} of {{ totalPages }} &middot; {{ filtered.length.toLocaleString() }} wallets
          </span>
          <div class="flex gap-2">
            <button
              :disabled="currentPage === 0"
              @click="currentPage--"
              class="h-8 px-3 rounded-lg border border-gray-200 dark:border-gray-700 text-xs font-semibold text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
            >
              ← Prev
            </button>
            <button
              :disabled="currentPage >= totalPages - 1"
              @click="currentPage++"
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
import { computed, onMounted, ref, watch } from 'vue';

interface BalanceSummary {
  currency: string;
  balance: number;
}

interface WalletView {
  phoneNumber: string;
  status: string;
  version: number | null;
  createdDate: string;
  lastModifiedDate: string;
  createdBy: string;
  balances: BalanceSummary[];
}

const wallets = ref<WalletView[]>([]);
const loading = ref(true);
const error = ref(false);
const search = ref('');
const currentPage = ref(0);
const pageSize = 25;

const filtered = computed(() => {
  if (!search.value.trim()) return wallets.value;
  const q = search.value.trim().toLowerCase();
  return wallets.value.filter(w => w.phoneNumber.toLowerCase().includes(q));
});

const totalPages = computed(() => Math.max(1, Math.ceil(filtered.value.length / pageSize)));

const paged = computed(() => {
  const start = currentPage.value * pageSize;
  return filtered.value.slice(start, start + pageSize);
});

watch(search, () => {
  currentPage.value = 0;
});

const formatAmount = (val: number): string => Number(val).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

const formatDate = (iso: string): string => {
  if (!iso) return '—';
  return new Date(iso).toLocaleString('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  });
};

const statusBadgeClass = (status: string): string => {
  const map: Record<string, string> = {
    ACTIVE: 'bg-success-50 text-success-700 dark:bg-success-500/10 dark:text-success-400',
    SUSPENDED: 'bg-orange-50 text-orange-700 dark:bg-orange-500/10 dark:text-orange-400',
    CLOSED: 'bg-error-50 text-error-700 dark:bg-error-500/10 dark:text-error-400',
  };
  return map[status] ?? 'bg-gray-100 text-gray-600 dark:bg-gray-800 dark:text-gray-400';
};

onMounted(async () => {
  try {
    const { data } = await axios.get<WalletView[]>('/api/wallets');
    wallets.value = data.sort((a, b) => {
      if (a.status !== b.status) return a.status === 'ACTIVE' ? -1 : 1;
      return a.phoneNumber.localeCompare(b.phoneNumber);
    });
  } catch (e) {
    error.value = true;
    console.error('Failed to load wallets', e);
  } finally {
    loading.value = false;
  }
});
</script>

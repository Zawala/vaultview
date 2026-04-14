<template>
  <div>
    <!-- Back + title -->
    <div class="mb-6 flex items-center gap-3">
      <button
        @click="$router.back()"
        class="inline-flex items-center gap-1.5 text-sm text-gray-500 dark:text-gray-400 hover:text-gray-800 dark:hover:text-white transition-colors"
      >
        <svg class="w-4 h-4" fill="none" stroke="currentColor" stroke-width="2" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" />
        </svg>
        Wallets
      </button>
      <span class="text-gray-300 dark:text-gray-600">/</span>
      <h1 class="text-2xl font-bold text-gray-800 dark:text-white font-mono">{{ phoneNumber }}</h1>
    </div>

    <!-- Loading wallet -->
    <div v-if="walletLoading" class="py-16 flex items-center justify-center">
      <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
    </div>

    <!-- Wallet not found -->
    <div v-else-if="walletError" class="py-16 text-center text-sm text-error-500">Wallet not found or failed to load.</div>

    <template v-else-if="wallet">
      <!-- Wallet info cards -->
      <div class="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4 mb-6">
        <!-- Status -->
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4">
          <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-1">Status</p>
          <span
            class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
            :class="statusBadgeClass(wallet.status)"
            >{{ wallet.status }}</span
          >
        </div>

        <!-- Tx touches -->
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4">
          <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-1">Tx Touches</p>
          <p class="text-xl font-bold text-gray-800 dark:text-white tabular-nums">{{ wallet.version ?? 0 }}</p>
        </div>

        <!-- Owner -->
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4">
          <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-1">Owner</p>
          <p class="text-sm font-semibold text-gray-800 dark:text-white truncate">{{ wallet.createdBy ?? '—' }}</p>
        </div>

        <!-- Created -->
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4">
          <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-1">Created</p>
          <p class="text-sm text-gray-600 dark:text-gray-300 whitespace-nowrap">{{ formatDate(wallet.createdDate) }}</p>
        </div>

        <!-- Last modified -->
        <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4">
          <p class="text-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide mb-1">Last Modified</p>
          <p class="text-sm text-gray-600 dark:text-gray-300 whitespace-nowrap">{{ formatDate(wallet.lastModifiedDate) }}</p>
        </div>
      </div>

      <!-- Balances -->
      <div
        v-if="wallet.balances.length > 0"
        class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] px-5 py-4 mb-6"
      >
        <h3 class="text-sm font-semibold text-gray-700 dark:text-white/80 mb-3">Currency Balances</h3>
        <div class="flex flex-wrap gap-3">
          <div
            v-for="b in wallet.balances"
            :key="b.currency"
            class="flex flex-col items-start rounded-xl border px-4 py-3 min-w-[120px]"
            :class="
              b.balance >= 0
                ? 'border-success-200 bg-success-50 dark:border-success-500/20 dark:bg-success-500/10'
                : 'border-error-200 bg-error-50 dark:border-error-500/20 dark:bg-error-500/10'
            "
          >
            <span
              class="text-xs font-medium uppercase tracking-wide mb-1"
              :class="b.balance >= 0 ? 'text-success-600 dark:text-success-400' : 'text-error-600 dark:text-error-400'"
              >{{ b.currency }}</span
            >
            <span
              class="font-mono text-lg font-bold"
              :class="b.balance >= 0 ? 'text-success-700 dark:text-success-300' : 'text-error-700 dark:text-error-300'"
              >{{ formatAmount(b.balance) }}</span
            >
          </div>
        </div>
      </div>

      <!-- Ledger section -->
      <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
        <!-- Header -->
        <div class="flex items-center justify-between flex-wrap gap-3 px-5 py-4 sm:px-6 border-b border-gray-100 dark:border-gray-800">
          <div>
            <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Wallet Ledger</h3>
            <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
              <span v-if="!ledgerLoading">{{ totalCount.toLocaleString() }} entries</span>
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
          </div>
        </div>

        <!-- Body -->
        <div class="px-5 pb-5 sm:px-6 pt-0">
          <!-- Loading -->
          <div v-if="ledgerLoading" class="py-10 flex items-center justify-center">
            <div class="w-8 h-8 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
          </div>

          <!-- Error -->
          <div v-else-if="ledgerError" class="py-10 text-center text-sm text-error-500">Failed to load ledger. Please refresh.</div>

          <!-- Empty -->
          <div v-else-if="displayEntries.length === 0" class="py-10 text-center text-sm text-gray-400 dark:text-gray-500">
            No ledger entries found.
          </div>

          <!-- Table -->
          <div v-else class="overflow-x-auto">
            <table class="min-w-full" style="min-width: 760px">
              <thead>
                <tr class="border-b border-gray-100 dark:border-gray-800">
                  <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">#</th>
                  <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                    Type
                  </th>
                  <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                    Direction
                  </th>
                  <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                    Amount
                  </th>
                  <th class="py-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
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
                  <td class="py-3 pr-4">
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
          <div
            v-if="!ledgerLoading && !ledgerError"
            class="flex items-center justify-between pt-4 mt-2 border-t border-gray-100 dark:border-gray-800"
          >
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
    </template>
  </div>
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import axios from 'axios';
import { computed, onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';

const route = useRoute();
const phoneNumber = computed(() => decodeURIComponent(route.params.phoneNumber as string));

// ── Wallet ──────────────────────────────────────────────────────────────────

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

const wallet = ref<WalletView | null>(null);
const walletLoading = ref(true);
const walletError = ref(false);

// ── Ledger ───────────────────────────────────────────────────────────────────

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
const ledgerLoading = ref(true);
const ledgerError = ref(false);

const filterType = ref('');
const filterDirection = ref('');

const totalPages = computed(() => Math.max(1, Math.ceil(totalCount.value / PAGE_SIZE)));

const displayEntries = computed(() => {
  let list = rawEntries.value;
  if (filterType.value) list = list.filter(e => e.entryType === filterType.value);
  if (filterDirection.value) list = list.filter(e => e.direction === filterDirection.value);
  return list;
});

// ── Helpers ──────────────────────────────────────────────────────────────────

const formatAmount = (val: number): string =>
  Math.abs(Number(val)).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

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

// ── Data fetching ─────────────────────────────────────────────────────────────

const loadWallet = async () => {
  walletLoading.value = true;
  walletError.value = false;
  try {
    const { data } = await axios.get<WalletView>(`/api/wallets/${encodeURIComponent(phoneNumber.value)}`);
    wallet.value = data;
  } catch (e) {
    walletError.value = true;
    console.error('Failed to load wallet', e);
  } finally {
    walletLoading.value = false;
  }
};

const loadLedger = async (page: number) => {
  ledgerLoading.value = true;
  ledgerError.value = false;
  try {
    const [entriesRes, countRes] = await Promise.all([
      axios.get<LedgerEntryDetail[]>(`/api/ledger/entries/wallet/${encodeURIComponent(phoneNumber.value)}`, {
        params: { page, size: PAGE_SIZE },
      }),
      page === 0 ? axios.get<number>(`/api/ledger/count/wallet/${encodeURIComponent(phoneNumber.value)}`) : Promise.resolve(null),
    ]);
    rawEntries.value = entriesRes.data;
    if (countRes) totalCount.value = countRes.data;
  } catch (e) {
    ledgerError.value = true;
    console.error('Failed to load ledger entries', e);
  } finally {
    ledgerLoading.value = false;
  }
};

const prevPage = () => {
  if (currentPage.value > 0) {
    currentPage.value--;
    loadLedger(currentPage.value);
  }
};

const nextPage = () => {
  if (currentPage.value < totalPages.value - 1) {
    currentPage.value++;
    loadLedger(currentPage.value);
  }
};

watch(phoneNumber, () => {
  currentPage.value = 0;
  loadWallet();
  loadLedger(0);
});

onMounted(() => {
  loadWallet();
  loadLedger(0);
});
</script>

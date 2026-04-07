<template>
  <div class="rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03] h-full">
    <div class="flex items-center justify-between px-5 pt-5 pb-3 sm:px-6 sm:pt-6">
      <div>
        <h3 class="text-base font-semibold text-gray-800 dark:text-white/90">Recent Ledger Entries</h3>
        <p class="text-sm text-gray-500 dark:text-gray-400 mt-0.5">Last movements across all wallets</p>
      </div>
      <router-link
        to="/ledger"
        class="text-xs font-semibold text-brand-500 hover:text-brand-600 dark:hover:text-brand-400 transition-colors"
      >
        View all
      </router-link>
    </div>

    <div class="px-5 pb-5 sm:px-6">
      <!-- Loading -->
      <div v-if="loading" class="py-6 flex items-center justify-center">
        <div class="w-6 h-6 rounded-full border-2 border-brand-500 border-t-transparent animate-spin"></div>
      </div>

      <!-- Empty -->
      <div v-else-if="entries.length === 0" class="py-6 text-center text-sm text-gray-400 dark:text-gray-500">No transactions yet.</div>

      <!-- Table -->
      <div v-else class="overflow-x-auto">
        <table class="min-w-full">
          <thead>
            <tr class="border-b border-gray-100 dark:border-gray-800">
              <th class="pb-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Wallet</th>
              <th class="pb-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Type</th>
              <th class="pb-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                Direction
              </th>
              <th class="pb-3 pr-4 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">
                Reference
              </th>
              <th class="pb-3 text-left text-theme-xs font-medium text-gray-500 dark:text-gray-400 uppercase tracking-wide">Date</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
            <tr v-for="entry in entries" :key="entry.id" class="hover:bg-gray-50 dark:hover:bg-white/[0.02] transition-colors">
              <td class="py-3 pr-4">
                <p class="font-mono text-sm text-gray-800 dark:text-white/90">{{ entry.phone }}</p>
                <p class="text-xs text-gray-400 mt-0.5">{{ entry.walletStatus }}</p>
              </td>
              <td class="py-3 pr-4">
                <span
                  class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
                  :class="typeBadgeClass(entry.type)"
                  >{{ entry.type }}</span
                >
              </td>
              <td class="py-3 pr-4">
                <span
                  class="inline-flex items-center rounded-full px-2.5 py-0.5 text-theme-xs font-semibold"
                  :class="
                    entry.direction === 'CREDIT'
                      ? 'bg-success-50 text-success-700 dark:bg-success-500/10 dark:text-success-400'
                      : 'bg-error-50 text-error-700 dark:bg-error-500/10 dark:text-error-400'
                  "
                  >{{ entry.direction === 'CREDIT' ? '↑ CREDIT' : '↓ DEBIT' }}</span
                >
              </td>
              <td class="py-3 pr-4 max-w-[140px]">
                <span class="font-mono text-xs text-gray-500 dark:text-gray-400 block truncate" :title="entry.ref">{{ entry.ref }}</span>
              </td>
              <td class="py-3">
                <span class="text-sm text-gray-500 dark:text-gray-400 whitespace-nowrap">{{ entry.date }}</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import axios from 'axios';
import { onMounted, ref } from 'vue';

interface LedgerEntryView {
  id: number;
  walletPhoneNumber: string;
  walletStatus: string;
  entryType: string;
  currency: string;
  direction: string;
  referenceId: string;
  createdAt: string;
}

interface DisplayEntry {
  id: number;
  phone: string;
  walletStatus: string;
  type: string;
  currency: string;
  direction: string;
  ref: string;
  date: string;
}

const entries = ref<DisplayEntry[]>([]);
const loading = ref(true);

const formatDate = (iso: string): string => {
  const d = new Date(iso);
  return d.toLocaleString('en-GB', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit', hour12: false });
};

onMounted(async () => {
  try {
    const { data } = await axios.get<LedgerEntryView[]>('/api/ledger/recent');
    entries.value = data.map(e => ({
      id: e.id,
      phone: e.walletPhoneNumber,
      walletStatus: e.walletStatus.charAt(0) + e.walletStatus.slice(1).toLowerCase(),
      type: e.entryType,
      currency: e.currency,
      direction: e.direction,
      ref: e.referenceId,
      date: formatDate(e.createdAt),
    }));
  } catch (err) {
    console.error('Failed to load recent ledger entries', err);
  } finally {
    loading.value = false;
  }
});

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
</script>

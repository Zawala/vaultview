<template>
  <div>
    <div class="sui-card-header d-flex align-items-center justify-content-between">
      <div>
        <h6>Recent Ledger Entries</h6>
        <div class="card-description">Last 6 movements across all wallets</div>
      </div>
      <router-link to="/ledger" style="font-size: 0.75rem; font-weight: 600; color: #2dce89; text-decoration: none"> View all </router-link>
    </div>
    <div class="sui-card-body" style="padding-top: 0.5rem">
      <div v-if="loading" style="padding: 1rem; text-align: center; color: #8898aa; font-size: 0.85rem">Loading…</div>
      <div v-else-if="entries.length === 0" style="padding: 1rem; text-align: center; color: #8898aa; font-size: 0.85rem">
        No transactions yet.
      </div>
      <table v-else class="sui-table">
        <thead>
          <tr>
            <th>Wallet</th>
            <th>Type</th>
            <th>Currency</th>
            <th>Direction</th>
            <th>Reference</th>
            <th>Date</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="entry in entries" :key="entry.id">
            <td>
              <div class="cell-main">{{ entry.phone }}</div>
              <div class="cell-sub">{{ entry.walletStatus }}</div>
            </td>
            <td>
              <span class="sui-badge" :class="`badge-${entryTypeBadge(entry.type)}`">
                {{ entry.type }}
              </span>
            </td>
            <td>
              <div class="cell-main">{{ entry.currency }}</div>
            </td>
            <td>
              <span class="sui-badge" :class="entry.direction === 'CREDIT' ? 'badge-success' : 'badge-danger'">
                {{ entry.direction === 'CREDIT' ? '↑ CREDIT' : '↓ DEBIT' }}
              </span>
            </td>
            <td>
              <div class="cell-sub" style="font-family: monospace; font-size: 0.7rem">{{ entry.ref }}</div>
            </td>
            <td>
              <div class="cell-sub">{{ entry.date }}</div>
            </td>
            <td>
              <span class="sui-badge badge-info">Confirmed</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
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

const entryTypeBadge = (type: string) => {
  const map: Record<string, string> = {
    DEPOSIT: 'success',
    WITHDRAWAL: 'warning',
    PAYMENT: 'info',
    REVERSAL: 'dark',
    FEE: 'warning',
    ADJUSTMENT: 'info',
  };
  return map[type] ?? 'dark';
};
</script>

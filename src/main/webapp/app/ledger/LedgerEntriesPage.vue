<template>
  <div class="py-4 container-fluid">
    <div class="sui-page-header">
      <h4>{{ title }}</h4>
      <p>{{ subtitle }}</p>
    </div>

    <div class="sui-card">
      <!-- Header bar -->
      <div class="sui-card-header d-flex align-items-center justify-content-between flex-wrap" style="gap: 0.75rem">
        <div>
          <h6>{{ title }}</h6>
          <div class="card-description">
            <span v-if="!loading">{{ totalCount.toLocaleString() }} entries total</span>
            <span v-else>Loading…</span>
          </div>
        </div>
        <div class="d-flex align-items-center flex-wrap" style="gap: 0.5rem">
          <select v-model="filterType" class="sui-filter">
            <option value="">All types</option>
            <option v-for="t in entryTypes" :key="t" :value="t">{{ t }}</option>
          </select>
          <select v-model="filterDirection" class="sui-filter">
            <option value="">All directions</option>
            <option value="CREDIT">CREDIT</option>
            <option value="DEBIT">DEBIT</option>
          </select>
          <input v-model="filterPhone" type="text" placeholder="Filter by wallet…" class="sui-filter" style="width: 180px" />
        </div>
      </div>

      <div class="sui-card-body" style="padding-top: 0">
        <div v-if="loading" style="padding: 2rem; text-align: center; color: #8898aa; font-size: 0.875rem">
          <font-awesome-icon icon="circle-notch" spin />&nbsp; Loading entries…
        </div>
        <div v-else-if="error" style="padding: 2rem; text-align: center; color: #f5365c; font-size: 0.875rem">
          Failed to load entries. Please refresh.
        </div>
        <div v-else-if="displayEntries.length === 0" style="padding: 2rem; text-align: center; color: #8898aa; font-size: 0.875rem">
          No entries found.
        </div>
        <div v-else style="overflow-x: auto">
          <table class="sui-table" style="min-width: 820px">
            <thead>
              <tr>
                <th>#</th>
                <th>Wallet</th>
                <th>Type</th>
                <th>Direction</th>
                <th>Amount</th>
                <th v-if="showBalanceAfter">Balance After</th>
                <th>Reference</th>
                <th>Date / Time</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="e in displayEntries" :key="e.id">
                <td>
                  <div class="cell-sub" style="font-family: monospace">{{ e.id }}</div>
                </td>
                <td>
                  <div class="cell-main" style="font-family: monospace; font-size: 0.8rem">{{ e.walletPhoneNumber }}</div>
                </td>
                <td>
                  <span class="sui-badge" :class="typeBadge(e.entryType)">{{ e.entryType }}</span>
                </td>
                <td>
                  <span class="sui-badge" :class="e.direction === 'CREDIT' ? 'badge-success' : 'badge-danger'">
                    {{ e.direction === 'CREDIT' ? '↑ CREDIT' : '↓ DEBIT' }}
                  </span>
                </td>
                <td>
                  <div
                    class="cell-main"
                    style="font-family: monospace; font-weight: 700; font-size: 0.85rem"
                    :style="{ color: e.direction === 'CREDIT' ? '#2dce89' : '#f5365c' }"
                  >
                    {{ e.direction === 'CREDIT' ? '+' : '-' }}{{ e.currency }}&nbsp;{{ formatAmount(e.amount) }}
                  </div>
                </td>
                <td v-if="showBalanceAfter">
                  <div class="cell-sub" style="font-family: monospace" :style="{ color: e.balanceAfter >= 0 ? '#2dce89' : '#f5365c' }">
                    {{ e.currency }} {{ formatAmount(e.balanceAfter) }}
                  </div>
                </td>
                <td>
                  <div
                    class="cell-sub"
                    style="
                      font-family: monospace;
                      font-size: 0.7rem;
                      max-width: 140px;
                      overflow: hidden;
                      text-overflow: ellipsis;
                      white-space: nowrap;
                    "
                  >
                    {{ e.referenceId }}
                  </div>
                </td>
                <td>
                  <div class="cell-sub" style="white-space: nowrap">{{ formatDate(e.createdAt) }}</div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div
          v-if="!loading && !error"
          class="d-flex align-items-center justify-content-between"
          style="padding: 0.75rem 1rem; border-top: 1px solid #f0f2f5"
        >
          <div style="font-size: 0.75rem; color: #8898aa">
            Page {{ currentPage + 1 }} of {{ totalPages }} · {{ totalCount.toLocaleString() }} entries
          </div>
          <div class="d-flex" style="gap: 0.5rem">
            <button class="sui-page-btn" :disabled="currentPage === 0" @click="prevPage">← Prev</button>
            <button class="sui-page-btn" :disabled="currentPage >= totalPages - 1" @click="nextPage">Next →</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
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

const typeBadge = (type: string): string => {
  const map: Record<string, string> = {
    DEPOSIT: 'badge-success',
    PAYMENT: 'badge-info',
    WITHDRAWAL: 'badge-warning',
    REVERSAL: 'badge-dark',
    FEE: 'badge-warning',
    ADJUSTMENT: 'badge-info',
  };
  return map[type] ?? 'badge-dark';
};

onMounted(() => load(0));
</script>

<style scoped>
.sui-filter {
  padding: 0.3rem 0.6rem;
  border: 1px solid #e9ecef;
  border-radius: 0.4rem;
  font-size: 0.78rem;
  color: #344767;
  outline: none;
  background: #fff;
}
.sui-page-btn {
  padding: 0.25rem 0.75rem;
  border: 1px solid #e9ecef;
  border-radius: 0.4rem;
  background: #fff;
  font-size: 0.75rem;
  color: #344767;
  cursor: pointer;
  font-weight: 600;
}
.sui-page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
.sui-page-btn:not(:disabled):hover {
  background: #f8f9fa;
}
</style>

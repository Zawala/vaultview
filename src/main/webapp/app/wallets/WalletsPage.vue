<template>
  <div class="py-4 container-fluid">
    <div class="sui-page-header">
      <h4>Wallets</h4>
      <p>All registered wallets and their per-currency cached balances</p>
    </div>

    <div class="sui-card">
      <!-- Header bar -->
      <div class="sui-card-header d-flex align-items-center justify-content-between">
        <div>
          <h6>Wallet Registry</h6>
          <div class="card-description">
            <span v-if="!loading">{{ wallets.length.toLocaleString() }} wallets total</span>
            <span v-else>Loading…</span>
          </div>
        </div>
        <div class="d-flex align-items-center gap-2">
          <input
            v-model="search"
            type="text"
            placeholder="Filter by phone…"
            style="
              padding: 0.3rem 0.75rem;
              border: 1px solid #e9ecef;
              border-radius: 0.5rem;
              font-size: 0.8rem;
              outline: none;
              width: 200px;
              color: #344767;
            "
          />
        </div>
      </div>

      <div class="sui-card-body" style="padding-top: 0">
        <!-- Loading -->
        <div v-if="loading" style="padding: 2rem; text-align: center; color: #8898aa; font-size: 0.875rem">
          <font-awesome-icon icon="circle-notch" spin /> &nbsp;Loading wallets…
        </div>

        <!-- Error -->
        <div v-else-if="error" style="padding: 2rem; text-align: center; color: #f5365c; font-size: 0.875rem">
          Failed to load wallets. Please refresh.
        </div>

        <!-- Empty -->
        <div v-else-if="filtered.length === 0" style="padding: 2rem; text-align: center; color: #8898aa; font-size: 0.875rem">
          No wallets found.
        </div>

        <!-- Table -->
        <div v-else style="overflow-x: auto">
          <table class="sui-table" style="min-width: 700px">
            <thead>
              <tr>
                <th>Phone Number</th>
                <th>Status</th>
                <th>Balances</th>
                <th>Tx Touches</th>
                <th>Created</th>
                <th>Owner</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="w in paged" :key="w.phoneNumber">
                <!-- Phone -->
                <td>
                  <div class="cell-main" style="font-family: monospace; font-size: 0.85rem; letter-spacing: 0.02em">
                    {{ w.phoneNumber }}
                  </div>
                </td>

                <!-- Status -->
                <td>
                  <span class="sui-badge" :class="statusBadge(w.status)">{{ w.status }}</span>
                </td>

                <!-- Balances -->
                <td>
                  <div v-if="w.balances.length === 0" class="cell-sub">No balances</div>
                  <div v-else class="d-flex flex-wrap gap-1" style="gap: 0.25rem">
                    <span
                      v-for="b in w.balances"
                      :key="b.currency"
                      class="sui-badge"
                      :class="b.balance >= 0 ? 'badge-success' : 'badge-danger'"
                      style="font-family: monospace; font-size: 0.7rem"
                    >
                      {{ b.currency }} {{ formatAmount(b.balance) }}
                    </span>
                  </div>
                </td>

                <!-- Version / tx touches -->
                <td>
                  <div class="cell-main" style="text-align: center">{{ w.version ?? 0 }}</div>
                </td>

                <!-- Created -->
                <td>
                  <div class="cell-sub">{{ formatDate(w.createdDate) }}</div>
                </td>

                <!-- Created by -->
                <td>
                  <div class="cell-sub">{{ w.createdBy ?? '—' }}</div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- Pagination -->
        <div
          v-if="totalPages > 1"
          class="d-flex align-items-center justify-content-between"
          style="padding: 0.75rem 1rem; border-top: 1px solid #f0f2f5"
        >
          <div style="font-size: 0.75rem; color: #8898aa">
            Page {{ currentPage + 1 }} of {{ totalPages }} ({{ filtered.length }} wallets)
          </div>
          <div class="d-flex gap-2">
            <button class="sui-page-btn" :disabled="currentPage === 0" @click="currentPage--">← Prev</button>
            <button class="sui-page-btn" :disabled="currentPage >= totalPages - 1" @click="currentPage++">Next →</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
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

const statusBadge = (status: string): string => {
  const map: Record<string, string> = { ACTIVE: 'badge-success', SUSPENDED: 'badge-warning', CLOSED: 'badge-danger' };
  return map[status] ?? 'badge-dark';
};

onMounted(async () => {
  try {
    const { data } = await axios.get<WalletView[]>('/api/wallets');
    // Sort: ACTIVE first, then by phone number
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

<style scoped>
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

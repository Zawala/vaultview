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
      <table class="sui-table">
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
const entries = [
  {
    id: 1,
    phone: '+263771234567',
    walletStatus: 'Active',
    type: 'DEPOSIT',
    currency: 'USD',
    direction: 'CREDIT',
    ref: 'TXN-001',
    date: '04 Apr, 09:14',
  },
  {
    id: 2,
    phone: '+263772345678',
    walletStatus: 'Active',
    type: 'PAYMENT',
    currency: 'ZWL',
    direction: 'DEBIT',
    ref: 'TXN-002',
    date: '04 Apr, 08:52',
  },
  {
    id: 3,
    phone: '+263773456789',
    walletStatus: 'Active',
    type: 'WITHDRAWAL',
    currency: 'USD',
    direction: 'DEBIT',
    ref: 'TXN-003',
    date: '04 Apr, 07:30',
  },
  {
    id: 4,
    phone: '+263774567890',
    walletStatus: 'Active',
    type: 'DEPOSIT',
    currency: 'ZAR',
    direction: 'CREDIT',
    ref: 'TXN-004',
    date: '03 Apr, 22:11',
  },
  {
    id: 5,
    phone: '+263775678901',
    walletStatus: 'Active',
    type: 'FEE',
    currency: 'USD',
    direction: 'DEBIT',
    ref: 'TXN-005',
    date: '03 Apr, 18:45',
  },
  {
    id: 6,
    phone: '+263776789012',
    walletStatus: 'Suspended',
    type: 'REVERSAL',
    currency: 'ZWL',
    direction: 'CREDIT',
    ref: 'TXN-006',
    date: '03 Apr, 14:20',
  },
];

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

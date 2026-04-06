import axios from 'axios';
import { defineComponent, onMounted, ref } from 'vue';

import BarChart from './components/BarChart.vue';
import LedgerTimeline from './components/LedgerTimeline.vue';
import LineChart from './components/LineChart.vue';
import RecentTransactions from './components/RecentTransactions.vue';
import StatCard from './components/StatCard.vue';

// ---------------------------------------------------------------------------
// API types
// ---------------------------------------------------------------------------

interface TimelineEntry {
  id: number;
  walletPhoneNumber: string;
  entryType: string;
  currency: string;
  direction: string;
  amount: number;
  referenceId: string;
  createdAt: string;
}

interface DashboardStats {
  totalWallets: number;
  activeWallets: number;
  todayTxCount: number;
  todayVolume: Record<string, number>;
  txByType: Record<string, number>;
  balanceByCurrency: Record<string, number>;
  chartLabels: string[];
  chartData: Record<string, number[]>;
  recentEntries: TimelineEntry[];
}

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

const formatVolume = (vol: Record<string, number>): string => {
  const entries = Object.entries(vol);
  if (entries.length === 0) return '0.00';
  return entries
    .map(([ccy, amt]) => `${ccy} ${Number(amt).toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`)
    .join(' / ');
};

const timelineColor = (direction: string, entryType: string): string => {
  if (entryType === 'DEPOSIT') return 'success';
  if (entryType === 'REVERSAL') return 'warning';
  if (entryType === 'FEE') return 'primary';
  return direction === 'DEBIT' ? 'danger' : 'info';
};

const timelineIcon = (entryType: string): string => {
  const map: Record<string, string> = {
    DEPOSIT: 'arrow-down',
    WITHDRAWAL: 'arrow-up',
    REVERSAL: 'undo',
    FEE: 'dollar-sign',
    PAYMENT: 'exchange-alt',
    ADJUSTMENT: 'sliders-h',
  };
  return map[entryType] ?? 'circle';
};

const formatDate = (iso: string): string => {
  const d = new Date(iso);
  return d.toLocaleString('en-GB', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit', hour12: false });
};

// ---------------------------------------------------------------------------
// Component
// ---------------------------------------------------------------------------

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'Dashboard',
  components: { StatCard, BarChart, LineChart, RecentTransactions, LedgerTimeline },

  setup() {
    const loading = ref(true);

    // StatCard values
    const totalWallets = ref('—');
    const activeWallets = ref('—');
    const todayTxCount = ref('—');
    const todayVolume = ref('—');

    // Chart data
    const barChartData = ref<{ labels: string[]; datasets: { label: string; data: number[] } }>({
      labels: ['DEPOSIT', 'PAYMENT', 'WITHDRAWAL', 'REVERSAL'],
      datasets: { label: 'Transactions', data: [0, 0, 0, 0] },
    });

    const barChartItems = ref([
      { icon: { color: 'success', component: 'arrow-down' }, label: 'Deposits', progress: { content: '0', percentage: 0 } },
      { icon: { color: 'info', component: 'exchange-alt' }, label: 'Payments', progress: { content: '0', percentage: 0 } },
      { icon: { color: 'warning', component: 'arrow-up' }, label: 'Withdrawals', progress: { content: '0', percentage: 0 } },
      { icon: { color: 'dark', component: 'undo' }, label: 'Reversals', progress: { content: '0', percentage: 0 } },
    ]);

    const lineChartData = ref<{ labels: string[]; datasets: Array<{ label: string; data: number[] }> }>({
      labels: [],
      datasets: [],
    });

    const lineChartDescription = ref('Transaction volume last 7 days');

    // Timeline
    const timelineItems = ref<Array<{ id: number; color: string; icon: string; title: string; time: string }>>([]);
    const timelineDescription = ref('Loading…');

    // BarChart description
    const barChartDescription = ref('All-time transaction counts');

    onMounted(async () => {
      try {
        const { data } = await axios.get<DashboardStats>('/api/dashboard/stats');

        // --- StatCards ---
        totalWallets.value = data.totalWallets.toLocaleString();
        activeWallets.value = data.activeWallets.toLocaleString();
        todayTxCount.value = data.todayTxCount.toLocaleString();
        todayVolume.value = formatVolume(data.todayVolume);

        // --- Bar chart ---
        const typeOrder = ['DEPOSIT', 'PAYMENT', 'WITHDRAWAL', 'REVERSAL'];
        const barCounts = typeOrder.map(t => data.txByType[t] ?? 0);
        const totalTx = barCounts.reduce((s, v) => s + v, 0) || 1;

        barChartData.value = {
          labels: typeOrder,
          datasets: { label: 'Transactions', data: barCounts },
        };
        barChartItems.value = [
          {
            icon: { color: 'success', component: 'arrow-down' },
            label: 'Deposits',
            progress: {
              content: String(data.txByType['DEPOSIT'] ?? 0),
              percentage: Math.round(((data.txByType['DEPOSIT'] ?? 0) / totalTx) * 100),
            },
          },
          {
            icon: { color: 'info', component: 'exchange-alt' },
            label: 'Payments',
            progress: {
              content: String(data.txByType['PAYMENT'] ?? 0),
              percentage: Math.round(((data.txByType['PAYMENT'] ?? 0) / totalTx) * 100),
            },
          },
          {
            icon: { color: 'warning', component: 'arrow-up' },
            label: 'Withdrawals',
            progress: {
              content: String(data.txByType['WITHDRAWAL'] ?? 0),
              percentage: Math.round(((data.txByType['WITHDRAWAL'] ?? 0) / totalTx) * 100),
            },
          },
          {
            icon: { color: 'dark', component: 'undo' },
            label: 'Reversals',
            progress: {
              content: String(data.txByType['REVERSAL'] ?? 0),
              percentage: Math.round(((data.txByType['REVERSAL'] ?? 0) / totalTx) * 100),
            },
          },
        ];
        barChartDescription.value = `<strong>${totalTx.toLocaleString()}</strong> total transactions processed`;

        // --- Line chart (7-day credit volume per currency) ---
        const chartDatasets = Object.entries(data.chartData).map(([ccy, values]) => ({ label: ccy, data: values as number[] }));
        if (chartDatasets.length > 0 && data.chartLabels.length >= 2) {
          lineChartData.value = { labels: data.chartLabels, datasets: chartDatasets };
          lineChartDescription.value = `Daily transaction volume — last 7 days`;
        } else if (Object.keys(data.balanceByCurrency).length > 0) {
          // Fall back to current balance snapshot per currency
          lineChartData.value = {
            labels: ['Previous', 'Current'],
            datasets: Object.entries(data.balanceByCurrency).map(([ccy, val]) => ({ label: ccy, data: [0, Number(val)] })),
          };
          lineChartDescription.value = 'Current balance by currency';
        }

        // --- Timeline ---
        timelineItems.value = data.recentEntries.map((e, idx) => ({
          id: e.id ?? idx,
          color: timelineColor(e.direction, e.entryType),
          icon: timelineIcon(e.entryType),
          title: `${e.direction === 'CREDIT' ? '+' : '-'}${e.currency} ${Number(e.amount).toLocaleString('en-US', { minimumFractionDigits: 2 })} — ${e.walletPhoneNumber}`,
          time: formatDate(e.createdAt),
        }));
        timelineDescription.value = `<strong>${data.todayTxCount}</strong> entries today`;
      } catch (err) {
        console.error('Failed to load dashboard stats', err);
        timelineDescription.value = 'Could not load data';
      } finally {
        loading.value = false;
      }
    });

    return {
      loading,
      totalWallets,
      activeWallets,
      todayTxCount,
      todayVolume,
      barChartData,
      barChartItems,
      barChartDescription,
      lineChartData,
      lineChartDescription,
      timelineItems,
      timelineDescription,
    };
  },
});

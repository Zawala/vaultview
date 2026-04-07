import axios from 'axios';
import { defineComponent, onMounted, ref } from 'vue';
import VueApexCharts from 'vue3-apexcharts';
import { Wallet, CheckCircle, ArrowLeftRight, TrendingUp, ArrowDownCircle, ArrowUpCircle, RotateCcw, DollarSign } from 'lucide-vue-next';
import RecentTransactions from './components/RecentTransactions.vue';

// ─── Types ────────────────────────────────────────────────────────────────────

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

// ─── Helpers ──────────────────────────────────────────────────────────────────

const fmtVol = (vol: Record<string, number>): string => {
  const entries = Object.entries(vol);
  if (!entries.length) return '0.00';
  return entries.map(([ccy, v]) => `${ccy} ${Number(v).toLocaleString('en-US', { minimumFractionDigits: 2 })}`).join(' / ');
};

const fmtDate = (iso: string) =>
  new Date(iso).toLocaleString('en-GB', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit', hour12: false });

const timelineDotColors: Record<string, string> = {
  success: 'bg-success-500',
  danger: 'bg-error-500',
  warning: 'bg-orange-400',
  info: 'bg-brand-500',
  dark: 'bg-gray-600',
};

const timelineIcons: Record<string, any> = {
  DEPOSIT: ArrowDownCircle,
  WITHDRAWAL: ArrowUpCircle,
  REVERSAL: RotateCcw,
  FEE: DollarSign,
  PAYMENT: ArrowLeftRight,
  ADJUSTMENT: ArrowLeftRight,
};

// ─── Component ────────────────────────────────────────────────────────────────

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'Dashboard',
  components: { VueApexCharts, RecentTransactions },

  setup() {
    const loading = ref(true);

    // Stat cards
    const statCards = ref([
      {
        label: 'Total Wallets',
        value: '—',
        change: 'all wallets',
        icon: Wallet,
        iconBg: 'bg-brand-50 dark:bg-brand-500/10',
        iconColor: 'text-brand-500',
      },
      {
        label: 'Active Wallets',
        value: '—',
        change: 'currently active',
        icon: CheckCircle,
        iconBg: 'bg-success-50 dark:bg-success-500/10',
        iconColor: 'text-success-500',
      },
      {
        label: "Today's Transactions",
        value: '—',
        change: 'since midnight UTC',
        icon: ArrowLeftRight,
        iconBg: 'bg-orange-50 dark:bg-orange-500/10',
        iconColor: 'text-orange-400',
      },
      {
        label: "Today's Credit Volume",
        value: '—',
        change: 'credits today',
        icon: TrendingUp,
        iconBg: 'bg-error-50 dark:bg-error-500/10',
        iconColor: 'text-error-500',
      },
    ]);

    // Bar chart
    const barChartReady = ref(false);
    const barChartDescription = ref('All-time by entry type');
    const barChartSeries = ref([{ name: 'Transactions', data: [0, 0, 0, 0] }]);
    const barChartOptions = ref({
      colors: ['#465fff'],
      chart: { fontFamily: 'Outfit, sans-serif', type: 'bar', toolbar: { show: false } },
      plotOptions: { bar: { borderRadius: 4, columnWidth: '60%' } },
      dataLabels: { enabled: false },
      xaxis: {
        categories: ['DEPOSIT', 'PAYMENT', 'WITHDRAWAL', 'REVERSAL'],
        axisBorder: { show: false },
        axisTicks: { show: false },
        labels: { style: { fontSize: '11px', colors: '#8392ab' } },
      },
      yaxis: { labels: { style: { fontSize: '11px', colors: '#8392ab' } } },
      grid: { borderColor: '#f0f2f5', strokeDashArray: 4 },
      tooltip: { theme: 'light' },
    });
    const barLegend = ref([
      { label: 'Deposits', value: '0', icon: ArrowDownCircle, bg: 'bg-success-50 dark:bg-success-500/10', color: 'text-success-500' },
      { label: 'Payments', value: '0', icon: ArrowLeftRight, bg: 'bg-brand-50 dark:bg-brand-500/10', color: 'text-brand-500' },
      { label: 'Withdrawals', value: '0', icon: ArrowUpCircle, bg: 'bg-orange-50 dark:bg-orange-500/10', color: 'text-orange-400' },
      { label: 'Reversals', value: '0', icon: RotateCcw, bg: 'bg-error-50 dark:bg-error-500/10', color: 'text-error-500' },
    ]);

    // Line chart
    const lineChartReady = ref(false);
    const lineChartDescription = ref('Daily transaction volume — last 7 days');
    const lineChartSeries = ref<Array<{ name: string; data: number[] }>>([]);
    const lineChartOptions = ref({
      colors: ['#465fff', '#12b76a', '#fb6514', '#0ba5ec'],
      chart: { fontFamily: 'Outfit, sans-serif', type: 'area', toolbar: { show: false } },
      stroke: { width: 2.5, curve: 'smooth' },
      fill: { type: 'gradient', gradient: { opacityFrom: 0.15, opacityTo: 0.02 } },
      dataLabels: { enabled: false },
      markers: { size: 3, strokeWidth: 2, strokeColors: '#fff' },
      xaxis: {
        categories: [] as string[],
        axisBorder: { show: false },
        axisTicks: { show: false },
        labels: { style: { fontSize: '11px', colors: '#8392ab' } },
      },
      yaxis: {
        labels: {
          style: { fontSize: '11px', colors: '#8392ab' },
          formatter: (v: number) => (v >= 1000 ? `${(v / 1000).toFixed(1)}k` : String(Math.round(v))),
        },
      },
      grid: { borderColor: '#f0f2f5', strokeDashArray: 4 },
      legend: { show: true, position: 'top', horizontalAlign: 'right', fontSize: '12px' },
      tooltip: { theme: 'light', y: { formatter: (v: number) => v.toLocaleString('en-US', { minimumFractionDigits: 2 }) } },
    });

    // Timeline
    const timelineItems = ref<Array<{ id: number; title: string; time: string; color: string; iconComp: any }>>([]);
    const timelineDescription = ref('Loading…');
    const timelineDotClass = (color: string) => timelineDotColors[color] ?? 'bg-gray-400';

    onMounted(async () => {
      try {
        const { data } = await axios.get<DashboardStats>('/api/dashboard/stats');

        // Stat cards
        statCards.value[0].value = data.totalWallets.toLocaleString();
        statCards.value[1].value = data.activeWallets.toLocaleString();
        statCards.value[2].value = data.todayTxCount.toLocaleString();
        statCards.value[3].value = fmtVol(data.todayVolume);

        // Bar chart
        const types = ['DEPOSIT', 'PAYMENT', 'WITHDRAWAL', 'REVERSAL'];
        const counts = types.map(t => data.txByType[t] ?? 0);
        barChartSeries.value = [{ name: 'Transactions', data: counts }];
        const total = counts.reduce((s, v) => s + v, 0);
        barChartDescription.value = `<strong>${total.toLocaleString()}</strong> total transactions processed`;
        barLegend.value[0].value = String(data.txByType['DEPOSIT'] ?? 0);
        barLegend.value[1].value = String(data.txByType['PAYMENT'] ?? 0);
        barLegend.value[2].value = String(data.txByType['WITHDRAWAL'] ?? 0);
        barLegend.value[3].value = String(data.txByType['REVERSAL'] ?? 0);
        barChartReady.value = true;

        // Line chart
        const chartDatasets = Object.entries(data.chartData).map(([ccy, vals]) => ({ name: ccy, data: vals as number[] }));
        if (chartDatasets.length && data.chartLabels.length >= 2) {
          lineChartSeries.value = chartDatasets;
          (lineChartOptions.value.xaxis as any).categories = data.chartLabels;
          lineChartDescription.value = 'Daily transaction volume — last 7 days';
        } else if (Object.keys(data.balanceByCurrency).length) {
          lineChartSeries.value = Object.entries(data.balanceByCurrency).map(([ccy, v]) => ({ name: ccy, data: [0, Number(v)] }));
          (lineChartOptions.value.xaxis as any).categories = ['Previous', 'Current'];
          lineChartDescription.value = 'Current balance by currency';
        }
        lineChartReady.value = true;

        // Timeline
        timelineItems.value = data.recentEntries.map((e, idx) => {
          const direction = e.direction;
          const color =
            e.entryType === 'DEPOSIT' ? 'success' : e.entryType === 'REVERSAL' ? 'warning' : direction === 'DEBIT' ? 'danger' : 'info';
          return {
            id: e.id ?? idx,
            color,
            iconComp: timelineIcons[e.entryType] ?? ArrowLeftRight,
            title: `${direction === 'CREDIT' ? '+' : '-'}${e.currency} ${Number(e.amount).toLocaleString('en-US', { minimumFractionDigits: 2 })} — ${e.walletPhoneNumber}`,
            time: fmtDate(e.createdAt),
          };
        });
        timelineDescription.value = `<strong>${data.todayTxCount}</strong> entries today`;
      } catch (err) {
        console.error('Dashboard stats failed', err);
        timelineDescription.value = 'Could not load data';
      } finally {
        loading.value = false;
      }
    });

    return {
      loading,
      statCards,
      barChartReady,
      barChartDescription,
      barChartSeries,
      barChartOptions,
      barLegend,
      lineChartReady,
      lineChartDescription,
      lineChartSeries,
      lineChartOptions,
      timelineItems,
      timelineDescription,
      timelineDotClass,
    };
  },
});

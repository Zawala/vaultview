import { defineComponent } from 'vue';

import StatCard from './components/StatCard.vue';
import BarChart from './components/BarChart.vue';
import LineChart from './components/LineChart.vue';
import RecentTransactions from './components/RecentTransactions.vue';
import LedgerTimeline from './components/LedgerTimeline.vue';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'Dashboard',
  components: {
    StatCard,
    BarChart,
    LineChart,
    RecentTransactions,
    LedgerTimeline,
  },
  data() {
    return {
      timelineItems: [
        { id: 1, color: 'success', icon: 'arrow-down', title: '+$1,200 Deposit — +263771234567', time: '04 Apr, 09:14 AM' },
        { id: 2, color: 'danger', icon: 'exchange-alt', title: 'Payment — ZWL 45,000 sent', time: '04 Apr, 08:52 AM' },
        { id: 3, color: 'warning', icon: 'arrow-up', title: 'Withdrawal — +263773456789', time: '04 Apr, 07:30 AM' },
        { id: 4, color: 'info', icon: 'dollar-sign', title: 'Fee deducted — TXN-005', time: '03 Apr, 06:45 PM' },
        { id: 5, color: 'primary', icon: 'undo', title: 'Reversal posted — TXN-006', time: '03 Apr, 02:20 PM' },
        { id: 6, color: 'success', icon: 'check-circle', title: 'Reconciliation passed — all clear', time: '03 Apr, 12:00 AM' },
      ],
    };
  },
});

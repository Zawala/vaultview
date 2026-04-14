import { createRouter as createVueRouter, createWebHistory } from 'vue-router';

const Home = () => import('@/dashboard/Dashboard.vue');
const Error = () => import('@/core/error/error.vue');
const WalletsPage = () => import('@/wallets/WalletsPage.vue');
const WalletDetailPage = () => import('@/wallets/WalletDetailPage.vue');
const LedgerEntriesPage = () => import('@/ledger/LedgerEntriesPage.vue');
import account from '@/router/account';
import admin from '@/router/admin';
import entities from '@/router/entities';
import pages from '@/router/pages';

export const createRouter = () =>
  createVueRouter({
    history: createWebHistory(),
    routes: [
      {
        path: '/',
        name: 'Home',
        component: Home,
      },
      {
        path: '/forbidden',
        name: 'Forbidden',
        component: Error,
        meta: { error403: true },
      },
      {
        path: '/not-found',
        name: 'NotFound',
        component: Error,
        meta: { error404: true },
      },
      { path: '/wallets', name: 'Wallets', component: WalletsPage },
      { path: '/wallets/:phoneNumber', name: 'WalletDetail', component: WalletDetailPage },
      {
        path: '/transactions',
        name: 'Transactions',
        component: LedgerEntriesPage,
        props: { title: 'Transactions', subtitle: 'All payment and transfer movements', showBalanceAfter: false },
      },
      {
        path: '/ledger',
        name: 'Ledger',
        component: LedgerEntriesPage,
        props: { title: 'Ledger', subtitle: 'Append-only audit trail with running balance snapshots', showBalanceAfter: true },
      },
      ...account,
      ...admin,
      entities,
      ...pages,
    ],
  });

const router = createRouter();

router.beforeResolve(async (to, from, next) => {
  if (!to.matched.length) {
    next({ path: '/not-found' });
    return;
  }
  next();
});

export default router;

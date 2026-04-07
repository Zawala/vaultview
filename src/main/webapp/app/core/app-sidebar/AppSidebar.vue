<template>
  <aside
    :class="[
      'fixed top-0 left-0 flex flex-col h-screen bg-white dark:bg-gray-900 border-r border-gray-200 dark:border-gray-800 transition-all duration-300 ease-in-out z-[99999] px-4',
      isExpanded || isHovered || isMobileOpen ? 'w-[270px]' : 'lg:w-[90px] w-[270px]',
      isMobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0',
    ]"
    @mouseenter="!isExpanded && setIsHovered(true)"
    @mouseleave="setIsHovered(false)"
  >
    <!-- Brand -->
    <div class="flex items-center gap-3 py-7 pl-2">
      <div class="flex items-center justify-center w-9 h-9 rounded-xl bg-brand-500 flex-shrink-0">
        <svg class="fill-white" width="18" height="18" viewBox="0 0 24 24">
          <path
            d="M21 18v1c0 1.1-.9 2-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h14a2 2 0 012 2v1h-9a2 2 0 00-2 2v8a2 2 0 002 2h9zm-9-2h10V8H12v8zm4-2.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"
          />
        </svg>
      </div>
      <div v-show="isExpanded || isHovered || isMobileOpen" class="overflow-hidden">
        <p class="text-sm font-bold text-gray-800 dark:text-white whitespace-nowrap">Client Portal</p>
        <p class="text-xs text-gray-400 whitespace-nowrap">Wallet Management</p>
      </div>
    </div>

    <!-- Nav -->
    <nav class="flex flex-col gap-1 flex-1 overflow-y-auto no-scrollbar pb-4">
      <!-- Main section -->
      <p
        v-show="isExpanded || isHovered || isMobileOpen"
        class="px-2 mb-2 text-xs font-semibold uppercase tracking-widest text-gray-400 dark:text-gray-500"
      >
        Main
      </p>

      <router-link
        v-for="item in mainItems"
        :key="item.path"
        :to="item.path"
        @click="isMobileOpen && toggleMobileSidebar()"
        :class="navLinkClass(item.path)"
      >
        <span :class="iconClass(item.path)" class="flex-shrink-0">
          <component :is="item.icon" :size="20" />
        </span>
        <span v-show="isExpanded || isHovered || isMobileOpen" class="text-sm font-medium whitespace-nowrap">{{ item.label }}</span>
      </router-link>

      <!-- Admin section -->
      <template v-if="hasAnyAuthority('ROLE_ADMIN') && authenticated">
        <p
          v-show="isExpanded || isHovered || isMobileOpen"
          class="px-2 mt-5 mb-2 text-xs font-semibold uppercase tracking-widest text-gray-400 dark:text-gray-500"
        >
          Administration
        </p>
        <router-link
          v-for="item in adminItems"
          :key="item.path"
          :to="item.path"
          @click="isMobileOpen && toggleMobileSidebar()"
          :class="navLinkClass(item.path)"
        >
          <span :class="iconClass(item.path)" class="flex-shrink-0">
            <component :is="item.icon" :size="20" />
          </span>
          <span v-show="isExpanded || isHovered || isMobileOpen" class="text-sm font-medium whitespace-nowrap">{{ item.label }}</span>
        </router-link>
      </template>

      <!-- Account section -->
      <template v-if="authenticated">
        <p
          v-show="isExpanded || isHovered || isMobileOpen"
          class="px-2 mt-5 mb-2 text-xs font-semibold uppercase tracking-widest text-gray-400 dark:text-gray-500"
        >
          Account
        </p>
        <router-link to="/account/settings" @click="isMobileOpen && toggleMobileSidebar()" :class="navLinkClass('/account/settings')">
          <span :class="iconClass('/account/settings')" class="flex-shrink-0"><Settings :size="20" /></span>
          <span v-show="isExpanded || isHovered || isMobileOpen" class="text-sm font-medium">Settings</span>
        </router-link>
        <button
          @click="logout"
          :class="[
            'flex items-center gap-3 rounded-xl px-3 py-2.5 w-full text-left text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 transition-colors',
            !isExpanded && !isHovered && !isMobileOpen ? 'lg:justify-center' : '',
          ]"
        >
          <span class="flex-shrink-0 text-gray-400"><LogOut :size="20" /></span>
          <span v-show="isExpanded || isHovered || isMobileOpen" class="text-sm font-medium">Sign Out</span>
        </button>
      </template>
    </nav>

    <!-- User footer -->
    <div v-if="authenticated" class="border-t border-gray-200 dark:border-gray-800 py-4">
      <div :class="['flex items-center gap-3', !isExpanded && !isHovered && !isMobileOpen ? 'lg:justify-center' : '']">
        <div class="flex items-center justify-center w-9 h-9 rounded-full bg-brand-500 text-white text-sm font-bold flex-shrink-0">
          {{ userInitial }}
        </div>
        <div v-show="isExpanded || isHovered || isMobileOpen" class="overflow-hidden">
          <p class="text-sm font-medium text-gray-800 dark:text-white truncate">{{ username }}</p>
          <p class="text-xs text-gray-400 truncate">{{ inProduction ? 'Production' : 'Development' }}</p>
        </div>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import { computed, inject, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import {
  LayoutDashboard,
  Wallet,
  ArrowLeftRight,
  BookOpen,
  Users,
  Activity,
  Heart,
  FileText,
  Settings,
  LogOut,
  BookText,
} from 'lucide-vue-next';
import { useSidebar } from '@/composables/useSidebar';
import { useStore } from '@/store';
import type AccountService from '@/account/account.service';

const { isExpanded, isHovered, isMobileOpen, toggleMobileSidebar, setIsHovered } = useSidebar();
const route = useRoute();
const router = useRouter();
const store = useStore();
const { authenticated, userIdentity } = storeToRefs(store);
const accountService = inject<AccountService>('accountService');

const username = computed(() => userIdentity.value?.login ?? '');
const userInitial = computed(() => username.value.charAt(0).toUpperCase() || '?');
const inProduction = computed(() => store.activeProfiles.indexOf('prod') > -1);

const hasAnyAuthorityValues = ref<Record<string, boolean>>({});
const hasAnyAuthority = (authority: string): boolean => {
  accountService?.hasAnyAuthorityAndCheckAuth(authority).then((val: boolean) => {
    if (hasAnyAuthorityValues.value[authority] !== val) {
      hasAnyAuthorityValues.value = { ...hasAnyAuthorityValues.value, [authority]: val };
    }
  });
  return hasAnyAuthorityValues.value[authority] ?? false;
};

const logout = async () => {
  localStorage.removeItem('jhi-authenticationToken');
  sessionStorage.removeItem('jhi-authenticationToken');
  store.logout();
  if (router.currentRoute.value.path !== '/') await router.push('/');
};

const mainItems = [
  { path: '/', label: 'Dashboard', icon: LayoutDashboard, exact: true },
  { path: '/wallets', label: 'Wallets', icon: Wallet },
  { path: '/transactions', label: 'Transactions', icon: ArrowLeftRight },
  { path: '/ledger', label: 'Ledger', icon: BookOpen },
];

const adminItems = [
  { path: '/admin/user-management', label: 'Users', icon: Users },
  { path: '/admin/metrics', label: 'Metrics', icon: Activity },
  { path: '/admin/health', label: 'Health', icon: Heart },
  { path: '/admin/logs', label: 'Logs', icon: FileText },
];

const isActive = (path: string, exact = false) => (exact ? route.path === path : route.path === path || route.path.startsWith(path + '/'));

const navLinkClass = (path: string, exact = false) => [
  'flex items-center gap-3 rounded-xl px-3 py-2.5 transition-colors',
  isActive(path, exact)
    ? 'bg-brand-50 text-brand-600 dark:bg-brand-500/10 dark:text-brand-400'
    : 'text-gray-600 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800',
  !isExpanded.value && !isHovered.value && !isMobileOpen.value ? 'lg:justify-center' : '',
];

const iconClass = (path: string, exact = false) => (isActive(path, exact) ? 'text-brand-500' : 'text-gray-400');
</script>

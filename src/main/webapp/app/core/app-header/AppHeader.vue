<template>
  <header class="sticky top-0 flex w-full bg-white border-gray-200 z-[99999] dark:border-gray-800 dark:bg-gray-900 lg:border-b">
    <div class="flex flex-col items-center justify-between grow lg:flex-row lg:px-6">
      <!-- Left: toggle + title -->
      <div
        class="flex items-center justify-between w-full gap-2 px-3 py-3 border-b border-gray-200 dark:border-gray-800 sm:gap-4 lg:justify-normal lg:border-b-0 lg:px-0 lg:py-4"
      >
        <button
          @click="handleToggle"
          class="flex items-center justify-center w-10 h-10 text-gray-500 rounded-lg border-gray-200 dark:border-gray-800 dark:text-gray-400 lg:h-11 lg:w-11 lg:border hover:bg-gray-100 dark:hover:bg-gray-800"
        >
          <!-- Close icon (mobile open) -->
          <svg v-if="isMobileOpen" class="fill-current" width="24" height="24" viewBox="0 0 24 24">
            <path
              fill-rule="evenodd"
              clip-rule="evenodd"
              d="M6.21967 7.28131C5.92678 6.98841 5.92678 6.51354 6.21967 6.22065C6.51256 5.92775 6.98744 5.92775 7.28033 6.22065L11.999 10.9393L16.7176 6.22078C17.0105 5.92789 17.4854 5.92788 17.7782 6.22078C18.0711 6.51367 18.0711 6.98855 17.7782 7.28144L13.0597 12L17.7782 16.7186C18.0711 17.0115 18.0711 17.4863 17.7782 17.7792C17.4854 18.0721 17.0105 18.0721 16.7176 17.7792L11.999 13.0607L7.28033 17.7794C6.98744 18.0722 6.51256 18.0722 6.21967 17.7794C5.92678 17.4865 5.92678 17.0116 6.21967 16.7187L10.9384 12L6.21967 7.28131Z"
            />
          </svg>
          <!-- Hamburger icon -->
          <svg v-else width="16" height="12" viewBox="0 0 16 12" fill="none">
            <path
              fill-rule="evenodd"
              clip-rule="evenodd"
              d="M0.583252 1C0.583252 0.585788 0.919038 0.25 1.33325 0.25H14.6666C15.0808 0.25 15.4166 0.585786 15.4166 1C15.4166 1.41421 15.0808 1.75 14.6666 1.75L1.33325 1.75C0.919038 1.75 0.583252 1.41422 0.583252 1ZM0.583252 11C0.583252 10.5858 0.919038 10.25 1.33325 10.25L14.6666 10.25C15.0808 10.25 15.4166 10.5858 15.4166 11C15.4166 11.4142 15.0808 11.75 14.6666 11.75L1.33325 11.75C0.919038 11.75 0.583252 11.4142 0.583252 11ZM1.33325 5.25C0.919038 5.25 0.583252 5.58579 0.583252 6C0.583252 6.41421 0.919038 6.75 1.33325 6.75L7.99992 6.75C8.41413 6.75 8.74992 6.41421 8.74992 6C8.74992 5.58579 8.41413 5.25 7.99992 5.25L1.33325 5.25Z"
              fill="currentColor"
            />
          </svg>
        </button>

        <!-- Brand -->
        <router-link to="/" class="flex items-center gap-2 ml-1">
          <div class="flex items-center justify-center w-8 h-8 rounded-lg bg-brand-500">
            <svg class="fill-white" width="16" height="16" viewBox="0 0 24 24">
              <path
                d="M21 18v1c0 1.1-.9 2-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h14a2 2 0 012 2v1h-9a2 2 0 00-2 2v8a2 2 0 002 2h9zm-9-2h10V8H12v8zm4-2.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"
              />
            </svg>
          </div>
          <span class="text-sm font-semibold text-gray-800 dark:text-white hidden sm:block">Client Portal</span>
        </router-link>
      </div>

      <!-- Right: user info -->
      <div class="hidden items-center gap-4 px-5 py-4 lg:flex lg:justify-end lg:px-0">
        <!-- Dark mode toggle -->
        <button
          @click="toggleTheme"
          class="flex items-center justify-center w-9 h-9 rounded-full border border-gray-200 text-gray-500 hover:bg-gray-100 dark:border-gray-800 dark:text-gray-400 dark:hover:bg-gray-800"
        >
          <svg v-if="!isDark" class="fill-current" width="16" height="16" viewBox="0 0 24 24">
            <path
              d="M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z"
            />
          </svg>
          <svg v-else class="fill-current" width="16" height="16" viewBox="0 0 24 24">
            <path
              d="M12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5zM2 13h2c.55 0 1-.45 1-1s-.45-1-1-1H2c-.55 0-1 .45-1 1s.45 1 1 1zm18 0h2c.55 0 1-.45 1-1s-.45-1-1-1h-2c-.55 0-1 .45-1 1s.45 1 1 1zM11 2v2c0 .55.45 1 1 1s1-.45 1-1V2c0-.55-.45-1-1-1s-1 .45-1 1zm0 18v2c0 .55.45 1 1 1s1-.45 1-1v-2c0-.55-.45-1-1-1s-1 .45-1 1zM5.99 4.58a.996.996 0 0 0-1.41 0 .996.996 0 0 0 0 1.41l1.06 1.06c.39.39 1.03.39 1.41 0s.39-1.03 0-1.41L5.99 4.58zm12.37 12.37a.996.996 0 0 0-1.41 0 .996.996 0 0 0 0 1.41l1.06 1.06c.39.39 1.03.39 1.41 0a.996.996 0 0 0 0-1.41l-1.06-1.06zm1.06-10.96a.996.996 0 0 0 0-1.41.996.996 0 0 0-1.41 0l-1.06 1.06c-.39.39-.39 1.03 0 1.41s1.03.39 1.41 0l1.06-1.06zM7.05 18.36a.996.996 0 0 0 0-1.41.996.996 0 0 0-1.41 0l-1.06 1.06c-.39.39-.39 1.03 0 1.41s1.03.39 1.41 0l1.06-1.06z"
            />
          </svg>
        </button>

        <!-- User menu -->
        <div v-if="authenticated" class="relative" ref="userMenuRef">
          <button class="flex items-center gap-2.5 text-gray-700 dark:text-gray-400" @click="toggleUserMenu">
            <div class="flex items-center justify-center w-9 h-9 rounded-full bg-brand-500 text-white text-sm font-bold flex-shrink-0">
              {{ userInitial }}
            </div>
            <div class="hidden xl:block text-left mr-1">
              <p class="text-sm font-medium text-gray-800 dark:text-white leading-none">{{ username }}</p>
              <p class="text-xs text-gray-500 dark:text-gray-400 mt-0.5">{{ inProduction ? 'Production' : 'Development' }}</p>
            </div>
            <component :is="chevronDownIcon" :size="16" :class="['transition-transform duration-200', userMenuOpen ? 'rotate-180' : '']" />
          </button>

          <!-- Dropdown -->
          <div
            v-if="userMenuOpen"
            class="absolute right-0 mt-4 flex w-[260px] flex-col rounded-2xl border border-gray-200 bg-white p-3 shadow-theme-lg dark:border-gray-800 dark:bg-gray-900 z-[99999]"
          >
            <div class="pb-3 border-b border-gray-200 dark:border-gray-800 mb-1">
              <span class="block font-medium text-gray-800 text-sm dark:text-white">{{ username }}</span>
              <span class="mt-0.5 block text-xs text-gray-500 dark:text-gray-400">{{ inProduction ? 'Production' : 'Development' }}</span>
            </div>

            <ul class="flex flex-col gap-1 py-2 border-b border-gray-200 dark:border-gray-800">
              <li>
                <router-link
                  to="/account/settings"
                  @click="userMenuOpen = false"
                  class="flex items-center gap-3 px-3 py-2 text-sm font-medium text-gray-700 rounded-lg hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-white/5"
                >
                  <component :is="settingsIcon" :size="16" class="text-gray-500" />
                  Account Settings
                </router-link>
              </li>
              <li>
                <router-link
                  to="/account/password"
                  @click="userMenuOpen = false"
                  class="flex items-center gap-3 px-3 py-2 text-sm font-medium text-gray-700 rounded-lg hover:bg-gray-100 dark:text-gray-300 dark:hover:bg-white/5"
                >
                  <component :is="keyRoundIcon" :size="16" class="text-gray-500" />
                  Change Password
                </router-link>
              </li>
            </ul>

            <button
              @click="logout"
              class="flex items-center gap-3 px-3 py-2 mt-2 text-sm font-medium text-error-600 rounded-lg hover:bg-error-50 dark:text-red-400 dark:hover:bg-red-500/10 w-full"
            >
              <component :is="logOutIcon" :size="16" />
              Sign Out
            </button>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import { computed, inject, onMounted, onUnmounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { ChevronDown, Settings, KeyRound, LogOut } from 'lucide-vue-next';

// Expose as plain variables for <component :is="..."> (required by Vue compat mode)
const chevronDownIcon = ChevronDown;
const settingsIcon = Settings;
const keyRoundIcon = KeyRound;
const logOutIcon = LogOut;
import { useSidebar } from '@/composables/useSidebar';
import { useStore } from '@/store';

const { toggleSidebar, toggleMobileSidebar, isMobileOpen } = useSidebar();
const store = useStore();
const { authenticated, userIdentity } = storeToRefs(store);
const router = useRouter();

const username = computed(() => userIdentity.value?.login ?? '');
const userInitial = computed(() => username.value.charAt(0).toUpperCase() || '?');
const inProduction = computed(() => store.activeProfiles.indexOf('prod') > -1);

const handleToggle = () => {
  if (window.innerWidth >= 1024) {
    toggleSidebar();
  } else {
    toggleMobileSidebar();
  }
};

// Dark mode
const isDark = ref(false);
const toggleTheme = () => {
  isDark.value = !isDark.value;
  document.documentElement.classList.toggle('dark', isDark.value);
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light');
};
if (typeof window !== 'undefined') {
  isDark.value = localStorage.getItem('theme') === 'dark';
  document.documentElement.classList.toggle('dark', isDark.value);
}

// User menu dropdown with click-outside
const userMenuOpen = ref(false);
const userMenuRef = ref<HTMLElement | null>(null);

const toggleUserMenu = () => {
  userMenuOpen.value = !userMenuOpen.value;
};

const handleClickOutside = (event: MouseEvent) => {
  if (userMenuRef.value && !userMenuRef.value.contains(event.target as Node)) {
    userMenuOpen.value = false;
  }
};

onMounted(() => document.addEventListener('click', handleClickOutside));
onUnmounted(() => document.removeEventListener('click', handleClickOutside));

const logout = async () => {
  localStorage.removeItem('jhi-authenticationToken');
  sessionStorage.removeItem('jhi-authenticationToken');
  store.logout();
  userMenuOpen.value = false;
  if (router.currentRoute.value.path !== '/') {
    await router.push('/');
  }
};
</script>

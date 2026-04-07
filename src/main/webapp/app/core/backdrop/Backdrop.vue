<template>
  <div v-if="isMobileOpen" class="fixed inset-0 bg-gray-900/50 z-[9999] lg:hidden" @click="toggleMobileSidebar" />
</template>

<script setup lang="ts">
defineOptions({ compatConfig: { MODE: 3 } });

import { useSidebar } from '@/composables/useSidebar';
const { toggleMobileSidebar, isMobileOpen } = useSidebar();
</script>

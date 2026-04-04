<template>
  <div class="sui-stat-card">
    <div class="stat-content">
      <div class="stat-label">{{ label }}</div>
      <div class="stat-value">{{ value }}</div>
      <div class="stat-change" :class="changeClass">
        {{ change }} <span>{{ changeSuffix }}</span>
      </div>
    </div>
    <div class="stat-icon" :class="iconBg">
      <font-awesome-icon :icon="icon" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  label: string;
  value: string;
  change: string;
  changeSuffix?: string;
  icon: string;
  iconBg: string;
  trend: 'up' | 'down' | 'neutral';
}>();

const changeClass = computed(() => `${props.trend}`);
</script>

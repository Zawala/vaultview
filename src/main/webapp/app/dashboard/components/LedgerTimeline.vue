<template>
  <div>
    <div class="sui-card-header">
      <h6>{{ title }}</h6>
      <div class="card-description" v-html="description"></div>
    </div>
    <div class="sui-card-body">
      <ul class="sui-timeline">
        <li v-for="item in items" :key="item.id" class="timeline-item">
          <div class="timeline-dot" :class="`bg-gradient-${item.color}`">
            <font-awesome-icon :icon="item.icon" />
          </div>
          <div class="timeline-content">
            <div class="timeline-title">{{ item.title }}</div>
            <div class="timeline-time">{{ item.time }}</div>
          </div>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string;
  description?: string;
  items: Array<{
    id: number;
    color: string;
    icon: string;
    title: string;
    time: string;
  }>;
}>();
</script>

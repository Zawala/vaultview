<template>
  <div>
    <div class="sui-card-header">
      <h6>{{ title }}</h6>
      <div class="card-description" v-html="description"></div>
    </div>
    <div class="sui-card-body">
      <div class="sui-chart-container">
        <svg :width="svgWidth" :height="svgHeight" :viewBox="`0 0 ${svgWidth} ${svgHeight}`">
          <!-- Grid lines -->
          <line
            v-for="i in 5"
            :key="`grid-${i}`"
            :x1="paddingLeft"
            :y1="paddingTop + ((i - 1) * chartHeight) / 4"
            :x2="svgWidth - paddingRight"
            :y2="paddingTop + ((i - 1) * chartHeight) / 4"
            stroke="#f0f2f5"
            stroke-width="1"
          />

          <!-- Bars -->
          <rect
            v-for="(bar, i) in bars"
            :key="`bar-${i}`"
            :x="bar.x"
            :y="bar.y"
            :width="barWidth - 4"
            :height="bar.height"
            rx="4"
            ry="4"
            :fill="barColor"
            opacity="0.85"
          />

          <!-- Labels -->
          <text
            v-for="(bar, i) in bars"
            :key="`label-${i}`"
            :x="bar.x + (barWidth - 4) / 2"
            :y="svgHeight - 4"
            text-anchor="middle"
            font-size="10"
            fill="#8392ab"
          >
            {{ chart.labels[i] }}
          </text>
        </svg>
      </div>

      <!-- Legend items -->
      <div class="grid grid-cols-2 sm:grid-cols-4 gap-2 mt-3" v-if="items && items.length">
        <div v-for="(item, i) in items" :key="`item-${i}`" class="flex items-center gap-2">
          <div class="flex items-center justify-center rounded w-7 h-7 text-[0.65rem] text-white flex-shrink-0 bg-brand-500">
            <font-awesome-icon :icon="item.icon.component" />
          </div>
          <div>
            <div class="text-[0.7rem] text-gray-500 dark:text-gray-400 uppercase font-bold tracking-wide">
              {{ item.label }}
            </div>
            <div class="text-sm font-bold text-gray-800 dark:text-white/90">
              {{ item.progress.content }}
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  title: string;
  description?: string;
  barColor?: string;
  chart: {
    labels: string[];
    datasets: { label: string; data: number[] };
  };
  items?: Array<{
    icon: { color: string; component: any };
    label: string;
    progress: { content: string; percentage: number };
  }>;
}>();

const svgWidth = 400;
const svgHeight = 180;
const paddingLeft = 10;
const paddingRight = 10;
const paddingTop = 12;
const paddingBottom = 22;
const chartHeight = svgHeight - paddingTop - paddingBottom;

const color = computed(() => props.barColor ?? '#2dce89');

const maxValue = computed(() => Math.max(...props.chart.datasets.data, 1));
const barCount = computed(() => props.chart.labels.length);
const barWidth = computed(() => (svgWidth - paddingLeft - paddingRight) / barCount.value);

const bars = computed(() =>
  props.chart.datasets.data.map((val, i) => {
    const h = (val / maxValue.value) * chartHeight;
    return {
      x: paddingLeft + i * barWidth.value,
      y: paddingTop + (chartHeight - h),
      height: h,
    };
  }),
);

const barColor = computed(() => color.value);
</script>

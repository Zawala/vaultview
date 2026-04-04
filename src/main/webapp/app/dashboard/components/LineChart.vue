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

          <!-- Area fills -->
          <path v-for="(ds, di) in chart.datasets" :key="`area-${di}`" :d="areaPath(ds.data)" :fill="lineColors[di]" :fill-opacity="0.12" />

          <!-- Lines -->
          <path
            v-for="(ds, di) in chart.datasets"
            :key="`line-${di}`"
            :d="linePath(ds.data)"
            :stroke="lineColors[di]"
            stroke-width="2.5"
            fill="none"
            stroke-linecap="round"
            stroke-linejoin="round"
          />

          <!-- Dots -->
          <circle
            v-for="(pt, pi) in allPoints"
            :key="`dot-${pi}`"
            :cx="pt.cx"
            :cy="pt.cy"
            r="3"
            :fill="lineColors[pt.di]"
            stroke="#fff"
            stroke-width="1.5"
          />

          <!-- X Labels -->
          <text
            v-for="(label, i) in chart.labels"
            :key="`xlabel-${i}`"
            :x="xPos(i)"
            :y="svgHeight - 4"
            text-anchor="middle"
            font-size="10"
            fill="#8392ab"
          >
            {{ label }}
          </text>
        </svg>
      </div>

      <!-- Legend -->
      <div class="d-flex gap-3 mt-3" style="gap: 1rem">
        <div v-for="(ds, di) in chart.datasets" :key="`legend-${di}`" class="d-flex align-items-center" style="gap: 0.4rem">
          <span
            style="width: 10px; height: 10px; border-radius: 50%; display: inline-block"
            :style="{ backgroundColor: lineColors[di] }"
          ></span>
          <span style="font-size: 0.75rem; color: #8392ab; font-weight: 600">{{ ds.label }}</span>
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
  chart: {
    labels: string[];
    datasets: Array<{ label: string; data: number[] }>;
  };
}>();

const svgWidth = 520;
const svgHeight = 200;
const paddingLeft = 10;
const paddingRight = 10;
const paddingTop = 16;
const paddingBottom = 24;
const chartHeight = svgHeight - paddingTop - paddingBottom;
const chartWidth = svgWidth - paddingLeft - paddingRight;

const lineColors = ['#2dce89', '#5e72e4', '#fb6340', '#11cdef'];

const maxValue = computed(() => {
  const all = props.chart.datasets.flatMap(d => d.data);
  return Math.max(...all, 1);
});

const xPos = (i: number) => {
  const count = props.chart.labels.length;
  return paddingLeft + (i / (count - 1)) * chartWidth;
};

const yPos = (val: number) => {
  return paddingTop + chartHeight - (val / maxValue.value) * chartHeight;
};

const linePath = (data: number[]) => {
  return data.map((val, i) => `${i === 0 ? 'M' : 'L'} ${xPos(i).toFixed(1)} ${yPos(val).toFixed(1)}`).join(' ');
};

const areaPath = (data: number[]) => {
  const line = data.map((val, i) => `${i === 0 ? 'M' : 'L'} ${xPos(i).toFixed(1)} ${yPos(val).toFixed(1)}`).join(' ');
  const lastX = xPos(data.length - 1).toFixed(1);
  const firstX = xPos(0).toFixed(1);
  const baseline = (paddingTop + chartHeight).toFixed(1);
  return `${line} L ${lastX} ${baseline} L ${firstX} ${baseline} Z`;
};

const allPoints = computed(() => props.chart.datasets.flatMap((ds, di) => ds.data.map((val, i) => ({ cx: xPos(i), cy: yPos(val), di }))));
</script>

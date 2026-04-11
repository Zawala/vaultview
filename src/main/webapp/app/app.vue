<template>
  <div id="app" class="font-outfit">
    <ribbon />

    <template v-if="showSidebar">
      <div class="min-h-screen xl:flex">
        <app-sidebar />
        <app-backdrop />
        <div
          class="flex-1 transition-all duration-300 ease-in-out min-w-0"
          :class="isExpanded || isHovered ? 'lg:ml-[270px]' : 'lg:ml-[90px]'"
        >
          <app-header />
          <div class="p-4 mx-auto max-w-screen-2xl md:p-6">
            <router-view />
          </div>
        </div>
      </div>
    </template>

    <template v-else>
      <router-view />
    </template>

    <!-- Toast notifications -->
    <div class="fixed top-4 right-4 z-[99999] flex flex-col gap-2 max-w-sm">
      <transition-group name="toast">
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="rounded-lg border px-4 py-3 text-sm shadow-lg backdrop-blur-sm"
          :class="{
            'border-blue-200 bg-blue-50/95 text-blue-800 dark:border-blue-800 dark:bg-blue-900/80 dark:text-blue-200':
              toast.variant === 'info',
            'border-success-200 bg-success-50/95 text-success-800 dark:border-success-800 dark:bg-success-900/80 dark:text-success-200':
              toast.variant === 'success',
            'border-error-200 bg-error-50/95 text-error-800 dark:border-error-800 dark:bg-error-900/80 dark:text-error-200':
              toast.variant === 'error',
          }"
        >
          <p class="font-semibold text-xs uppercase tracking-wide mb-0.5">{{ toast.title }}</p>
          <p>{{ toast.message }}</p>
        </div>
      </transition-group>
    </div>
  </div>
</template>

<script lang="ts" src="./app.component.ts"></script>

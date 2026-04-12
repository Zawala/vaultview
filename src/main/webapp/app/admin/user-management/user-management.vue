<template>
  <div>
    <div class="mb-6 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
      <h2
        id="user-management-page-heading"
        class="text-xl font-semibold text-gray-800 dark:text-white/90"
        data-cy="userManagementPageHeading"
      >
        {{ t$('userManagement.home.title') }}
      </h2>
      <div class="flex gap-2">
        <button
          @click="handleSyncList"
          :disabled="isLoading"
          class="inline-flex items-center gap-2 rounded-lg border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 shadow-theme-xs hover:bg-gray-50 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-300 dark:hover:bg-gray-700 disabled:opacity-50"
        >
          <svg class="h-4 w-4" :class="{ 'animate-spin': isLoading }" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"
            />
          </svg>
          {{ t$('userManagement.home.refreshListLabel') }}
        </button>
        <router-link
          :to="{ name: 'JhiUserCreate' }"
          class="inline-flex items-center gap-2 rounded-lg bg-brand-500 px-4 py-2 text-sm font-medium text-white shadow-theme-xs hover:bg-brand-600"
        >
          <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
          </svg>
          {{ t$('userManagement.home.createLabel') }}
        </router-link>
      </div>
    </div>

    <div v-if="users" class="overflow-hidden rounded-2xl border border-gray-200 bg-white dark:border-gray-800 dark:bg-white/[0.03]">
      <div class="overflow-x-auto">
        <table class="min-w-full" aria-describedby="Users">
          <thead>
            <tr class="border-b border-gray-200 dark:border-gray-800">
              <th
                @click="changeOrder('id')"
                class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400"
              >
                {{ t$('global.field.id') }}
              </th>
              <th
                @click="changeOrder('login')"
                class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400"
              >
                {{ t$('userManagement.login') }}
              </th>
              <th
                @click="changeOrder('email')"
                class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400"
              >
                {{ t$('userManagement.email') }}
              </th>
              <th class="px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">Status</th>
              <th
                @click="changeOrder('langKey')"
                class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400"
              >
                {{ t$('userManagement.langKey') }}
              </th>
              <th class="px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400">
                {{ t$('userManagement.profiles') }}
              </th>
              <th
                @click="changeOrder('createdDate')"
                class="cursor-pointer px-5 py-3 text-left text-xs font-medium uppercase text-gray-500 dark:text-gray-400"
              >
                {{ t$('userManagement.createdDate') }}
              </th>
              <th class="px-5 py-3 text-right text-xs font-medium uppercase text-gray-500 dark:text-gray-400">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100 dark:divide-gray-800">
            <tr v-if="isLoading && users.length === 0">
              <td colspan="8" class="px-5 py-12 text-center">
                <div class="flex flex-col items-center justify-center gap-2 text-gray-500 dark:text-gray-400">
                  <svg class="h-6 w-6 animate-spin" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                    <path
                      class="opacity-75"
                      fill="currentColor"
                      d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                    ></path>
                  </svg>
                  <span class="text-sm">Loading users...</span>
                </div>
              </td>
            </tr>
            <tr v-else-if="!isLoading && users.length === 0">
              <td colspan="8" class="px-5 py-12 text-center">
                <div class="flex flex-col items-center justify-center gap-2 text-gray-500 dark:text-gray-400">
                  <svg class="h-10 w-10 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="1.5"
                      d="M17 20h5v-2a4 4 0 00-3-3.87M9 20H4v-2a4 4 0 013-3.87m6-5.13a4 4 0 11-8 0 4 4 0 018 0zm6 3a3 3 0 11-6 0 3 3 0 016 0z"
                    />
                  </svg>
                  <p class="text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('userManagement.home.notFound') }}</p>
                </div>
              </td>
            </tr>
            <tr v-for="user in users" :key="user.id ?? user.login" :id="user.login" class="hover:bg-gray-50 dark:hover:bg-white/[0.02]">
              <td class="px-5 py-4 text-sm text-gray-800 dark:text-white/90">
                <router-link
                  v-if="user.login"
                  :to="{ name: 'JhiUserView', params: { userId: user.login } }"
                  class="text-brand-500 hover:text-brand-600"
                >
                  {{ user.id ?? '—' }}
                </router-link>
                <span v-else>{{ user.id ?? '—' }}</span>
              </td>
              <td class="px-5 py-4 text-sm text-gray-800 dark:text-white/90">{{ user.login || '—' }}</td>
              <td class="px-5 py-4 text-sm text-gray-600 dark:text-gray-400">{{ user.email || '—' }}</td>
              <td class="px-5 py-4">
                <button
                  v-if="!user.activated"
                  @click="setActive(user, true)"
                  class="inline-flex rounded-full bg-error-50 px-2.5 py-0.5 text-xs font-medium text-error-700 dark:bg-error-500/10 dark:text-error-400"
                >
                  {{ t$('userManagement.deactivated') }}
                </button>
                <button
                  v-if="user.activated"
                  @click="setActive(user, false)"
                  :disabled="username === user.login"
                  class="inline-flex rounded-full bg-success-50 px-2.5 py-0.5 text-xs font-medium text-success-700 dark:bg-success-500/10 dark:text-success-400 disabled:opacity-50"
                >
                  {{ t$('userManagement.activated') }}
                </button>
              </td>
              <td class="px-5 py-4 text-sm text-gray-600 dark:text-gray-400">{{ user.langKey || '—' }}</td>
              <td class="px-5 py-4">
                <div class="flex flex-wrap gap-1">
                  <span
                    v-for="authority of user.authorities"
                    :key="authority"
                    class="inline-flex rounded-full bg-brand-50 px-2.5 py-0.5 text-xs font-medium text-brand-700 dark:bg-brand-500/10 dark:text-brand-400"
                  >
                    {{ authority }}
                  </span>
                  <span v-if="!user.authorities || user.authorities.length === 0" class="text-sm text-gray-400">—</span>
                </div>
              </td>
              <td class="px-5 py-4 text-sm text-gray-600 dark:text-gray-400">
                {{ user.createdDate ? formatDate(user.createdDate) : '—' }}
              </td>
              <td class="px-5 py-4 text-right">
                <div class="flex items-center justify-end gap-2">
                  <router-link
                    v-if="user.login"
                    :to="{ name: 'JhiUserView', params: { userId: user.login } }"
                    class="inline-flex items-center rounded-lg border border-gray-300 p-1.5 text-gray-500 hover:bg-gray-50 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-800"
                  >
                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        stroke-width="2"
                        d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"
                      />
                    </svg>
                  </router-link>
                  <router-link
                    v-if="user.login"
                    :to="{ name: 'JhiUserEdit', params: { userId: user.login } }"
                    class="inline-flex items-center rounded-lg border border-gray-300 p-1.5 text-gray-500 hover:bg-gray-50 dark:border-gray-700 dark:text-gray-400 dark:hover:bg-gray-800"
                  >
                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        stroke-width="2"
                        d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
                      />
                    </svg>
                  </router-link>
                  <button
                    @click="prepareRemove(user)"
                    :disabled="username === user.login"
                    class="inline-flex items-center rounded-lg border border-error-300 p-1.5 text-error-500 hover:bg-error-50 dark:border-error-700 dark:hover:bg-error-500/10 disabled:opacity-50"
                  >
                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        stroke-width="2"
                        d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                      />
                    </svg>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Pagination -->
    <div v-show="users && users.length > 0" class="mt-4 flex flex-col sm:flex-row items-center justify-between gap-4">
      <jhi-item-count :page="page" :total="queryCount" :itemsPerPage="itemsPerPage"></jhi-item-count>
      <div class="flex items-center gap-1">
        <button
          @click="page > 1 && (page--, loadPage(page))"
          :disabled="page <= 1"
          class="inline-flex items-center rounded-lg border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 dark:border-gray-700 dark:text-gray-300 dark:hover:bg-gray-800 disabled:opacity-50"
        >
          Previous
        </button>
        <span class="px-3 py-1.5 text-sm text-gray-600 dark:text-gray-400"
          >Page {{ page }} of {{ Math.ceil(totalItems / itemsPerPage) }}</span
        >
        <button
          @click="page < Math.ceil(totalItems / itemsPerPage) && (page++, loadPage(page))"
          :disabled="page >= Math.ceil(totalItems / itemsPerPage)"
          class="inline-flex items-center rounded-lg border border-gray-300 px-3 py-1.5 text-sm text-gray-700 hover:bg-gray-50 dark:border-gray-700 dark:text-gray-300 dark:hover:bg-gray-800 disabled:opacity-50"
        >
          Next
        </button>
      </div>
    </div>

    <!-- Delete confirmation modal -->
    <div v-if="showDeleteModal" class="fixed inset-0 z-[99999] flex items-center justify-center">
      <div class="fixed inset-0 bg-gray-900/50" @click="showDeleteModal = false"></div>
      <div
        class="relative z-10 w-full max-w-md rounded-2xl border border-gray-200 bg-white p-6 shadow-theme-xl dark:border-gray-800 dark:bg-gray-900"
      >
        <h3 class="mb-2 text-lg font-semibold text-gray-800 dark:text-white/90">{{ t$('entity.delete.title') }}</h3>
        <p class="mb-6 text-sm text-gray-600 dark:text-gray-400" id="jhi-delete-user-heading">
          {{ t$('userManagement.delete.question', { login: removeId }) }}
        </p>
        <div class="flex justify-end gap-3">
          <button
            @click="showDeleteModal = false"
            class="rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 dark:border-gray-700 dark:text-gray-300 dark:hover:bg-gray-800"
          >
            {{ t$('entity.action.cancel') }}
          </button>
          <button
            @click="deleteUser()"
            id="confirm-delete-user"
            class="rounded-lg bg-error-600 px-4 py-2 text-sm font-medium text-white hover:bg-error-700"
          >
            {{ t$('entity.action.delete') }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./user-management.component.ts"></script>

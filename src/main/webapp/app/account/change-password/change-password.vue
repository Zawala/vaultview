<template>
  <div class="mx-auto max-w-2xl">
    <div class="mb-6">
      <h2 v-if="username" id="password-title" class="text-xl font-semibold text-gray-800 dark:text-white/90">
        <span v-html="t$('password.title', { username })"></span>
      </h2>
    </div>

    <div
      v-if="success"
      class="mb-4 rounded-lg border border-success-300 bg-success-50 p-4 text-sm text-success-700 dark:border-success-700 dark:bg-success-500/10 dark:text-success-400"
      v-html="t$('password.messages.success')"
    ></div>
    <div
      v-if="error"
      class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
      v-html="t$('password.messages.error')"
    ></div>
    <div
      v-if="doNotMatch"
      class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
    >
      {{ t$('global.messages.error.dontmatch') }}
    </div>

    <div class="rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-white/[0.03]">
      <form @submit.prevent="changePassword()">
        <div class="space-y-5">
          <!-- Current Password -->
          <div>
            <label for="currentPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
              {{ t$('global.form.currentpassword.label') }}<span class="text-error-500">*</span>
            </label>
            <input
              type="password"
              id="currentPassword"
              name="currentPassword"
              v-model="v$.resetPassword.currentPassword.$model"
              :placeholder="t$('global.form.currentpassword.placeholder')"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              required
              data-cy="currentPassword"
            />
            <div v-if="v$.resetPassword.currentPassword.$anyDirty && v$.resetPassword.currentPassword.$invalid" class="mt-1.5">
              <p v-if="!v$.resetPassword.currentPassword.required" class="text-xs text-error-500">
                {{ t$('global.messages.validate.newpassword.required') }}
              </p>
            </div>
          </div>

          <!-- New Password -->
          <div>
            <label for="newPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
              {{ t$('global.form.newpassword.label') }}<span class="text-error-500">*</span>
            </label>
            <input
              type="password"
              id="newPassword"
              name="newPassword"
              v-model="v$.resetPassword.newPassword.$model"
              :placeholder="t$('global.form.newpassword.placeholder')"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              minlength="4"
              maxlength="50"
              required
              data-cy="newPassword"
            />
            <div v-if="v$.resetPassword.newPassword.$anyDirty && v$.resetPassword.newPassword.$invalid" class="mt-1.5">
              <p v-if="!v$.resetPassword.newPassword.required" class="text-xs text-error-500">
                {{ t$('global.messages.validate.newpassword.required') }}
              </p>
              <p v-if="!v$.resetPassword.newPassword.minLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.newpassword.minlength') }}
              </p>
              <p v-if="!v$.resetPassword.newPassword.maxLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.newpassword.maxlength') }}
              </p>
            </div>
          </div>

          <!-- Confirm Password -->
          <div>
            <label for="confirmPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
              {{ t$('global.form.confirmpassword.label') }}<span class="text-error-500">*</span>
            </label>
            <input
              type="password"
              id="confirmPassword"
              name="confirmPassword"
              v-model="v$.resetPassword.confirmPassword.$model"
              :placeholder="t$('global.form.confirmpassword.placeholder')"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              minlength="4"
              maxlength="50"
              required
              data-cy="confirmPassword"
            />
            <div v-if="v$.resetPassword.confirmPassword.$anyDirty && v$.resetPassword.confirmPassword.$invalid" class="mt-1.5">
              <p v-if="!v$.resetPassword.confirmPassword.sameAsPassword" class="text-xs text-error-500">
                {{ t$('global.messages.error.dontmatch') }}
              </p>
            </div>
          </div>

          <!-- Submit -->
          <div>
            <button
              type="submit"
              :disabled="v$.resetPassword.$invalid"
              data-cy="submit"
              class="inline-flex items-center justify-center px-5 py-3 text-sm font-medium text-white transition rounded-lg bg-brand-500 shadow-theme-xs hover:bg-brand-600 disabled:opacity-50"
            >
              {{ t$('password.form.button') }}
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>
</template>

<script lang="ts" src="./change-password.component.ts"></script>

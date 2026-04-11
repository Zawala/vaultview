<template>
  <FullScreenLayout>
    <div class="relative p-6 bg-white z-1 dark:bg-gray-900 sm:p-0">
      <div class="relative flex flex-col justify-center w-full h-screen lg:flex-row dark:bg-gray-900">
        <!-- Left: form -->
        <div class="flex flex-col flex-1 w-full lg:w-1/2">
          <div class="w-full max-w-md pt-10 mx-auto">
            <router-link
              to="/login"
              class="inline-flex items-center text-sm text-gray-500 transition-colors hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300"
            >
              <svg class="stroke-current" width="20" height="20" viewBox="0 0 20 20" fill="none">
                <path
                  d="M12.7083 5L7.5 10.2083L12.7083 15.4167"
                  stroke=""
                  stroke-width="1.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
              </svg>
              Back to sign in
            </router-link>
          </div>
          <div class="flex flex-col justify-center flex-1 w-full max-w-md mx-auto">
            <div>
              <div class="mb-5 sm:mb-8">
                <h1 class="mb-2 font-semibold text-gray-800 text-title-sm dark:text-white/90 sm:text-title-md">
                  {{ t$('reset.request.title') }}
                </h1>
              </div>

              <div
                v-if="keyMissing"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
                v-html="t$('reset.finish.messages.keymissing')"
              ></div>
              <div
                v-if="error"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
              >
                {{ t$('reset.finish.messages.error') }}
              </div>
              <div
                v-if="success"
                class="mb-4 rounded-lg border border-success-300 bg-success-50 p-4 text-sm text-success-700 dark:border-success-700 dark:bg-success-500/10 dark:text-success-400"
              >
                <span v-html="t$('reset.finish.messages.success')"></span>
                <a class="text-brand-500 hover:text-brand-600 dark:text-brand-400 cursor-pointer ml-1" @click="showLogin()">{{
                  t$('global.messages.info.authenticated.link')
                }}</a>
              </div>
              <div
                v-if="doNotMatch"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
              >
                {{ t$('global.messages.error.dontmatch') }}
              </div>

              <div
                v-if="!success && !keyMissing"
                class="mb-4 rounded-lg border border-warning-300 bg-warning-50 p-4 text-sm text-warning-700 dark:border-warning-700 dark:bg-warning-500/10 dark:text-warning-400"
              >
                {{ t$('reset.finish.messages.info') }}
              </div>

              <div v-if="!keyMissing">
                <form v-if="!success" @submit.prevent="finishReset()">
                  <div class="space-y-5">
                    <!-- New Password -->
                    <div>
                      <label for="newPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
                        {{ t$('global.form.newpassword.label') }}<span class="text-error-500">*</span>
                      </label>
                      <input
                        type="password"
                        id="newPassword"
                        name="newPassword"
                        v-model="v$.resetAccount.newPassword.$model"
                        :placeholder="t$('global.form.newpassword.placeholder')"
                        class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
                        minlength="4"
                        maxlength="50"
                        required
                        data-cy="resetPassword"
                      />
                      <div v-if="v$.resetAccount.newPassword.$anyDirty && v$.resetAccount.newPassword.$invalid" class="mt-1.5">
                        <p v-if="!v$.resetAccount.newPassword.required" class="text-xs text-error-500">
                          {{ t$('global.messages.validate.newpassword.required') }}
                        </p>
                        <p v-if="!v$.resetAccount.newPassword.minLength" class="text-xs text-error-500">
                          {{ t$('global.messages.validate.newpassword.minlength') }}
                        </p>
                        <p v-if="!v$.resetAccount.newPassword.maxLength" class="text-xs text-error-500">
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
                        v-model="v$.resetAccount.confirmPassword.$model"
                        :placeholder="t$('global.form.confirmpassword.placeholder')"
                        class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
                        minlength="4"
                        maxlength="50"
                        required
                        data-cy="confirmResetPassword"
                      />
                      <div v-if="v$.resetAccount.confirmPassword.$anyDirty && v$.resetAccount.confirmPassword.$invalid" class="mt-1.5">
                        <p v-if="!v$.resetAccount.confirmPassword.sameAsPassword" class="text-xs text-error-500">
                          {{ t$('global.messages.error.dontmatch') }}
                        </p>
                      </div>
                    </div>

                    <!-- Submit -->
                    <div>
                      <button
                        type="submit"
                        :disabled="v$.resetAccount.$invalid"
                        data-cy="submit"
                        class="flex items-center justify-center w-full px-4 py-3 text-sm font-medium text-white transition rounded-lg bg-brand-500 shadow-theme-xs hover:bg-brand-600 disabled:opacity-50"
                      >
                        {{ t$('password.form.button') }}
                      </button>
                    </div>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </div>

        <!-- Right: brand panel -->
        <div class="relative items-center hidden w-full h-full lg:w-1/2 bg-brand-950 dark:bg-white/5 lg:grid">
          <div class="flex items-center justify-center z-1">
            <CommonGridShape />
            <div class="flex flex-col items-center max-w-xs">
              <div class="flex items-center justify-center w-16 h-16 rounded-2xl bg-brand-500 mb-4">
                <svg class="fill-white" width="32" height="32" viewBox="0 0 24 24">
                  <path
                    d="M21 18v1c0 1.1-.9 2-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h14a2 2 0 012 2v1h-9a2 2 0 00-2 2v8a2 2 0 002 2h9zm-9-2h10V8H12v8zm4-2.5c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"
                  />
                </svg>
              </div>
              <p class="text-center text-gray-400 dark:text-white/60">Client Portal - Payments ISO Standard</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </FullScreenLayout>
</template>

<script lang="ts" src="./reset-password-finish.component.ts"></script>

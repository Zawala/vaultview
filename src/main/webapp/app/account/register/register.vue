<template>
  <FullScreenLayout>
    <div class="relative p-6 bg-white z-1 dark:bg-gray-900 sm:p-0">
      <div class="relative flex flex-col justify-center w-full h-screen lg:flex-row dark:bg-gray-900">
        <!-- Left: form -->
        <div class="flex flex-col flex-1 w-full overflow-y-auto lg:w-1/2">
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
          <div class="flex flex-col justify-center flex-1 w-full max-w-md mx-auto py-8">
            <div>
              <div class="mb-5 sm:mb-8">
                <h1 class="mb-2 font-semibold text-gray-800 text-title-sm dark:text-white/90 sm:text-title-md" data-cy="registerTitle">
                  {{ t$('register.title') }}
                </h1>
              </div>

              <div
                v-if="success"
                class="mb-4 rounded-lg border border-success-300 bg-success-50 p-4 text-sm text-success-700 dark:border-success-700 dark:bg-success-500/10 dark:text-success-400"
                v-html="t$('register.messages.success')"
              ></div>
              <div
                v-if="error"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
                v-html="t$('register.messages.error.fail')"
              ></div>
              <div
                v-if="errorUserExists"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
                v-html="t$('register.messages.error.userexists')"
              ></div>
              <div
                v-if="errorEmailExists"
                class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
                v-html="t$('register.messages.error.emailexists')"
              ></div>

              <form v-if="!success" @submit.prevent="register()">
                <div class="space-y-5">
                  <!-- Username -->
                  <div>
                    <label for="username" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
                      {{ t$('global.form.username.label') }}<span class="text-error-500">*</span>
                    </label>
                    <input
                      type="text"
                      id="username"
                      name="login"
                      v-model="v$.registerAccount.login.$model"
                      :class="inputClass(v$.registerAccount.login.$invalid, v$.registerAccount.login.$anyDirty)"
                      class="h-11 w-full rounded-lg border bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30"
                      required
                      minlength="1"
                      maxlength="50"
                      :placeholder="t$('global.form.username.placeholder')"
                      data-cy="username"
                    />
                    <div v-if="v$.registerAccount.login.$anyDirty && v$.registerAccount.login.$invalid" class="mt-1.5">
                      <p v-if="!v$.registerAccount.login.required" class="text-xs text-error-500">
                        {{ t$('register.messages.validate.login.required') }}
                      </p>
                      <p v-if="!v$.registerAccount.login.minLength" class="text-xs text-error-500">
                        {{ t$('register.messages.validate.login.minlength') }}
                      </p>
                      <p v-if="!v$.registerAccount.login.maxLength" class="text-xs text-error-500">
                        {{ t$('register.messages.validate.login.maxlength') }}
                      </p>
                      <p v-if="!v$.registerAccount.login.pattern" class="text-xs text-error-500">
                        {{ t$('register.messages.validate.login.pattern') }}
                      </p>
                    </div>
                  </div>

                  <!-- Email -->
                  <div>
                    <label for="email" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
                      {{ t$('global.form.email.label') }}<span class="text-error-500">*</span>
                    </label>
                    <input
                      type="email"
                      id="email"
                      name="email"
                      v-model="v$.registerAccount.email.$model"
                      :class="inputClass(v$.registerAccount.email.$invalid, v$.registerAccount.email.$anyDirty)"
                      class="h-11 w-full rounded-lg border bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30"
                      minlength="5"
                      maxlength="254"
                      required
                      :placeholder="t$('global.form.email.placeholder')"
                      data-cy="email"
                    />
                    <div v-if="v$.registerAccount.email.$anyDirty && v$.registerAccount.email.$invalid" class="mt-1.5">
                      <p v-if="!v$.registerAccount.email.required" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.email.required') }}
                      </p>
                      <p v-if="!v$.registerAccount.email.email" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.email.invalid') }}
                      </p>
                      <p v-if="!v$.registerAccount.email.minLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.email.minlength') }}
                      </p>
                      <p v-if="!v$.registerAccount.email.maxLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.email.maxlength') }}
                      </p>
                    </div>
                  </div>

                  <!-- New Password -->
                  <div>
                    <label for="firstPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
                      {{ t$('global.form.newpassword.label') }}<span class="text-error-500">*</span>
                    </label>
                    <input
                      type="password"
                      id="firstPassword"
                      name="password"
                      v-model="v$.registerAccount.password.$model"
                      :class="inputClass(v$.registerAccount.password.$invalid, v$.registerAccount.password.$anyDirty)"
                      class="h-11 w-full rounded-lg border bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30"
                      minlength="4"
                      maxlength="50"
                      required
                      :placeholder="t$('global.form.newpassword.placeholder')"
                      data-cy="firstPassword"
                    />
                    <div v-if="v$.registerAccount.password.$anyDirty && v$.registerAccount.password.$invalid" class="mt-1.5">
                      <p v-if="!v$.registerAccount.password.required" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.newpassword.required') }}
                      </p>
                      <p v-if="!v$.registerAccount.password.minLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.newpassword.minlength') }}
                      </p>
                      <p v-if="!v$.registerAccount.password.maxLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.newpassword.maxlength') }}
                      </p>
                    </div>
                  </div>

                  <!-- Confirm Password -->
                  <div>
                    <label for="secondPassword" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
                      {{ t$('global.form.confirmpassword.label') }}<span class="text-error-500">*</span>
                    </label>
                    <input
                      type="password"
                      id="secondPassword"
                      name="confirmPasswordInput"
                      v-model="v$.confirmPassword.$model"
                      :class="inputClass(v$.confirmPassword.$invalid, v$.confirmPassword.$dirty)"
                      class="h-11 w-full rounded-lg border bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30"
                      minlength="4"
                      maxlength="50"
                      required
                      :placeholder="t$('global.form.confirmpassword.placeholder')"
                      data-cy="secondPassword"
                    />
                    <div v-if="v$.confirmPassword.$dirty && v$.confirmPassword.$invalid" class="mt-1.5">
                      <p v-if="!v$.confirmPassword.required" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.confirmpassword.required') }}
                      </p>
                      <p v-if="!v$.confirmPassword.minLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.confirmpassword.minlength') }}
                      </p>
                      <p v-if="!v$.confirmPassword.maxLength" class="text-xs text-error-500">
                        {{ t$('global.messages.validate.confirmpassword.maxlength') }}
                      </p>
                      <p v-if="!v$.confirmPassword.sameAsPassword" class="text-xs text-error-500">
                        {{ t$('global.messages.error.dontmatch') }}
                      </p>
                    </div>
                  </div>

                  <!-- Submit -->
                  <div>
                    <button
                      type="submit"
                      :disabled="v$.$invalid"
                      data-cy="submit"
                      class="flex items-center justify-center w-full px-4 py-3 text-sm font-medium text-white transition rounded-lg bg-brand-500 shadow-theme-xs hover:bg-brand-600 disabled:opacity-50"
                    >
                      {{ t$('register.form.button') }}
                    </button>
                  </div>
                </div>
              </form>

              <div class="mt-5">
                <p class="text-sm font-normal text-center text-gray-700 dark:text-gray-400 sm:text-start">
                  {{ t$('global.messages.info.authenticated.prefix') }}
                  <a class="text-brand-500 hover:text-brand-600 dark:text-brand-400 cursor-pointer" @click="showLogin()">{{
                    t$('global.messages.info.authenticated.link')
                  }}</a>
                </p>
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

<script lang="ts" src="./register.component.ts"></script>

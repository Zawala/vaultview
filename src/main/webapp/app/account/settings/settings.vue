<template>
  <div class="mx-auto max-w-2xl">
    <div class="mb-6">
      <h2 v-if="username" id="settings-title" class="text-xl font-semibold text-gray-800 dark:text-white/90">
        <span v-html="t$('settings.title', { username })"></span>
      </h2>
    </div>

    <div
      v-if="success"
      class="mb-4 rounded-lg border border-success-300 bg-success-50 p-4 text-sm text-success-700 dark:border-success-700 dark:bg-success-500/10 dark:text-success-400"
      v-html="t$('settings.messages.success')"
    ></div>
    <div
      v-if="errorEmailExists"
      class="mb-4 rounded-lg border border-error-300 bg-error-50 p-4 text-sm text-error-700 dark:border-error-700 dark:bg-error-500/10 dark:text-error-400"
      v-html="t$('register.messages.error.emailexists')"
    ></div>

    <div class="rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-white/[0.03]">
      <form v-if="settingsAccount" @submit.prevent="save()">
        <div class="space-y-5">
          <!-- First Name -->
          <div>
            <label for="firstName" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
              {{ t$('settings.form.firstname.label') }}<span class="text-error-500">*</span>
            </label>
            <input
              type="text"
              id="firstName"
              name="firstName"
              :placeholder="t$('settings.form.firstname.placeholder')"
              v-model="v$.settingsAccount.firstName.$model"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              minlength="1"
              maxlength="50"
              required
              data-cy="firstname"
            />
            <div v-if="v$.settingsAccount.firstName.$anyDirty && v$.settingsAccount.firstName.$invalid" class="mt-1.5">
              <p v-if="!v$.settingsAccount.firstName.required" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.firstname.required') }}
              </p>
              <p v-if="!v$.settingsAccount.firstName.minLength" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.firstname.minlength') }}
              </p>
              <p v-if="!v$.settingsAccount.firstName.maxLength" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.firstname.maxlength') }}
              </p>
            </div>
          </div>

          <!-- Last Name -->
          <div>
            <label for="lastName" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">
              {{ t$('settings.form.lastname.label') }}<span class="text-error-500">*</span>
            </label>
            <input
              type="text"
              id="lastName"
              name="lastName"
              :placeholder="t$('settings.form.lastname.placeholder')"
              v-model="v$.settingsAccount.lastName.$model"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              minlength="1"
              maxlength="50"
              required
              data-cy="lastname"
            />
            <div v-if="v$.settingsAccount.lastName.$anyDirty && v$.settingsAccount.lastName.$invalid" class="mt-1.5">
              <p v-if="!v$.settingsAccount.lastName.required" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.lastname.required') }}
              </p>
              <p v-if="!v$.settingsAccount.lastName.minLength" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.lastname.minlength') }}
              </p>
              <p v-if="!v$.settingsAccount.lastName.maxLength" class="text-xs text-error-500">
                {{ t$('settings.messages.validate.lastname.maxlength') }}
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
              :placeholder="t$('global.form.email.placeholder')"
              v-model="v$.settingsAccount.email.$model"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:placeholder:text-white/30 dark:focus:border-brand-800"
              minlength="5"
              maxlength="254"
              required
              data-cy="email"
            />
            <div v-if="v$.settingsAccount.email.$anyDirty && v$.settingsAccount.email.$invalid" class="mt-1.5">
              <p v-if="!v$.settingsAccount.email.required" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.required') }}
              </p>
              <p v-if="!v$.settingsAccount.email.email" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.invalid') }}
              </p>
              <p v-if="!v$.settingsAccount.email.minLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.minlength') }}
              </p>
              <p v-if="!v$.settingsAccount.email.maxLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.maxlength') }}
              </p>
            </div>
          </div>

          <!-- Language -->
          <div v-if="languages && Object.keys(languages).length > 1">
            <label for="langKey" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-400">{{
              t$('settings.form.language')
            }}</label>
            <select
              id="langKey"
              name="langKey"
              v-model="settingsAccount.langKey"
              data-cy="langKey"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:bg-gray-900 dark:text-white/90 dark:focus:border-brand-800"
            >
              <option v-for="(language, key) in languages" :value="key" :key="'lang-' + key">{{ language.name }}</option>
            </select>
          </div>

          <!-- Submit -->
          <div>
            <button
              type="submit"
              :disabled="v$.settingsAccount.$invalid"
              data-cy="submit"
              class="inline-flex items-center justify-center px-5 py-3 text-sm font-medium text-white transition rounded-lg bg-brand-500 shadow-theme-xs hover:bg-brand-600 disabled:opacity-50"
            >
              {{ t$('settings.form.button') }}
            </button>
          </div>
        </div>
      </form>
    </div>
  </div>
</template>

<script lang="ts" src="./settings.component.ts"></script>

<template>
  <div class="mx-auto max-w-2xl">
    <div class="rounded-2xl border border-gray-200 bg-white p-6 dark:border-gray-800 dark:bg-white/[0.03]">
      <h2 id="myUserLabel" class="mb-6 text-xl font-semibold text-gray-800 dark:text-white/90">
        {{ t$('userManagement.home.createOrEditLabel') }}
      </h2>

      <form name="editForm" novalidate @submit.prevent="save()" v-if="userAccount">
        <div class="space-y-5">
          <div v-if="userAccount.id">
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('global.field.id') }}</label>
            <input
              type="text"
              class="h-11 w-full rounded-lg border border-gray-300 bg-gray-50 px-4 text-sm text-gray-500 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-400"
              v-model="userAccount.id"
              readonly
            />
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('userManagement.login') }}</label>
            <input
              type="text"
              class="h-11 w-full rounded-lg border px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 dark:text-white/90"
              :class="
                v$.userAccount.login.$invalid && v$.userAccount.login.$anyDirty
                  ? 'border-error-300 focus:border-error-300 focus:ring-error-500/10 dark:border-error-700'
                  : 'border-gray-300 focus:border-brand-300 focus:ring-brand-500/10 dark:border-gray-700'
              "
              v-model="v$.userAccount.login.$model"
            />
            <div v-if="v$.userAccount.login.$anyDirty && v$.userAccount.login.$invalid" class="mt-1.5 space-y-1">
              <p v-if="!v$.userAccount.login.required" class="text-xs text-error-500">{{ t$('entity.validation.required') }}</p>
              <p v-if="!v$.userAccount.login.maxLength" class="text-xs text-error-500">
                {{ t$('entity.validation.maxlength', { max: 50 }) }}
              </p>
              <p v-if="!v$.userAccount.login.pattern" class="text-xs text-error-500">{{ t$('entity.validation.patternLogin') }}</p>
            </div>
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300" for="firstName">{{
              t$('userManagement.firstName')
            }}</label>
            <input
              type="text"
              id="firstName"
              :placeholder="t$('settings.form[\'firstname.placeholder\']')"
              class="h-11 w-full rounded-lg border px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 dark:text-white/90"
              :class="
                v$.userAccount.firstName.$invalid && v$.userAccount.firstName.$anyDirty
                  ? 'border-error-300 focus:border-error-300 focus:ring-error-500/10 dark:border-error-700'
                  : 'border-gray-300 focus:border-brand-300 focus:ring-brand-500/10 dark:border-gray-700'
              "
              v-model="v$.userAccount.firstName.$model"
            />
            <div v-if="v$.userAccount.firstName.$anyDirty && v$.userAccount.firstName.$invalid" class="mt-1.5">
              <p v-if="!v$.userAccount.firstName.maxLength" class="text-xs text-error-500">
                {{ t$('entity.validation.maxlength', { max: 50 }) }}
              </p>
            </div>
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300" for="lastName">{{
              t$('userManagement.lastName')
            }}</label>
            <input
              type="text"
              id="lastName"
              :placeholder="t$('settings.form[\'lastname.placeholder\']')"
              class="h-11 w-full rounded-lg border px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 dark:text-white/90"
              :class="
                v$.userAccount.lastName.$invalid && v$.userAccount.lastName.$anyDirty
                  ? 'border-error-300 focus:border-error-300 focus:ring-error-500/10 dark:border-error-700'
                  : 'border-gray-300 focus:border-brand-300 focus:ring-brand-500/10 dark:border-gray-700'
              "
              v-model="v$.userAccount.lastName.$model"
            />
            <div v-if="v$.userAccount.lastName.$anyDirty && v$.userAccount.lastName.$invalid" class="mt-1.5">
              <p v-if="!v$.userAccount.lastName.maxLength" class="text-xs text-error-500">
                {{ t$('entity.validation.maxlength', { max: 50 }) }}
              </p>
            </div>
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300" for="email">{{
              t$('userManagement.email')
            }}</label>
            <input
              type="email"
              id="email"
              :placeholder="t$('global.form[\'email.placeholder\']')"
              class="h-11 w-full rounded-lg border px-4 text-sm text-gray-800 shadow-theme-xs placeholder:text-gray-400 focus:outline-hidden focus:ring-3 dark:text-white/90"
              :class="
                v$.userAccount.email.$invalid && v$.userAccount.email.$anyDirty
                  ? 'border-error-300 focus:border-error-300 focus:ring-error-500/10 dark:border-error-700'
                  : 'border-gray-300 focus:border-brand-300 focus:ring-brand-500/10 dark:border-gray-700'
              "
              v-model="v$.userAccount.email.$model"
            />
            <div v-if="v$.userAccount.email.$anyDirty && v$.userAccount.email.$invalid" class="mt-1.5 space-y-1">
              <p v-if="!v$.userAccount.email.required" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.required') }}
              </p>
              <p v-if="!v$.userAccount.email.email" class="text-xs text-error-500">{{ t$('global.messages.validate.email.invalid') }}</p>
              <p v-if="!v$.userAccount.email.minLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.minlength') }}
              </p>
              <p v-if="!v$.userAccount.email.maxLength" class="text-xs text-error-500">
                {{ t$('global.messages.validate.email.maxlength') }}
              </p>
            </div>
          </div>

          <div class="flex items-center gap-3">
            <input
              type="checkbox"
              id="activated"
              :disabled="userAccount.id === null"
              v-model="userAccount.activated"
              class="h-4 w-4 rounded border-gray-300 text-brand-500 focus:ring-brand-500 dark:border-gray-600"
            />
            <label for="activated" class="text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('userManagement.activated') }}</label>
          </div>

          <div v-if="languages && Object.keys(languages).length > 0">
            <label for="langKey" class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{
              t$('userManagement.langKey')
            }}</label>
            <select
              id="langKey"
              v-model="userAccount.langKey"
              class="h-11 w-full rounded-lg border border-gray-300 bg-transparent px-4 text-sm text-gray-800 shadow-theme-xs focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:text-white/90"
            >
              <option v-for="(language, key) in languages" :value="key" :key="key">{{ language.name }}</option>
            </select>
          </div>

          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700 dark:text-gray-300">{{ t$('userManagement.profiles') }}</label>
            <select
              multiple
              v-model="userAccount.authorities"
              class="w-full rounded-lg border border-gray-300 bg-transparent px-4 py-2.5 text-sm text-gray-800 shadow-theme-xs focus:border-brand-300 focus:outline-hidden focus:ring-3 focus:ring-brand-500/10 dark:border-gray-700 dark:text-white/90"
            >
              <option v-for="authority of authorities" :value="authority" :key="authority">{{ authority }}</option>
            </select>
          </div>
        </div>

        <div class="mt-6 flex items-center gap-3">
          <button
            type="button"
            @click="previousState()"
            class="inline-flex items-center gap-2 rounded-lg border border-gray-300 bg-white px-4 py-2.5 text-sm font-medium text-gray-700 shadow-theme-xs hover:bg-gray-50 dark:border-gray-700 dark:bg-gray-800 dark:text-gray-300 dark:hover:bg-gray-700"
          >
            {{ t$('entity.action.cancel') }}
          </button>
          <button
            type="submit"
            :disabled="v$.userAccount.$invalid || isSaving"
            class="inline-flex items-center gap-2 rounded-lg bg-brand-500 px-4 py-2.5 text-sm font-medium text-white shadow-theme-xs hover:bg-brand-600 disabled:opacity-50"
          >
            {{ t$('entity.action.save') }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script lang="ts" src="./user-management-edit.component.ts"></script>

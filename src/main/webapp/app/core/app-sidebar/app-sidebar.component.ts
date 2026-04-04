import { type Ref, computed, defineComponent, inject, ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';

import { useLoginModal } from '@/account/login-modal';
import type AccountService from '@/account/account.service';
import { useStore } from '@/store';

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'AppSidebar',
  setup() {
    const { showLogin } = useLoginModal();
    const accountService = inject<AccountService>('accountService');
    const router = useRouter();
    const store = useStore();
    const { authenticated, userIdentity } = storeToRefs(store);

    const hasAnyAuthorityValues: Ref<any> = ref({});

    const openAPIEnabled = computed(() => store.activeProfiles.indexOf('api-docs') > -1);
    const inProduction = computed(() => store.activeProfiles.indexOf('prod') > -1);

    const username = computed(() => userIdentity.value?.login ?? '');
    const userInitial = computed(() => username.value.charAt(0).toUpperCase() || '?');

    const logout = async () => {
      localStorage.removeItem('jhi-authenticationToken');
      sessionStorage.removeItem('jhi-authenticationToken');
      store.logout();
      if (router.currentRoute.value.path !== '/') {
        await router.push('/');
      }
    };

    const hasAnyAuthority = (authorities: any): boolean => {
      accountService?.hasAnyAuthorityAndCheckAuth(authorities).then(value => {
        if (hasAnyAuthorityValues.value[authorities] !== value) {
          hasAnyAuthorityValues.value = { ...hasAnyAuthorityValues.value, [authorities]: value };
        }
      });
      return hasAnyAuthorityValues.value[authorities] ?? false;
    };

    return {
      showLogin,
      logout,
      hasAnyAuthority,
      authenticated,
      username,
      userInitial,
      userIdentity,
      openAPIEnabled,
      inProduction,
      t$: useI18n().t,
    };
  },
});

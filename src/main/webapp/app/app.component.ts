import { computed, defineComponent, provide } from 'vue';
import { useI18n } from 'vue-i18n';
import { storeToRefs } from 'pinia';
import { useRoute } from 'vue-router';

import { useLoginModal } from '@/account/login-modal';
import LoginForm from '@/account/login-form/login-form.vue';
import Ribbon from '@/core/ribbon/ribbon.vue';
import JhiFooter from '@/core/jhi-footer/jhi-footer.vue';
import AppSidebar from '@/core/app-sidebar/AppSidebar.vue';
import { useAlertService } from '@/shared/alert/alert.service';
import '@/shared/config/dayjs';

/** Routes where the sidebar should be hidden (full-page auth flows). */
const AUTH_ROUTES = ['/login', '/register', '/account/activate', '/account/reset/request', '/account/reset/finish'];

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'App',
  components: {
    ribbon: Ribbon,
    'app-sidebar': AppSidebar,
    'login-form': LoginForm,
    'jhi-footer': JhiFooter,
  },
  setup() {
    provide('alertService', useAlertService());
    const { loginModalOpen } = storeToRefs(useLoginModal());
    const route = useRoute();

    const showSidebar = computed(() => !AUTH_ROUTES.includes(route.path));

    return {
      loginModalOpen,
      showSidebar,
      t$: useI18n().t,
    };
  },
});

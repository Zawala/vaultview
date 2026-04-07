import { computed, defineComponent, provide } from 'vue';
import { useI18n } from 'vue-i18n';
import { storeToRefs } from 'pinia';
import { useRoute } from 'vue-router';

import { useLoginModal } from '@/account/login-modal';
import LoginForm from '@/account/login-form/login-form.vue';
import Ribbon from '@/core/ribbon/ribbon.vue';
import AppSidebar from '@/core/app-sidebar/AppSidebar.vue';
import AppHeader from '@/core/app-header/AppHeader.vue';
import AppBackdrop from '@/core/backdrop/Backdrop.vue';
import { useAlertService } from '@/shared/alert/alert.service';
import { useSidebarProvider } from '@/composables/useSidebar';
import '@/shared/config/dayjs';

const AUTH_ROUTES = ['/login', '/register', '/account/activate', '/account/reset/request', '/account/reset/finish'];

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'App',
  components: {
    ribbon: Ribbon,
    'app-sidebar': AppSidebar,
    'app-header': AppHeader,
    'app-backdrop': AppBackdrop,
    'login-form': LoginForm,
  },
  setup() {
    provide('alertService', useAlertService());

    // Bootstrap the sidebar context so AppSidebar, AppHeader and Backdrop can inject it
    const { isExpanded, isHovered } = useSidebarProvider();

    const { loginModalOpen } = storeToRefs(useLoginModal());
    const route = useRoute();
    const showSidebar = computed(() => !AUTH_ROUTES.includes(route.path));

    return {
      loginModalOpen,
      showSidebar,
      isExpanded,
      isHovered,
      t$: useI18n().t,
    };
  },
});

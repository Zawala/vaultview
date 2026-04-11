import { computed, defineComponent, provide } from 'vue';
import { useI18n } from 'vue-i18n';
import { useRoute } from 'vue-router';

import { useLoginModal } from '@/account/login-modal';
import Ribbon from '@/core/ribbon/ribbon.vue';
import AppSidebar from '@/core/app-sidebar/AppSidebar.vue';
import AppHeader from '@/core/app-header/AppHeader.vue';
import AppBackdrop from '@/core/backdrop/Backdrop.vue';
import { useAlertService, useToasts } from '@/shared/alert/alert.service';
import { useSidebarProvider } from '@/composables/useSidebar';
import '@/shared/config/dayjs';

const AUTH_ROUTES = ['/login', '/register', '/account/activate', '/account/reset/request', '/account/reset/finish', '/forbidden'];

export default defineComponent({
  compatConfig: { MODE: 3 },
  name: 'App',
  components: {
    ribbon: Ribbon,
    'app-sidebar': AppSidebar,
    'app-header': AppHeader,
    'app-backdrop': AppBackdrop,
  },
  setup() {
    provide('alertService', useAlertService());

    // Bootstrap the sidebar context so AppSidebar, AppHeader and Backdrop can inject it
    const { isExpanded, isHovered } = useSidebarProvider();

    useLoginModal();
    const route = useRoute();
    const showSidebar = computed(() => !AUTH_ROUTES.includes(route.path));

    const { toasts } = useToasts();

    return {
      showSidebar,
      isExpanded,
      isHovered,
      toasts,
      t$: useI18n().t,
    };
  },
});

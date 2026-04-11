import { type Ref, ref } from 'vue';
import { type Composer, useI18n } from 'vue-i18n';

export interface Toast {
  id: number;
  message: string;
  variant: 'info' | 'success' | 'error';
  title: string;
}

const toasts: Ref<Toast[]> = ref([]);
let nextId = 0;

function addToast(toast: Omit<Toast, 'id'>) {
  const id = nextId++;
  toasts.value.push({ ...toast, id });
  setTimeout(() => {
    toasts.value = toasts.value.filter(t => t.id !== id);
  }, 5000);
}

export function useToasts() {
  return { toasts };
}

export const useAlertService = () => {
  const i18n = useI18n();
  return new AlertService({ i18n });
};

export default class AlertService {
  private i18n: Composer;

  constructor({ i18n }: { i18n: Composer }) {
    this.i18n = i18n;
  }

  showInfo(toastMessage: string) {
    addToast({ message: toastMessage, variant: 'info', title: 'Info' });
  }

  showSuccess(toastMessage: string) {
    addToast({ message: toastMessage, variant: 'success', title: 'Success' });
  }

  showError(toastMessage: string) {
    addToast({ message: toastMessage, variant: 'error', title: 'Error' });
  }

  showHttpError(httpErrorResponse: any) {
    let errorMessage: string | null = null;
    switch (httpErrorResponse.status) {
      case 0:
        errorMessage = this.i18n.t('error.server.not.reachable').toString();
        break;

      case 400: {
        const arr = Object.keys(httpErrorResponse.headers);
        let entityKey: string | null = null;
        for (const entry of arr) {
          if (entry.toLowerCase().endsWith('app-error')) {
            errorMessage = httpErrorResponse.headers[entry];
          } else if (entry.toLowerCase().endsWith('app-params')) {
            entityKey = httpErrorResponse.headers[entry];
          }
        }
        if (errorMessage && entityKey) {
          errorMessage = this.i18n.t(errorMessage, { entityName: this.i18n.t(`global.menu.entities.${entityKey}`) }).toString();
        } else if (!errorMessage) {
          errorMessage = this.i18n.t(httpErrorResponse.data.message).toString();
        }
        break;
      }

      case 404:
        errorMessage = this.i18n.t('error.http.404').toString();
        break;

      default:
        errorMessage = this.i18n.t(httpErrorResponse.data.message).toString();
    }
    this.showError(errorMessage);
  }
}

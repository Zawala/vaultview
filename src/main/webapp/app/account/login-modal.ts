import { ref } from 'vue';
import { defineStore } from 'pinia';
import router from '@/router';

export const useLoginModal = defineStore('login', () => {
  const loginModalOpen = ref(false);

  function showLogin() {
    router.push('/login');
  }

  function hideLogin() {
    loginModalOpen.value = false;
  }

  return {
    loginModalOpen,
    showLogin,
    hideLogin,
  };
});

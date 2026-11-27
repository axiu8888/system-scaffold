import { defineStore } from 'pinia'
import { ref } from 'vue'

export const usePermissionStore = defineStore('permission', () => {
  const routesAdded = ref(false)

  function setRoutesAdded(value: boolean) {
    routesAdded.value = value
  }

  function reset() {
    routesAdded.value = false
  }

  return {
    routesAdded,
    setRoutesAdded,
    reset,
  }
})

<template>
  <UserLayout v-if="isUser" />
  <Layout v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '../../store'
import Layout from './Layout.vue'
import UserLayout from './UserLayout.vue'

const userStore = useUserStore()
const isUser = computed(() => userStore.userInfo?.roleId === 2)
</script>

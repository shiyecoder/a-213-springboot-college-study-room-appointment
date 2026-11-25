<template>
  <AdminDashboard v-if="roleId === 1" />
  <StaffDashboard v-else-if="roleId === 3" />
  <UserDashboard v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '../../store'
import AdminDashboard from './AdminDashboard.vue'
import StaffDashboard from './StaffDashboard.vue'
import UserDashboard from './UserDashboard.vue'

const userStore = useUserStore()
const roleId = computed(() => userStore.userInfo?.roleId)
</script>

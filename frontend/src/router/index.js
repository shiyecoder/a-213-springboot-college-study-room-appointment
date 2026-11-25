import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/login/Register.vue'),
    meta: { title: '注册', noAuth: true }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('../views/login/ForgotPassword.vue'),
    meta: { title: '找回密码', noAuth: true }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/Dashboard.vue'),
        meta: { title: '系统首页' }
      },
      {
        path: 'user/list',
        name: 'UserList',
        component: () => import('../views/user/UserList.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'staff/list',
        name: 'StaffList',
        component: () => import('../views/staff/StaffList.vue'),
        meta: { title: '工作人员管理' }
      },
      {
        path: 'studyroom/list',
        name: 'StudyRoomList',
        component: () => import('../views/studyroom/StudyRoomList.vue'),
        meta: { title: '自习室管理' }
      },
      {
        path: 'seat/list',
        name: 'SeatList',
        component: () => import('../views/seat/SeatList.vue'),
        meta: { title: '座位管理' }
      },
      {
        path: 'reservation/list',
        name: 'ReservationList',
        component: () => import('../views/reservation/ReservationList.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'reservation/mine',
        name: 'MyReservation',
        component: () => import('../views/reservation/MyReservation.vue'),
        meta: { title: '我的预约' }
      },
      {
        path: 'checkin/list',
        name: 'CheckInList',
        component: () => import('../views/checkin/CheckInList.vue'),
        meta: { title: '签到管理' }
      },
      {
        path: 'announcement/list',
        name: 'AnnouncementList',
        component: () => import('../views/announcement/AnnouncementList.vue'),
        meta: { title: '公告管理' }
      },
      {
        path: 'message/list',
        name: 'MessageList',
        component: () => import('../views/message/MessageList.vue'),
        meta: { title: '留言管理' }
      },
      {
        path: 'complaint/list',
        name: 'ComplaintList',
        component: () => import('../views/complaint/ComplaintList.vue'),
        meta: { title: '投诉管理' }
      },
      {
        path: 'carousel/list',
        name: 'CarouselList',
        component: () => import('../views/carousel/CarouselList.vue'),
        meta: { title: '轮播图管理' }
      },
      {
        path: 'system/menu',
        name: 'MenuManage',
        component: () => import('../views/system/MenuManage.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'system/role',
        name: 'RoleManage',
        component: () => import('../views/system/RoleManage.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/profile/Profile.vue'),
        meta: { title: '个人信息' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 高校自习室预约管理系统` : '高校自习室预约管理系统'
  const userInfo = localStorage.getItem('userInfo')
  if (to.meta.noAuth) {
    next()
  } else if (!userInfo || userInfo === 'null') {
    next('/login')
  } else {
    next()
  }
})

export default router

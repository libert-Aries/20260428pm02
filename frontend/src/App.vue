<template>
  <div id="app">
    <el-container>
      <el-header class="header">
        <div class="logo">
          <el-icon size="24"><Food /></el-icon>
          <span class="logo-text">酒店点餐系统</span>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          mode="horizontal"
          router
          @select="handleMenuSelect"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/dishes">
            <el-icon><Menu /></el-icon>
            <span>菜品展示</span>
          </el-menu-item>
          <el-menu-item index="/tables">
            <el-icon><OfficeBuilding /></el-icon>
            <span>桌位预订</span>
          </el-menu-item>
          <el-menu-item index="/orders" v-if="userStore.isLoggedIn">
            <el-icon><Document /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
          <el-menu-item index="/reservations" v-if="userStore.isLoggedIn">
            <el-icon><Calendar /></el-icon>
            <span>我的预订</span>
          </el-menu-item>
          <el-sub-menu index="admin" v-if="userStore.isAdmin">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>管理后台</span>
            </template>
            <el-menu-item index="/admin/dishes">菜品管理</el-menu-item>
            <el-menu-item index="/admin/categories">分类管理</el-menu-item>
            <el-menu-item index="/admin/tables">桌位管理</el-menu-item>
            <el-menu-item index="/admin/orders">订单管理</el-menu-item>
            <el-menu-item index="/admin/reservations">预订管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
        <div class="user-section">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" icon="UserFilled" />
                <span class="username">{{ userStore.user?.realName || userStore.user?.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-badge :value="cartCount" class="cart-badge" @click="goToCart">
              <el-button circle type="primary" size="small">
                <el-icon><ShoppingCart /></el-icon>
              </el-button>
            </el-badge>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="goToLogin">登录</el-button>
            <el-button size="small" @click="goToRegister">注册</el-button>
          </template>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
      <el-footer class="footer">
        <p>&copy; 2024 酒店点餐系统 版权所有</p>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const activeMenu = computed(() => route.path)
const cartCount = computed(() => cartStore.totalCount)

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

const goToLogin = () => {
  router.push('/login')
}

const goToRegister = () => {
  router.push('/register')
}

const goToCart = () => {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  router.push('/cart')
}

userStore.initFromStorage()
</script>

<style lang="scss">
#app {
  min-height: 100vh;
}

.el-container {
  min-height: 100vh;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 1000;

  .logo {
    display: flex;
    align-items: center;
    margin-right: 40px;

    .logo-text {
      font-size: 20px;
      font-weight: bold;
      color: #409eff;
      margin-left: 10px;
    }
  }

  .nav-menu {
    flex: 1;
    border-bottom: none;
  }

  .user-section {
    display: flex;
    align-items: center;
    gap: 15px;

    .user-info {
      display: flex;
      align-items: center;
      cursor: pointer;

      .username {
        margin-left: 8px;
        color: #606266;
      }
    }

    .cart-badge {
      cursor: pointer;
    }
  }
}

.main {
  background-color: #f5f7fa;
  padding: 20px;
}

.footer {
  background-color: #303133;
  color: #909399;
  text-align: center;
  padding: 20px 0;

  p {
    margin: 0;
  }
}
</style>
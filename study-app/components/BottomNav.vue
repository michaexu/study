<template>
  <view class="bottom-nav">
    <view 
      v-for="(item, index) in navItems" 
      :key="index"
      class="nav-item"
      :class="['nav-item-' + item.id, { 'nav-item-active': currentTab === item.id }]"
      @click="handleNavClick(item)"
    >
      <view class="nav-icon">
        <text class="icon-text">{{ item.icon }}</text>
      </view>
      <text class="nav-label">{{ item.label }}</text>
    </view>
  </view>
</template>

<script>
export default {
  name: 'BottomNav',
  props: {
    currentTab: {
      type: String,
      default: 'home'
    }
  },
  data() {
    return {
      navItems: [
        {
          id: 'home',
          label: '小屋',
          icon: '🏠',
          path: '/pages/home/HomeView'
        },
        {
          id: 'explore',
          label: '发现',
          icon: '🔍',
          path: '/pages/explore/ExploreView'
        },
        {
          id: 'wishlist',
          label: '愿望',
          icon: '💝',
          path: '/pages/wish/WishListView'
        },
        {
          id: 'upload',
          label: '分享',
          icon: '➕',
          path: '/pages/upload/UploadView'
        },
        {
          id: 'profile',
          label: '我的',
          icon: '👤',
          path: '/pages/profile/ProfileView'
        }
      ]
    };
  },
  methods: {
    handleNavClick(item) {
      // 触发切换事件
      this.$emit('change', item.id);
      
      // 获取当前页面路径
      const pages = getCurrentPages();
      if (pages.length === 0) return;
      
      const currentPage = pages[pages.length - 1];
      const currentPath = '/' + currentPage.route;
      
      // 如果当前不在目标页面，则跳转
      if (currentPath !== item.path) {
        // 先尝试使用 switchTab（适用于 tabBar 页面）
        uni.switchTab({
          url: item.path,
          fail: () => {
            // 如果不是 tabBar 页面，使用 navigateTo
            uni.navigateTo({
              url: item.path,
              fail: () => {
                // 如果 navigateTo 失败，使用 reLaunch（会关闭所有页面）
                uni.reLaunch({
                  url: item.path,
                  fail: (err) => {
                    console.error('页面跳转失败:', err);
                    uni.showToast({
                      title: '页面跳转失败',
                      icon: 'none'
                    });
                  }
                });
              }
            });
          }
        });
      }
    }
  }
};
</script>

<style scoped lang="scss">
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  border-top: 4rpx solid #fef3c7;
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 16rpx 0;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  z-index: 100; /* 在登录弹窗下方，但在 HomeView 上方 */
  box-shadow: 0 -8rpx 32rpx rgba(0, 0, 0, 0.08);
}

.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transition: all 0.3s;
  padding: 8rpx 0;
  
  &:active {
    transform: scale(0.95);
  }
}

.nav-icon {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.icon-text {
  font-size: 48rpx;
  transition: all 0.3s;
}

.nav-label {
  font-size: 20rpx;
  font-weight: 700;
  color: #9ca3af;
  transition: all 0.3s;
}

.nav-item-active {
  .nav-icon {
    transform: scale(1.1);
  }
  
  .icon-text {
    filter: drop-shadow(0 2rpx 4rpx rgba(251, 146, 60, 0.3));
  }
  
  .nav-label {
    font-weight: 900;
  }
}

/* 为不同 tab 设置不同颜色 */
.nav-item-home.nav-item-active .nav-label {
  color: #60a5fa;
}

.nav-item-explore.nav-item-active .nav-label {
  color: #34d399;
}

.nav-item-wishlist.nav-item-active .nav-label {
  color: #a78bfa;
}

.nav-item-upload.nav-item-active .nav-label {
  color: #fb923c;
}

.nav-item-profile.nav-item-active .nav-label {
  color: #f472b6;
}
</style>


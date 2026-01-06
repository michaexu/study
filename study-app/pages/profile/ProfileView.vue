<template>
  <view class="profile-view">
    <!-- Profile Card -->
    <view class="profile-card">
      <view class="profile-bg"></view>
      <view class="profile-content">
        <view class="avatar-wrapper">
          <view class="avatar-container">
            <image 
              src="https://api.dicebear.com/7.x/adventurer/svg?seed=Lucky" 
              class="avatar-image"
              mode="aspectFill"
            />
          </view>
          <view class="energy-badge">
            <text class="energy-icon">⚡</text>
          </view>
        </view>
        <text class="profile-name">{{ userInfo.nickname || userInfo.nickName || userInfo.username || '我的小屋' }}</text>
        <view class="profile-tag">
          <text class="tag-text">{{ userInfo.grade || '三年级' }} · 优秀生</text>
        </view>
      </view>
    </view>

    <!-- Stats as Energy Balls -->
    <view class="stats-grid">
      <view class="stat-card stat-card-blue">
        <view class="stat-icon stat-icon-blue">
          <text class="icon-text">⚡</text>
        </view>
        <text class="stat-value">{{ formatPoints(userInfo.points || 0) }}</text>
        <text class="stat-label">学习能量点</text>
        <view class="stat-button" @click="handleCharge">
          <text class="button-text">去充电 ⚡</text>
        </view>
      </view>
    </view>

    <!-- Points Tasks Module -->
    <view class="points-tasks-card">
      <view class="points-tasks-header">
        <view class="points-tasks-title">
          <text class="points-tasks-icon">🎯</text>
          <text class="points-tasks-title-text">积分任务</text>
        </view>
      </view>
      
      <view class="points-tasks-content">
        <!-- 每日签到 -->
        <view class="task-item">
          <view class="task-item-left">
            <view class="task-icon task-icon-signin">
              <text class="task-icon-text">📅</text>
            </view>
            <view class="task-info">
              <text class="task-name">每日签到</text>
              <text class="task-desc" v-if="signInInfo.signedToday">今日已签到，明天再来吧~</text>
              <text class="task-desc" v-else>连续签到有额外奖励！</text>
            </view>
          </view>
          <view class="task-item-right">
            <view 
              class="task-button task-button-signin" 
              :class="{ 'task-button-disabled': signInInfo.signedToday }"
              @click="handleSignIn"
            >
              <text class="task-button-text">{{ signInInfo.signedToday ? '已签到' : '签到' }}</text>
            </view>
            <view class="task-reward" v-if="!signInInfo.signedToday && signInInfo.nextRewardPoints > 0">
              <text class="task-reward-text">+{{ signInInfo.nextRewardPoints }}</text>
            </view>
            <view class="task-reward" v-if="signInInfo.continuousDays > 0">
              <text class="task-reward-text">连续{{ signInInfo.continuousDays }}天</text>
            </view>
          </view>
        </view>

        <!-- 手机号维护 -->
        <view class="task-item">
          <view class="task-item-left">
            <view class="task-icon task-icon-phone">
              <text class="task-icon-text">📱</text>
            </view>
            <view class="task-info">
              <text class="task-name">绑定手机号</text>
              <text class="task-desc" v-if="userInfo.mobile">已绑定：{{ maskPhone(userInfo.mobile) }}</text>
              <text class="task-desc task-desc-highlight" v-else>绑定手机号即可获得200积分奖励！</text>
            </view>
          </view>
          <view class="task-item-right">
            <view 
              class="task-button task-button-phone" 
              :class="{ 'task-button-disabled': userInfo.mobile }"
              @click.stop="handleBindPhone"
            >
              <text class="task-button-text">{{ userInfo.mobile ? '已绑定' : '去绑定' }}</text>
            </view>
            <view class="task-reward task-reward-large" v-if="!userInfo.mobile">
              <text class="task-reward-text">+200积分</text>
            </view>
          </view>
        </view>

        <!-- 扫码进群 -->
        <view class="task-item">
          <view class="task-item-left">
            <view class="task-icon task-icon-group">
              <text class="task-icon-text">👥</text>
            </view>
            <view class="task-info">
              <text class="task-name">扫码进群</text>
              <text class="task-desc">及时了解最新资料和活动</text>
            </view>
          </view>
          <view class="task-item-right">
            <view class="task-button task-button-group" @click="handleScanGroup">
              <text class="task-button-text">扫码</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- Grid Menu -->
    <view class="menu-grid">
      <view 
        v-for="(item, index) in menuItems" 
        :key="index"
        class="menu-item"
        @click="handleMenuClick(item)"
      >
        <view class="menu-icon" :class="item.bgClass">
          <text class="menu-icon-text">{{ item.icon }}</text>
        </view>
        <view class="menu-content">
          <text class="menu-label">{{ item.label }}</text>
          <text class="menu-count">{{ item.count }} 项内容</text>
        </view>
      </view>
    </view>

    <!-- List Menu -->
    <view class="list-menu">
      <view 
        v-for="(item, index) in listMenuItems" 
        :key="index"
        class="list-item"
        :class="{ 'list-item-danger': item.danger }"
        @click="handleListClick(item)"
      >
        <view class="list-item-left">
          <view class="list-icon" :class="{ 'list-icon-danger': item.danger }">
            <text class="list-icon-text">{{ item.icon }}</text>
          </view>
          <text class="list-label" :class="{ 'list-label-danger': item.danger }">{{ item.label }}</text>
        </view>
        <text class="list-arrow" :class="{ 'list-arrow-danger': item.danger }">›</text>
      </view>
    </view>

    <!-- Footer -->
    <view class="footer-section">
      <view class="logout-button" @click="handleLogout">
        <text class="logout-text">退出小屋</text>
      </view>
      <view class="footer-info">
        <view class="footer-dot"></view>
        <text class="footer-text">小灯塔 v1.2.0 · 浙公网安备</text>
        <view class="footer-dot"></view>
      </view>
    </view>

    <!-- 底部导航栏 -->
    <BottomNav :currentTab="currentTab" @change="handleTabChange" />
  </view>
</template>

<script>
import BottomNav from '@/components/BottomNav.vue';

export default {
  name: 'ProfileView',
  components: {
    BottomNav
  },
  data() {
    return {
      currentTab: 'profile',
      userInfo: {},
      signInInfo: {
        signedToday: false,
        continuousDays: 0,
        nextRewardPoints: 5
      },
      menuItems: [
        { 
          icon: '📤', 
          label: '我的贡献', 
          count: 12, 
          bgClass: 'menu-icon-blue',
          key: 'contribution'
        },
        { 
          icon: '📥', 
          label: '我的下载', 
          count: 48, 
          bgClass: 'menu-icon-green',
          key: 'download'
        },
        { 
          icon: '❤️', 
          label: '我的收藏', 
          count: 25, 
          bgClass: 'menu-icon-red',
          key: 'favorite'
        },
        { 
          icon: '🏆', 
          label: '成就勋章', 
          count: 3, 
          bgClass: 'menu-icon-yellow',
          key: 'achievement'
        }
      ],
      listMenuItems: [
        { 
          icon: '📚', 
          label: '我的资源',
          key: 'myResources'
        },
        { 
          icon: '🛡️', 
          label: '安全中心',
          key: 'security'
        },
        { 
          icon: '⚙️', 
          label: '设置',
          key: 'settings'
        },
        { 
          icon: '🗑️', 
          label: '注销账户',
          key: 'deleteAccount',
          danger: true
        }
      ]
    };
  },
  onLoad() {
    // 获取用户信息
    const userInfo = uni.getStorageSync('userInfo');
    if (userInfo) {
      this.userInfo = userInfo;
    }
    // 加载用户信息（包括积分）
    this.loadUserInfo();
    // 加载签到信息
    this.loadSignInInfo();
    // 加载下载数量
    this.loadDownloadCount();
  },
  onShow() {
    // 每次显示页面时刷新下载数量
    this.loadDownloadCount();
  },
  methods: {
    handleCharge() {
      uni.showToast({
        title: '去充电',
        icon: 'none'
      });
    },
    handleMenuClick(item) {
      console.log('点击菜单:', item.key);
      if (item.key === 'download') {
        // 跳转到我的资源页面（我的下载和我的资源是同一个页面）
        uni.navigateTo({
          url: '/pages/profile/MyResourcesView'
        });
      } else {
        // 其他菜单项暂时显示提示
        uni.showToast({
          title: item.label,
          icon: 'none'
        });
      }
    },
    handleListClick(item) {
      console.log('点击列表项:', item.key);
      if (item.key === 'myResources') {
        // 跳转到我的资源页面
        uni.navigateTo({
          url: '/pages/profile/MyResourcesView'
        });
      } else if (item.key === 'deleteAccount') {
        // 注销账户
        this.handleDeleteAccount();
      } else {
        uni.showToast({
          title: item.label,
          icon: 'none'
        });
      }
    },
    handleLogout() {
      uni.showModal({
        title: '确认退出',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            // 清除登录信息
            uni.removeStorageSync('token');
            uni.removeStorageSync('userInfo');
            uni.removeStorageSync('accessToken');
            uni.removeStorageSync('refreshToken');
            uni.removeStorageSync('wxUserInfo');
            
            uni.showToast({
              title: '已退出登录',
              icon: 'success'
            });
            
            // 跳转到登录页
            setTimeout(() => {
              uni.reLaunch({
                url: '/pages/login/index'
              });
            }, 1000);
          }
        }
      });
    },
    // 注销账户
    async handleDeleteAccount() {
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showToast({
          title: '获取用户信息失败',
          icon: 'none'
        });
        return;
      }

      uni.showModal({
        title: '注销账户',
        content: '注销账户后，您的所有数据将被永久删除且无法恢复，包括积分、下载记录、收藏等。确定要注销吗？',
        confirmText: '确定注销',
        confirmColor: '#ef4444',
        cancelText: '取消',
        success: async (modalRes) => {
          if (modalRes.confirm) {
            // 二次确认
            uni.showModal({
              title: '最后确认',
              content: '请再次确认，注销后无法恢复！',
              confirmText: '确定注销',
              confirmColor: '#ef4444',
              cancelText: '取消',
              success: async (confirmRes) => {
                if (confirmRes.confirm) {
                  try {
                    uni.showLoading({
                      title: '注销中...',
                      mask: true
                    });

                    const request = require('@/utils/request').request;
                    const response = await request({
                      url: `/api/v1/users/${userInfo.userId}`,
                      method: 'DELETE'
                    });

                    uni.hideLoading();

                    if (response.code === '00000') {
                      // 清除所有本地数据
                      uni.removeStorageSync('token');
                      uni.removeStorageSync('userInfo');
                      uni.removeStorageSync('accessToken');
                      uni.removeStorageSync('refreshToken');
                      uni.removeStorageSync('wxUserInfo');
                      
                      uni.showToast({
                        title: '账户已注销',
                        icon: 'success',
                        duration: 2000
                      });

                      // 跳转到登录页
                      setTimeout(() => {
                        uni.reLaunch({
                          url: '/pages/login/index'
                        });
                      }, 2000);
                    } else {
                      uni.showToast({
                        title: response.msg || '注销失败，请重试',
                        icon: 'none',
                        duration: 2000
                      });
                    }
                  } catch (error) {
                    uni.hideLoading();
                    console.error('注销账户失败:', error);
                    
                    // 如果是权限错误，可能是接口不支持，尝试其他方式
                    if (error.data && (error.data.code === 'A0301' || error.data.code === 401)) {
                      uni.showModal({
                        title: '注销失败',
                        content: '当前账户不支持注销功能，如需注销请联系客服',
                        showCancel: false
                      });
                    } else {
                      uni.showToast({
                        title: error.data?.msg || error.message || '注销失败，请重试',
                        icon: 'none',
                        duration: 2000
                      });
                    }
                  }
                }
              }
            });
          }
        }
      });
    },
    handleTabChange(tabId) {
      this.currentTab = tabId;
      console.log('切换到:', tabId);
    },
    // 加载签到信息
    async loadSignInInfo() {
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        return;
      }

      try {
        const request = require('@/utils/request').request;
        const response = await request({
          url: '/api/v1/user-sign-ins/status',
          method: 'GET'
        });

        if (response.code === '00000' && response.data) {
          this.signInInfo = {
            signedToday: response.data.signedToday || false,
            continuousDays: response.data.continuousDays || 0,
            nextRewardPoints: response.data.nextRewardPoints || 5
          };
        }
      } catch (error) {
        console.error('加载签到信息失败:', error);
      }
    },
    // 执行签到
    async handleSignIn() {
      // 检查是否已签到
      if (this.signInInfo.signedToday) {
        uni.showToast({
          title: '今日已签到',
          icon: 'none'
        });
        return;
      }

      // 检查登录状态
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showModal({
          title: '未登录',
          content: '请先登录后再签到',
          showCancel: false,
          success: (res) => {
            if (res.confirm) {
              uni.reLaunch({
                url: '/pages/login/index'
              });
            }
          }
        });
        return;
      }

      try {
        uni.showLoading({ title: '签到中...', mask: true });
        const request = require('@/utils/request').request;
        const response = await request({
          url: '/api/v1/user-sign-ins',
          method: 'POST'
        });

        uni.hideLoading();

        if (response.code === '00000') {
          const rewardPoints = response.data?.pointsReward || this.signInInfo.nextRewardPoints;
          this.signInInfo.signedToday = true;
          this.signInInfo.continuousDays = response.data?.continuousDays || this.signInInfo.continuousDays + 1;
          
          uni.showToast({
            title: `签到成功！获得 ${rewardPoints} 积分`,
            icon: 'success',
            duration: 2000
          });

          // 刷新用户信息（积分）
          this.loadUserInfo();
        }
      } catch (error) {
        uni.hideLoading();
        console.error('签到失败:', error);
        uni.showToast({
          title: error.data?.msg || '签到失败，请重试',
          icon: 'none'
        });
      }
    },
    // 加载用户信息（包括积分）
    async loadUserInfo() {
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        return;
      }

      try {
        const request = require('@/utils/request').request;
        const response = await request({
          url: '/api/v1/users/me',
          method: 'GET'
        });

        if (response.code === '00000' && response.data) {
          const userData = response.data;
          const updatedUserInfo = {
            ...userInfo,
            ...userData,
            id: userData.userId,
            userId: userData.userId
          };
          uni.setStorageSync('userInfo', updatedUserInfo);
          this.userInfo = updatedUserInfo;
        }
      } catch (error) {
        console.error('加载用户信息失败:', error);
      }
    },
    // 格式化积分显示
    formatPoints(points) {
      if (points >= 1000) {
        return (points / 1000).toFixed(1) + 'K';
      }
      return points.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',');
    },
    // 加载下载数量
    async loadDownloadCount() {
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        return;
      }

      try {
        const request = require('@/utils/request').request;
        const response = await request({
          url: '/api/v1/user-purchase-history/list',
          method: 'GET',
          params: {
            purchaseType: 'resource' // 只获取资源类型的购买历史
          }
        });

        if (response.code === '00000' && response.data) {
          // 更新"我的下载"的数量
          const downloadItem = this.menuItems.find(item => item.key === 'download');
          if (downloadItem) {
            downloadItem.count = response.data.length;
          }
        }
      } catch (error) {
        console.error('加载下载数量失败:', error);
        // 静默失败，不影响页面显示
      }
    },
    // 手机号掩码显示
    maskPhone(phone) {
      if (!phone || phone.length < 11) {
        return phone;
      }
      return phone.substring(0, 3) + '****' + phone.substring(7);
    },
    // 绑定手机号
    async handleBindPhone() {
      console.log('[handleBindPhone] 点击绑定手机号');
      console.log('[handleBindPhone] userInfo.mobile:', this.userInfo.mobile);
      
      // 如果已绑定，提示
      if (this.userInfo.mobile) {
        console.log('[handleBindPhone] 手机号已绑定，返回');
        uni.showToast({
          title: '手机号已绑定',
          icon: 'none'
        });
        return;
      }

      // 检查登录状态
      const userInfo = uni.getStorageSync('userInfo');
      console.log('[handleBindPhone] 用户信息:', userInfo);
      if (!userInfo || !userInfo.userId) {
        console.log('[handleBindPhone] 用户未登录');
        uni.showModal({
          title: '未登录',
          content: '请先登录后再绑定手机号',
          showCancel: false,
          success: (res) => {
            if (res.confirm) {
              uni.reLaunch({
                url: '/pages/login/index'
              });
            }
          }
        });
        return;
      }

      console.log('[handleBindPhone] 准备弹出输入框');
      
      // 在微信小程序中，uni.showModal 的 editable 属性不支持
      // 直接跳转到输入页面
      console.log('[handleBindPhone] 跳转到绑定手机号页面');
      uni.navigateTo({
        url: '/pages/profile/BindPhoneView'
      });
    },
    // 扫码进群
    handleScanGroup() {
      // 显示二维码图片
      const qrCodeImage = '/static/images/fc84dcf695dafa38c1be8102a8854f37.jpg';
      
      // #ifdef MP-WEIXIN
      // 微信小程序中，使用预览图片功能
      uni.previewImage({
        urls: [qrCodeImage],
        current: qrCodeImage,
        success: () => {
          console.log('二维码图片预览成功');
        },
        fail: (err) => {
          console.error('预览图片失败:', err);
          // 如果预览失败，显示提示
          uni.showModal({
            title: '扫码进群',
            content: '请长按保存二维码图片，然后使用微信扫一扫功能扫描二维码加入群聊，及时了解最新资料和活动！',
            showCancel: false,
            confirmText: '知道了'
          });
        }
      });
      // #endif

      // #ifndef MP-WEIXIN
      // 非微信环境，显示二维码图片预览
      uni.previewImage({
        urls: [qrCodeImage],
        current: qrCodeImage,
        success: () => {
          console.log('二维码图片预览成功');
        },
        fail: (err) => {
          console.error('预览图片失败:', err);
          uni.showModal({
            title: '扫码进群',
            content: '请使用微信扫描二维码加入群聊，及时了解最新资料和活动！',
            showCancel: false,
            confirmText: '知道了'
          });
        }
      });
      // #endif
    }
  }
};
</script>

<style scoped lang="scss">
.profile-view {
  min-height: 100vh;
  padding: 40rpx;
  padding-bottom: 200rpx; /* 为底部导航留出空间 */
  background-color: #FFFDF0;
  background-image: 
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx),
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx);
  background-size: 60rpx 60rpx;
  background-position: 0 0, 30rpx 30rpx;
  display: flex;
  flex-direction: column;
  gap: 64rpx;
  animation: slideIn 0.5s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* Profile Card */
.profile-card {
  background-color: #fff;
  padding: 64rpx;
  border-radius: 90rpx;
  box-shadow: 0 32rpx 60rpx rgba(251, 146, 60, 0.2);
  border: 8rpx solid #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.profile-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 192rpx;
  background-color: rgba(254, 243, 199, 0.5);
  z-index: 0;
}

.profile-content {
  position: relative;
  z-index: 10;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 32rpx;
}

.avatar-container {
  width: 192rpx;
  height: 192rpx;
  border-radius: 70rpx;
  background-color: #fff;
  border: 8rpx solid #fff;
  box-shadow: 0 32rpx 60rpx rgba(0, 0, 0, 0.1);
  overflow: hidden;
  padding: 8rpx;
}

.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 60rpx;
}

.energy-badge {
  position: absolute;
  bottom: -16rpx;
  right: -16rpx;
  background-color: #facc15;
  color: #fff;
  padding: 16rpx;
  border-radius: 32rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 4rpx 8rpx rgba(0, 0, 0, 0.1);
}

.energy-icon {
  font-size: 32rpx;
}

.profile-name {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
  margin-bottom: 8rpx;
  display: block;
}

.profile-tag {
  background-color: #fef3c7;
  color: #d97706;
  font-size: 20rpx;
  font-weight: 900;
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  border: 2rpx solid #fde68a;
  display: inline-block;
}

.tag-text {
  font-size: 20rpx;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 48rpx;
  padding: 0 16rpx;
}

.stat-card {
  background-color: #fff;
  padding: 48rpx;
  border-radius: 80rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 16rpx 32rpx rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.stat-card-blue {
  box-shadow: 0 16rpx 32rpx rgba(59, 130, 246, 0.2);
}


.stat-icon {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon-blue {
  background-color: #dbeafe;
}

.icon-text {
  font-size: 48rpx;
}

.stat-value {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
}

.stat-label {
  font-size: 20rpx;
  font-weight: 900;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 4rpx;
}

.stat-button {
  margin-top: 16rpx;
  background-color: #3b82f6;
  color: #fff;
  padding: 12rpx 32rpx;
  border-radius: 40rpx;
  font-size: 20rpx;
  font-weight: 900;
  border-bottom: 4rpx solid #2563eb;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
    border-bottom-width: 2rpx;
  }
}

.button-text {
  font-size: 20rpx;
}


/* Menu Grid */
.menu-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 32rpx;
}

.menu-item {
  background-color: #fff;
  padding: 48rpx;
  border-radius: 70rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  transition: all 0.2s;
  text-align: left;
  
  &:active {
    border-color: #fef3c7;
    transform: scale(0.98);
  }
}

.menu-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.menu-icon-blue {
  background-color: #dbeafe;
}

.menu-icon-green {
  background-color: #dcfce7;
}

.menu-icon-red {
  background-color: #fee2e2;
}

.menu-icon-yellow {
  background-color: #fef3c7;
}

.menu-icon-text {
  font-size: 40rpx;
}

.menu-content {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.menu-label {
  font-size: 28rpx;
  font-weight: 900;
  color: #374151;
  display: block;
}

.menu-count {
  font-size: 20rpx;
  font-weight: 700;
  color: #9ca3af;
  display: block;
}

/* List Menu */
.list-menu {
  background-color: #fff;
  border-radius: 80rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  overflow: hidden;
  padding: 16rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.list-item {
  width: 100%;
  padding: 40rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-radius: 60rpx;
  transition: all 0.2s;
  
  &:active {
    background-color: #f9fafb;
  }
}

.list-item-left {
  display: flex;
  align-items: center;
  gap: 32rpx;
}

.list-icon {
  width: 80rpx;
  height: 80rpx;
  background-color: #f3f4f6;
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.list-item:active .list-icon {
  transform: scale(1.1);
}

.list-icon-text {
  font-size: 40rpx;
}

.list-label {
  font-size: 28rpx;
  font-weight: 900;
  color: #374151;
}

.list-arrow {
  font-size: 48rpx;
  color: #e5e7eb;
  font-weight: 300;
}

.list-item-danger {
  .list-label-danger {
    color: #ef4444;
  }
  
  .list-icon-danger {
    background-color: #fee2e2;
  }
  
  .list-arrow-danger {
    color: #fca5a5;
  }
  
  &:active {
    background-color: #fef2f2;
  }
}

/* Footer */
.footer-section {
  text-align: center;
  padding: 48rpx 0 96rpx;
}

.logout-button {
  margin-bottom: 48rpx;
}

.logout-text {
  font-size: 28rpx;
  font-weight: 900;
  color: #fca5a5;
  transition: all 0.2s;
  
  &:active {
    color: #ef4444;
  }
}

.footer-info {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.footer-dot {
  width: 8rpx;
  height: 8rpx;
  background-color: #e5e7eb;
  border-radius: 50%;
}

.footer-text {
  font-size: 20rpx;
  font-weight: 900;
  color: #e5e7eb;
  text-transform: uppercase;
  letter-spacing: 4rpx;
}

/* Points Tasks Card */
.points-tasks-card {
  background-color: #fff;
  padding: 48rpx;
  border-radius: 80rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 16rpx 32rpx rgba(251, 146, 60, 0.15);
}

.points-tasks-header {
  margin-bottom: 32rpx;
}

.points-tasks-title {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.points-tasks-icon {
  font-size: 40rpx;
}

.points-tasks-title-text {
  font-size: 32rpx;
  font-weight: 900;
  color: #1f2937;
}

.points-tasks-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  background-color: #f9fafb;
  border-radius: 60rpx;
  transition: all 0.2s;
  
  &:active {
    background-color: #f3f4f6;
  }
}

.task-item-left {
  display: flex;
  align-items: center;
  gap: 24rpx;
  flex: 1;
}

.task-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 32rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.task-icon-signin {
  background-color: #fef3c7;
}

.task-icon-phone {
  background-color: #dbeafe;
}

.task-icon-group {
  background-color: #dcfce7;
}

.task-icon-text {
  font-size: 40rpx;
}

.task-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  flex: 1;
}

.task-name {
  font-size: 28rpx;
  font-weight: 900;
  color: #1f2937;
}

.task-desc {
  font-size: 22rpx;
  color: #6b7280;
  line-height: 1.4;
}

.task-desc-highlight {
  color: #f59e0b;
  font-weight: 700;
}

.task-item-right {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex-shrink: 0;
}

.task-button {
  padding: 16rpx 32rpx;
  border-radius: 40rpx;
  font-size: 24rpx;
  font-weight: 900;
  transition: all 0.2s;
  border-bottom: 3rpx solid;
  
  &:active {
    transform: scale(0.95);
  }
}

.task-button-signin {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: #fff;
  border-bottom-color: #b45309;
  box-shadow: 0 4rpx 8rpx rgba(245, 158, 11, 0.3);
}

.task-button-phone {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  border-bottom-color: #1e40af;
  box-shadow: 0 4rpx 8rpx rgba(59, 130, 246, 0.3);
}

.task-button-group {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: #fff;
  border-bottom-color: #047857;
  box-shadow: 0 4rpx 8rpx rgba(16, 185, 129, 0.3);
}

.task-button-disabled {
  background: #e5e7eb;
  color: #9ca3af;
  border-bottom-color: #d1d5db;
  box-shadow: none;
  
  &:active {
    transform: none;
  }
}

.task-button-text {
  font-size: 24rpx;
}

.task-reward {
  padding: 8rpx 16rpx;
  background-color: #fef3c7;
  border-radius: 32rpx;
  border: 2rpx solid #fde68a;
}

.task-reward-large {
  background-color: #fee2e2;
  border-color: #fecaca;
}

.task-reward-text {
  font-size: 20rpx;
  font-weight: 900;
  color: #d97706;
}

.task-reward-large .task-reward-text {
  color: #ef4444;
  font-size: 22rpx;
}
</style>


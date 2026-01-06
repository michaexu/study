<template>
  <view class="login-page">
    <!-- HomeView 作为背景层（始终显示） -->
    <view class="home-background" :class="showLoginPopup ? 'login-active' : ''">
      <HomeView ref="homeViewRef" :is-background="true" @selectResource="handleResourceSelect" />
    </view>
    
    <!-- 底部导航栏（始终显示） -->
    <BottomNav 
      :currentTab="currentTab" 
      @change="handleTabChange"
    />
    
    <!-- WeChat Login Modal 悬浮层 -->
    <view v-if="showLoginPopup" class="login-overlay" @click="handleCloseLogin">
      <view class="login-modal" @click.stop>
        <!-- 关闭按钮 -->
        <view class="close-btn" @click="handleCloseLogin">
          <text class="close-icon">✕</text>
        </view>
        <view class="login-content">
          <!-- Logo Icon -->
          <view class="logo-container">
            <image 
              src="@/static/images/logo_lt1.png" 
              class="logo-image"
              mode="aspectFit"
            />
          </view>
          
          <!-- Welcome Text -->
          <text class="welcome-title">欢迎登岛! 🏝️</text>
          <view class="welcome-subtitle">
            <text>开启你的灯塔成长之旅</text>
            <text>与百万同学共享知识</text>
          </view>
          
          <!-- Login Buttons -->
          <view class="button-group">
            <button 
              class="wechat-login-btn"
              @click="handleWechatLogin"
            >
              <text class="wechat-icon">💬</text>
              <text class="btn-text">微信一键授权登录</text>
            </button>
            
            <button 
              class="guest-btn"
              @click="handleGuestLogin"
            >
              <text class="guest-text">先在岸边看看 (随便逛逛)</text>
            </button>
          </view>
        </view>
        
        <!-- Footer Links -->
        <view class="footer-links">
          <text class="link-text" @click="handlePrivacy">隐私保护</text>
          <text class="link-text" @click="handleAgreement">用户协议</text>
        </view>
      </view>
    </view>

    <!-- Education Level Selection Modal 学段选择弹窗 -->
    <view v-if="showEducationLevelPopup" :key="'education-level-' + showEducationLevelPopup" class="login-overlay education-level-overlay" @click.stop>
      <view class="login-modal education-level-modal" @click.stop>
        <view class="login-content">
          <!-- Logo Icon -->
          <view class="logo-container">
            <image 
              src="@/static/images/logo_lt1.png" 
              class="logo-image"
              mode="aspectFit"
            />
          </view>
          
          <!-- Title -->
          <text class="welcome-title">选择你的学段 🎓</text>
          <view class="welcome-subtitle">
            <text>帮助我们为你推荐更精准的学习资料</text>
          </view>
          
          <!-- Education Level Options -->
          <view class="education-level-options">
            <view 
              v-for="(level, index) in EDUCATION_LEVELS" 
              :key="index"
              class="education-level-btn"
              :class="{ 'education-level-btn-active': selectedEducationLevel === level }"
              @click="selectEducationLevel(level)"
            >
              <text class="education-level-icon">{{ getEducationLevelIcon(level) }}</text>
              <text class="education-level-text">{{ level }}</text>
            </view>
          </view>
          
          <!-- Confirm Button -->
          <view class="button-group" style="margin-top: 64rpx;">
            <button 
              class="wechat-login-btn"
              :disabled="!selectedEducationLevel"
              :class="{ 'btn-disabled': !selectedEducationLevel }"
              @click="confirmEducationLevel"
            >
              <text class="btn-text">确认选择</text>
            </button>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import HomeView from '@/pages/home/HomeView.vue';
import BottomNav from '@/components/BottomNav.vue';
import { request } from '@/utils/request.js';
import { EDUCATION_LEVELS } from '@/utils/constants.js';

export default {
  components: {
    HomeView,
    BottomNav
  },
  data() {
    return {
      showLoginPopup: true,
      showEducationLevelPopup: false,
      isLoading: false,
      isLoginProcessing: false,
      currentTab: 'home',
      EDUCATION_LEVELS,
      selectedEducationLevel: null,
      educationLevelPendingDisplay: false
    };
  },
  onLoad() {
    this.checkLoginStatus();
  },
  onShow() {
    // 如果正在处理登录，不执行后续逻辑
    if (this.isLoading || this.isLoginProcessing) {
      console.log('[年级选择] onShow 跳过：正在处理登录');
      return;
    }
    
    // 如果已经有弹窗显示，不执行后续逻辑
    if (this.showLoginPopup || this.showEducationLevelPopup) {
      console.log('[年级选择] onShow 跳过：已有弹窗显示');
      return;
    }

    const token = uni.getStorageSync('token');
    const userInfo = uni.getStorageSync('userInfo');

    if (token && userInfo) {
      const hasEducationLevel = userInfo.educationLevel && 
                                userInfo.educationLevel !== '' && 
                                userInfo.educationLevel !== null && 
                                userInfo.educationLevel !== undefined;
      
      if (hasEducationLevel) {
        this.showLoginPopup = false;
        this.showEducationLevelPopup = false;
        this.educationLevelPendingDisplay = false;
      } else {
        // 用户已登录但没有学段信息，显示年级选择弹窗
        console.log('[年级选择] onShow 显示弹窗');
        this.showLoginPopup = false;
        this.showEducationLevelPopup = true;
        this.educationLevelPendingDisplay = false;
        this.$forceUpdate();
      }
    } else {
      setTimeout(() => {
        if (!this.showLoginPopup && !this.isLoginProcessing && !this.educationLevelPendingDisplay) {
          this.showLoginPopup = true;
          this.$forceUpdate();
        }
      }, 300);
    }
  },
  methods: {
    checkLoginStatus() {
      const token = uni.getStorageSync('token');
      const userInfo = uni.getStorageSync('userInfo');

      if (token && userInfo) {
        const hasEducationLevel = userInfo.educationLevel;
        if (!hasEducationLevel) {
          this.showLoginPopup = false;
          setTimeout(() => {
            this.showEducationLevelPopup = true;
          }, 300);
        } else {
          this.showLoginPopup = false;
        }
      } else {
        setTimeout(() => {
          this.showLoginPopup = true;
        }, 300);
      }
    },

    /**
     * 微信登录按钮点击
     * 注意：由于微信隐私策略调整，wx.getUserProfile 已无法获取真实用户信息
     * 改为先登录，登录后让用户在个人中心完善资料
     */
    handleWechatLogin() {
      if (this.isLoading) return;

      // #ifdef MP-WEIXIN
      // 直接使用 code 登录，不再尝试获取用户信息
      // 用户信息可以在登录后通过个人中心页面完善
      wx.login({
        success: (loginRes) => {
          if (loginRes.code) {
            this.doLogin(loginRes.code);
          } else {
            uni.showToast({ title: '获取登录凭证失败', icon: 'none' });
          }
        },
        fail: (err) => {
          console.error('❌ wx.login 失败:', err);
          uni.showToast({ title: '登录失败，请重试', icon: 'none' });
        }
      });
      // #endif

      // #ifndef MP-WEIXIN
      uni.showToast({ title: '请在微信小程序中使用', icon: 'none' });
      // #endif
    },

    async doLogin(code) {
      this.isLoading = true;
      uni.showLoading({ title: '登录中...', mask: true });

      try {
        // 登录接口只接受 code 参数
        const loginResponse = await request({
          url: '/api/v1/auth/wx/miniapp/code-login',
          method: 'POST',
          data: { code }
        });

        if (loginResponse.code === '00000' && loginResponse.data) {
          // 同时保存 token 和 accessToken，确保 request.js 能正确读取
          uni.setStorageSync('token', loginResponse.data.accessToken);
          uni.setStorageSync('accessToken', loginResponse.data.accessToken);
          uni.setStorageSync('refreshToken', loginResponse.data.refreshToken);

          const userInfo = await this.getUserInfo(loginResponse.data.accessToken);
          
          uni.hideLoading();
          this.isLoading = false;

          // 检查用户是否有学段信息（educationLevel）
          // educationLevel 可能为 null、undefined、空字符串等
          const hasEducationLevel = userInfo?.educationLevel && 
                                    userInfo.educationLevel !== '' && 
                                    userInfo.educationLevel !== null && 
                                    userInfo.educationLevel !== undefined;
          
          console.log('[年级选择] educationLevel:', userInfo?.educationLevel, 'hasEducationLevel:', hasEducationLevel);
          
          if (!hasEducationLevel) {
            console.log('[年级选择] 需要显示弹窗');
            // 先关闭登录弹窗
            this.showLoginPopup = false;
            this.isLoginProcessing = false;
            this.educationLevelPendingDisplay = false;
            
            // 使用 nextTick 确保 DOM 更新
            this.$nextTick(() => {
              this.showEducationLevelPopup = true;
              console.log('[年级选择] showEducationLevelPopup =', this.showEducationLevelPopup);
              this.$forceUpdate();
            });
          } else {
            this.showLoginPopup = false;
            this.showEducationLevelPopup = false;
            this.educationLevelPendingDisplay = false;
            this.$forceUpdate();
            
            // 如果用户昵称是"微信用户"，提示用户去个人中心完善资料
            if (userInfo && userInfo.nickname === '微信用户') {
              uni.showModal({
                title: '完善资料',
                content: '登录成功！为了更好的体验，建议前往个人中心完善您的昵称和头像。',
                showCancel: true,
                cancelText: '稍后',
                confirmText: '去完善',
                success: (res) => {
                  if (res.confirm) {
                    // 跳转到个人中心
                    uni.switchTab({
                      url: '/pages/profile/ProfileView'
                    });
                  }
                }
              });
            } else {
              uni.showToast({ title: '登录成功', icon: 'success' });
            }
            
            this.isLoginProcessing = false;
          }
        } else {
          throw new Error(loginResponse.msg || '登录失败');
        }
      } catch (error) {
        console.error('登录失败:', error);
        uni.hideLoading();
        this.isLoading = false;
        this.isLoginProcessing = false;
        uni.showToast({ title: error.msg || error.message || '登录失败', icon: 'none' });
      }
    },

    async saveWechatUserInfo(wxUserInfo) {
      try {
        uni.setStorageSync('wxUserInfo', wxUserInfo);
        const currentUserInfo = uni.getStorageSync('userInfo');
        if (!currentUserInfo || !currentUserInfo.userId) return;

        let gender = 0;
        if (wxUserInfo.gender === 1) gender = 1;
        else if (wxUserInfo.gender === 2) gender = 2;

        const updateResponse = await request({
          url: '/api/v1/users/profile',
          method: 'PUT',
          data: {
            nickname: wxUserInfo.nickName,
            avatar: wxUserInfo.avatarUrl,
            gender
          }
        });

        if (updateResponse.code === '00000') {
          const updatedUserInfo = { ...currentUserInfo, nickname: wxUserInfo.nickName, avatar: wxUserInfo.avatarUrl, gender };
          uni.setStorageSync('userInfo', updatedUserInfo);
        }
      } catch (error) {
        console.error('保存微信用户信息失败:', error);
      }
    },

    async getUserInfo(accessToken) {
      try {
        const userResponse = await request({
          url: '/api/v1/users/me',
          method: 'GET'
        });

        if (userResponse.code === '00000' && userResponse.data) {
          const userData = userResponse.data;
          const userInfo = {
            id: userData.userId,
            userId: userData.userId,
            username: userData.username,
            nickname: userData.nickname || userData.username,
            avatar: userData.avatar,
            roles: userData.roles || [],
            permissions: userData.perms || [],
            educationLevel: userData.educationLevel || null
          };
          uni.setStorageSync('userInfo', userInfo);
          return userInfo;
        } else {
          return null;
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        const basicUserInfo = { username: '微信用户', nickname: '微信用户', educationLevel: null };
        uni.setStorageSync('userInfo', basicUserInfo);
        return basicUserInfo;
      }
    },

    handleCloseLogin() {
      this.showLoginPopup = false;
    },

    handleGuestLogin() {
      this.showLoginPopup = false;
    },

    handleResourceSelect(resource) {
      uni.showToast({ title: '查看详情', icon: 'none' });
    },

    handleTabChange(tabId) {
      this.currentTab = tabId;
    },

    handlePrivacy() {
      uni.showToast({ title: '隐私保护', icon: 'none' });
    },

    handleAgreement() {
      uni.showToast({ title: '用户协议', icon: 'none' });
    },

    getEducationLevelIcon(level) {
      const icons = { '小学': '📚', '初中': '🎒', '高中': '🎓' };
      return icons[level] || '📖';
    },

    selectEducationLevel(level) {
      this.selectedEducationLevel = level;
    },

    async confirmEducationLevel() {
      if (!this.selectedEducationLevel) {
        uni.showToast({ title: '请选择学段', icon: 'none' });
        return;
      }

      try {
        const userInfo = uni.getStorageSync('userInfo') || {};
        userInfo.educationLevel = this.selectedEducationLevel;
        uni.setStorageSync('userInfo', userInfo);

        await request({
          url: '/api/v1/users/profile',
          method: 'PUT',
          data: { educationLevel: this.selectedEducationLevel }
        });

        this.showEducationLevelPopup = false;
        this.showLoginPopup = false;
        this.educationLevelPendingDisplay = false;
        this.$forceUpdate();

        this.$nextTick(() => {
          if (this.$refs.homeViewRef) {
            if (this.$refs.homeViewRef.loadUserEducationLevel) this.$refs.homeViewRef.loadUserEducationLevel();
            if (this.$refs.homeViewRef.loadResources) this.$refs.homeViewRef.loadResources();
          }
        });

        setTimeout(() => {
          uni.showToast({ title: '登录成功', icon: 'success' });
        }, 200);
      } catch (error) {
        console.error('确认学段选择失败:', error);
        uni.showToast({ title: '保存失败，请重试', icon: 'none' });
      }
    }
  }
};
</script>

<style scoped lang="scss">
.login-page {
  width: 100%;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  padding-bottom: 140rpx;
}

.home-background {
  width: 100%;
  min-height: 100vh;
  position: relative;
  z-index: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 140rpx;
  
  &.login-active {
    overflow: hidden;
    pointer-events: none;
  }
}

.login-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(10rpx);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding-bottom: 140rpx;
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.login-modal {
  max-width: 860rpx;
  width: calc(100% - 40rpx);
  margin: 0 auto;
  background-color: #fff;
  border-radius: 60rpx 60rpx 0 0;
  padding: 60rpx 40rpx;
  box-shadow: 0 -20rpx 60rpx rgba(0, 0, 0, 0.15);
  animation: slideUp 0.5s ease-out;
  position: relative;
  box-sizing: border-box;
  
  // 适配小屏幕
  @media screen and (max-width: 375px) {
    padding: 50rpx 30rpx;
    border-radius: 50rpx 50rpx 0 0;
  }
}

.close-btn {
  position: absolute;
  top: 30rpx;
  right: 30rpx;
  width: 56rpx;
  height: 56rpx;
  background-color: rgba(0, 0, 0, 0.05);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  transition: all 0.2s;
  
  &:active {
    background-color: rgba(0, 0, 0, 0.1);
    transform: scale(0.95);
  }
}

.close-icon {
  font-size: 32rpx;
  color: #666;
  font-weight: 300;
}

@keyframes slideUp {
  from { transform: translateY(100%); }
  to { transform: translateY(0); }
}

.login-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.logo-container {
  width: 160rpx;
  height: 160rpx;
  background: linear-gradient(135deg, #fb923c 0%, #f97316 100%);
  border-radius: 50rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 48rpx;
  box-shadow: 0 20rpx 40rpx rgba(251, 146, 60, 0.25);
  transform: rotate(6deg);
  transition: all 0.3s;
  
  &:active {
    transform: rotate(6deg) scale(0.95);
  }
}

.logo-image {
  width: 100rpx;
  height: 100rpx;
  object-fit: contain;
}

.welcome-title {
  font-size: 44rpx;
  font-weight: 900;
  color: #1f2937;
  display: block;
  margin-bottom: 20rpx;
  line-height: 1.3;
}

.welcome-subtitle {
  font-size: 26rpx;
  color: #6b7280;
  font-weight: 500;
  margin-top: 16rpx;
  padding: 0 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
  line-height: 1.6;
  
  text { 
    display: block;
    word-break: break-word;
  }
}

.button-group {
  margin-top: 64rpx;
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.wechat-login-btn {
  width: 100%;
  background: linear-gradient(135deg, #07C160 0%, #059669 100%);
  color: #fff;
  padding: 32rpx 0;
  border-radius: 50rpx;
  font-size: 32rpx;
  font-weight: 700;
  box-shadow: 0 16rpx 32rpx rgba(7, 193, 96, 0.25);
  border: none;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: -100%;
    width: 100%;
    height: 100%;
    background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
    transition: left 0.5s;
  }
  
  &:active {
    transform: scale(0.98);
    box-shadow: 0 8rpx 16rpx rgba(7, 193, 96, 0.2);
    
    &::before {
      left: 100%;
    }
  }
}

.wechat-icon { 
  font-size: 40rpx;
  line-height: 1;
}

.btn-text { 
  font-size: 32rpx; 
  font-weight: 700; 
  color: #fff;
  letter-spacing: 1rpx;
}

.guest-btn {
  width: 100%;
  padding: 24rpx 0;
  background-color: transparent;
  border: none;
  color: #9ca3af;
  font-size: 26rpx;
  font-weight: 500;
  transition: all 0.2s;
  
  &:active { 
    opacity: 0.7;
    transform: scale(0.98);
  }
}

.guest-text { 
  font-size: 26rpx; 
  font-weight: 500; 
  color: #9ca3af;
}

.footer-links {
  margin-top: 60rpx;
  padding-top: 40rpx;
  border-top: 1rpx solid #f3f4f6;
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  gap: 40rpx;
  flex-wrap: wrap;
}

.link-text {
  font-size: 22rpx;
  font-weight: 500;
  color: #9ca3af;
  letter-spacing: 2rpx;
  transition: color 0.2s;
  
  &:active { 
    color: #6b7280;
  }
}

.education-level-overlay { z-index: 1001 !important; }
.education-level-modal { animation: slideUp 0.5s ease-out; }

.education-level-options {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-top: 40rpx;
}

.education-level-btn {
  width: 100%;
  padding: 40rpx 32rpx;
  background-color: #f9fafb;
  border-radius: 28rpx;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  border: 3rpx solid transparent;
  transition: all 0.3s;
  box-sizing: border-box;
  
  &:active { 
    transform: scale(0.98);
  }
}

.education-level-btn-active {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-color: #fb923c;
  box-shadow: 0 8rpx 20rpx rgba(251, 146, 60, 0.15);
  transform: translateY(-2rpx);
}

.education-level-icon { 
  font-size: 56rpx;
  line-height: 1;
}

.education-level-text { 
  font-size: 36rpx; 
  font-weight: 700; 
  color: #1f2937;
}

.btn-disabled {
  opacity: 0.5;
  background-color: #9ca3af !important;
  border-bottom-color: #6b7280 !important;
  
  &:active { transform: none !important; }
}
</style>
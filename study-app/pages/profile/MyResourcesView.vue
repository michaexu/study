<template>
  <view class="my-resources-view">
    <!-- Header -->
    <view class="header-section">
      <view class="header-title-wrapper">
        <view class="back-button" @click="handleBack">
          <text class="back-icon">←</text>
        </view>
        <text class="header-title">我的资源</text>
      </view>
      <text class="header-subtitle">共 {{ resources.length }} 个资源</text>
    </view>

    <!-- Loading State -->
    <view v-if="loading" class="loading-wrapper">
      <text class="loading-text">加载中...</text>
    </view>

    <!-- Empty State -->
    <view v-else-if="resources.length === 0" class="empty-state">
      <text class="empty-icon">📦</text>
      <text class="empty-title">还没有购买任何资源</text>
      <text class="empty-desc">快去首页逛逛，发现更多优质资源吧~</text>
      <view class="empty-button" @click="goToHome">
        <text class="empty-button-text">去逛逛</text>
      </view>
    </view>

    <!-- Resources List -->
    <view v-else class="resources-list">
      <view 
        v-for="item in resources" 
        :key="item.id"
        class="resource-item"
        @click="handleResourceClick(item)"
      >
        <view class="resource-content">
          <view class="resource-header">
            <text class="resource-title">{{ item.title }}</text>
            <view class="resource-badge" v-if="item.purchaseType === 'banner'">
              <text class="badge-text">横幅</text>
            </view>
          </view>
          <view class="resource-info">
            <view class="info-item">
              <text class="info-label">扣除积分：</text>
              <text class="info-value points-deducted">-{{ item.pointsDeducted }} ⚡</text>
            </view>
            <view class="info-item">
              <text class="info-label">购买时间：</text>
              <text class="info-value">{{ formatDate(item.createTime) }}</text>
            </view>
          </view>
          <view class="resource-footer">
            <view class="resource-type">
              <text class="type-icon">{{ item.baiduExtractCode ? '🔗' : '📥' }}</text>
              <text class="type-text">{{ item.baiduExtractCode ? '百度网盘资源' : '直接下载资源' }}</text>
            </view>
            <text class="resource-arrow">›</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 百度网盘信息弹窗 -->
    <view v-if="showBaiduInfoModal" class="modal-overlay" @click="closeBaiduInfoModal">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">资源信息</text>
          <view class="modal-close" @click="closeBaiduInfoModal">✕</view>
        </view>
        <view class="modal-body">
          <view v-if="selectedResource" class="baidu-info">
            <view class="info-item">
              <text class="info-label">资源名称：</text>
              <text class="info-value">{{ selectedResource.title }}</text>
            </view>
            <view class="divider"></view>
            <!-- 百度网盘资源 -->
            <template v-if="selectedResource.baiduExtractCode">
              <view class="baidu-link-section">
                <view class="link-header">
                  <text class="link-label">百度网盘链接</text>
                  <view class="copy-button" @click="copyBaiduLink">
                    <text class="copy-icon">📋</text>
                    <text class="copy-text">复制</text>
                  </view>
                </view>
                <view class="link-content">{{ selectedResource.baiduShareUrl }}</view>
              </view>
              <view class="baidu-code-section">
                <view class="code-header">
                  <text class="code-label">提取码</text>
                  <view class="copy-button" @click="copyExtractCode">
                    <text class="copy-icon">📋</text>
                    <text class="copy-text">复制</text>
                  </view>
                </view>
                <view class="code-content">{{ selectedResource.baiduExtractCode }}</view>
              </view>
            </template>
            <!-- 直接下载资源 -->
            <template v-else-if="selectedResource.baiduShareUrl">
              <view class="file-url-section">
                <view class="link-header">
                  <text class="link-label">下载链接</text>
                  <view class="copy-button" @click="copyFileUrl">
                    <text class="copy-icon">📋</text>
                    <text class="copy-text">复制</text>
                  </view>
                </view>
                <view class="link-content">{{ selectedResource.baiduShareUrl }}</view>
              </view>
            </template>
          </view>
        </view>
        <view class="modal-footer">
          <view class="modal-button" @click="closeBaiduInfoModal">
            <text class="modal-button-text">知道了</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
  name: 'MyResourcesView',
  data() {
    return {
      loading: false,
      resources: [],
      showBaiduInfoModal: false,
      selectedResource: null
    };
  },
  onLoad() {
    this.loadResources();
  },
  onShow() {
    // 每次显示页面时刷新数据
    this.loadResources();
  },
  methods: {
    handleBack() {
      uni.navigateBack();
    },
    goToHome() {
      uni.switchTab({
        url: '/pages/home/HomeView'
      });
    },
    async loadResources() {
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showToast({
          title: '请先登录',
          icon: 'none'
        });
        setTimeout(() => {
          uni.reLaunch({
            url: '/pages/login/index'
          });
        }, 1500);
        return;
      }

      this.loading = true;
      try {
        const response = await request({
          url: '/api/v1/user-purchase-history/list',
          method: 'GET',
          params: {
            purchaseType: 'resource' // 只获取资源类型的购买历史
          }
        });

        if (response.code === '00000' && response.data) {
          // 按购买时间倒序排列
          this.resources = response.data.sort((a, b) => {
            const timeA = new Date(a.createTime).getTime();
            const timeB = new Date(b.createTime).getTime();
            return timeB - timeA;
          });
        } else {
          this.resources = [];
        }
      } catch (error) {
        console.error('加载资源列表失败:', error);
        uni.showToast({
          title: '加载失败，请重试',
          icon: 'none'
        });
        this.resources = [];
      } finally {
        this.loading = false;
      }
    },
    handleResourceClick(item) {
      this.selectedResource = item;
      this.showBaiduInfoModal = true;
    },
    closeBaiduInfoModal() {
      this.showBaiduInfoModal = false;
      this.selectedResource = null;
    },
    copyBaiduLink() {
      if (this.selectedResource && this.selectedResource.baiduShareUrl) {
        uni.setClipboardData({
          data: this.selectedResource.baiduShareUrl,
          success: () => {
            uni.showToast({
              title: '链接已复制',
              icon: 'success'
            });
          }
        });
      }
    },
    copyExtractCode() {
      if (this.selectedResource && this.selectedResource.baiduExtractCode) {
        uni.setClipboardData({
          data: this.selectedResource.baiduExtractCode,
          success: () => {
            uni.showToast({
              title: '提取码已复制',
              icon: 'success'
            });
          }
        });
      }
    },
    copyFileUrl() {
      // 对于直接下载资源，baiduShareUrl 存储的是 fileUrl
      if (this.selectedResource && this.selectedResource.baiduShareUrl) {
        uni.setClipboardData({
          data: this.selectedResource.baiduShareUrl,
          success: () => {
            uni.showToast({
              title: '链接已复制',
              icon: 'success'
            });
          }
        });
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, '0');
      const day = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    }
  }
};
</script>

<style scoped lang="scss">
.my-resources-view {
  min-height: 100vh;
  background-color: #FFFDF0;
  background-image: 
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx),
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx);
  background-size: 60rpx 60rpx;
  background-position: 0 0, 30rpx 30rpx;
  padding-bottom: 40rpx;
}

.header-section {
  background-color: #fff;
  padding: 40rpx;
  padding-top: calc(var(--status-bar-height) + 20rpx);
  border-bottom: 2rpx solid #f3f4f6;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.header-title-wrapper {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 16rpx;
}

.back-button {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 32rpx;
  background-color: #f3f4f6;
  transition: all 0.2s;
  
  &:active {
    background-color: #e5e7eb;
    transform: scale(0.95);
  }
}

.back-icon {
  font-size: 32rpx;
  color: #374151;
  font-weight: 900;
}

.header-title {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
}

.header-subtitle {
  font-size: 24rpx;
  color: #9ca3af;
  margin-left: 88rpx;
}

.loading-wrapper {
  padding: 120rpx 40rpx;
  text-align: center;
}

.loading-text {
  font-size: 28rpx;
  color: #9ca3af;
}

.empty-state {
  padding: 160rpx 40rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}

.empty-icon {
  font-size: 120rpx;
  opacity: 0.5;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 900;
  color: #374151;
}

.empty-desc {
  font-size: 24rpx;
  color: #9ca3af;
  line-height: 1.6;
}

.empty-button {
  margin-top: 24rpx;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: #fff;
  padding: 20rpx 48rpx;
  border-radius: 48rpx;
  font-size: 28rpx;
  font-weight: 900;
  box-shadow: 0 8rpx 16rpx rgba(59, 130, 246, 0.3);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.empty-button-text {
  font-size: 28rpx;
}

.resources-list {
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.resource-item {
  background-color: #fff;
  padding: 32rpx;
  border-radius: 48rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  border: 4rpx solid #f9fafb;
  transition: all 0.2s;
  
  &:active {
    border-color: #fef3c7;
    transform: scale(0.98);
  }
}

.resource-content {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.resource-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.resource-title {
  font-size: 32rpx;
  font-weight: 900;
  color: #1f2937;
  flex: 1;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  word-break: break-word;
  max-height: 4.5em; /* 约3行的高度 */
}

.resource-badge {
  background-color: #fef3c7;
  padding: 4rpx 12rpx;
  border-radius: 16rpx;
  border: 2rpx solid #fde68a;
}

.badge-text {
  font-size: 20rpx;
  font-weight: 700;
  color: #d97706;
}

.resource-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.info-label {
  font-size: 24rpx;
  color: #6b7280;
  font-weight: 700;
}

.info-value {
  font-size: 24rpx;
  color: #374151;
  font-weight: 900;
}

.points-deducted {
  color: #ef4444;
}

.resource-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 16rpx;
  border-top: 2rpx solid #f3f4f6;
}

.resource-type {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.type-icon {
  font-size: 24rpx;
}

.type-text {
  font-size: 22rpx;
  color: #9ca3af;
  font-weight: 700;
}

.resource-arrow {
  font-size: 40rpx;
  color: #e5e7eb;
  font-weight: 300;
}

// 百度网盘信息弹窗样式
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.3s ease-out;
}

.modal-content {
  width: 90%;
  max-width: 600rpx;
  background-color: #fff;
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 32rpx 64rpx rgba(0, 0, 0, 0.2);
  animation: slideUp 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(100rpx);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx 40rpx;
  border-bottom: 2rpx solid #f3f4f6;
}

.modal-title {
  font-size: 36rpx;
  font-weight: 900;
  color: #1f2937;
}

.modal-close {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32rpx;
  color: #9ca3af;
  border-radius: 50%;
  background-color: #f3f4f6;
  transition: all 0.2s;
  
  &:active {
    background-color: #e5e7eb;
    transform: scale(0.95);
  }
}

.modal-body {
  padding: 40rpx;
  max-height: 60vh;
  overflow-y: auto;
}

.baidu-info {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.divider {
  height: 2rpx;
  background-color: #f3f4f6;
  margin: 8rpx 0;
}

.baidu-link-section,
.baidu-code-section,
.file-url-section {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 24rpx;
  background-color: #f9fafb;
  border-radius: 16rpx;
  border: 2rpx solid #e5e7eb;
}

.link-header,
.code-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.link-label,
.code-label {
  font-size: 28rpx;
  font-weight: 900;
  color: #1f2937;
}

.copy-button {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 16rpx;
  background-color: #3b82f6;
  border-radius: 16rpx;
  transition: all 0.2s;
  
  &:active {
    background-color: #2563eb;
    transform: scale(0.95);
  }
}

.copy-icon {
  font-size: 24rpx;
}

.copy-text {
  font-size: 24rpx;
  color: #fff;
  font-weight: 700;
}

.link-content {
  font-size: 24rpx;
  color: #4b5563;
  word-break: break-all;
  line-height: 1.6;
  padding: 16rpx;
  background-color: #fff;
  border-radius: 12rpx;
  border: 2rpx solid #e5e7eb;
}

.code-content {
  font-size: 48rpx;
  color: #1f2937;
  font-weight: 900;
  text-align: center;
  letter-spacing: 8rpx;
  padding: 24rpx;
  background-color: #fff;
  border-radius: 12rpx;
  border: 2rpx solid #e5e7eb;
}

.modal-footer {
  padding: 24rpx 40rpx 32rpx;
  border-top: 2rpx solid #f3f4f6;
}

.modal-button {
  width: 100%;
  padding: 24rpx;
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 16rpx rgba(59, 130, 246, 0.3);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
    box-shadow: 0 4rpx 8rpx rgba(59, 130, 246, 0.3);
  }
}

.modal-button-text {
  font-size: 32rpx;
  color: #fff;
  font-weight: 900;
}
</style>


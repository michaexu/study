<template>
  <view class="wish-card" :class="{ 'wish-card-reached': isReached }">
    <!-- Cartoon Background elements -->
    <view class="card-decoration">✨</view>

    <view class="card-header">
      <view class="card-tags">
        <text class="tag tag-grade">{{ wish.grade }}</text>
        <text class="tag tag-subject">{{ wish.subject }}</text>
      </view>
      <view v-if="isReached" class="hot-badge">
        <text class="badge-icon">🏆</text>
        <text class="badge-text">热度爆表</text>
      </view>
    </view>

    <text class="card-title">{{ wish.title }}</text>
    <text class="card-description">{{ wish.description }}</text>

    <view class="progress-section">
      <view class="progress-info">
        <text class="progress-label">
          <view class="pulse-dot"></view>
          已有 {{ wish.likes }} 位小伙伴支持
        </text>
        <text class="progress-percent">{{ Math.round(progress) }}%</text>
      </view>
      <view class="progress-bar-outer">
        <view 
          class="progress-bar-inner"
          :class="{ 'progress-bar-reached': isReached }"
          :style="{ width: progress + '%' }"
        ></view>
      </view>
    </view>

    <view class="card-footer">
      <view class="action-buttons">
        <view 
          class="action-button"
          :class="{ 'action-button-active': wish.likes > 20 }"
          @click="handleLike"
        >
          <text class="action-icon">❤️</text>
          <text class="action-count">{{ wish.likes }}</text>
        </view>

      </view>
      <view class="share-button" @click="handleShare">
        <text class="share-icon">📤</text>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'WishCard',
  props: {
    wish: {
      type: Object,
      required: true
    }
  },
  computed: {
    progress() {
      return Math.min((this.wish.likes / this.wish.targetLikes) * 100, 100);
    },
    isReached() {
      return this.wish.likes >= this.wish.targetLikes;
    }
  },
  methods: {
    handleLike() {
      console.log('WishCard: 点击点赞，愿望ID:', this.wish.id);
      this.$emit('like', this.wish.id);
    },

    handleShare() {
      this.$emit('share', this.wish);
    }
  }
};
</script>

<style scoped lang="scss">
.wish-card {
  background-color: #fff;
  border-radius: 70rpx;
  padding: 48rpx;
  box-shadow: 0 32rpx 60rpx rgba(139, 92, 246, 0.2);
  border: 8rpx solid #fff;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.wish-card-reached {
  border-color: #c084fc;
  transform: scale(1.02);
}

.card-decoration {
  position: absolute;
  top: -48rpx;
  right: -48rpx;
  font-size: 160rpx;
  color: #f3e8ff;
  opacity: 0.5;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32rpx;
  position: relative;
  z-index: 10;
}

.card-tags {
  display: flex;
  gap: 16rpx;
}

.tag {
  font-size: 20rpx;
  font-weight: 900;
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
}

.tag-grade {
  background-color: #f3e8ff;
  color: #9333ea;
}

.tag-subject {
  background-color: #e0e7ff;
  color: #4f46e5;
}

.hot-badge {
  background-color: #facc15;
  color: #fff;
  font-size: 18rpx;
  font-weight: 900;
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  gap: 8rpx;
  box-shadow: 4rpx 4rpx 0px #d97706;
  animation: bounce 1s infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8rpx);
  }
}

.badge-icon {
  font-size: 24rpx;
}

.badge-text {
  font-size: 18rpx;
}

.card-title {
  font-weight: 900;
  font-size: 36rpx;
  color: #1f2937;
  line-height: 1.4;
  margin-bottom: 16rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  position: relative;
  z-index: 10;
}

.card-description {
  font-size: 24rpx;
  color: #9ca3af;
  font-weight: 700;
  line-height: 1.6;
  margin-bottom: 48rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  position: relative;
  z-index: 10;
}

.progress-section {
  margin-bottom: 48rpx;
  position: relative;
  z-index: 10;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24rpx;
}

.progress-label {
  font-size: 20rpx;
  font-weight: 900;
  color: #9ca3af;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.pulse-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background-color: #a855f7;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.progress-percent {
  font-size: 24rpx;
  font-weight: 900;
  color: #9333ea;
}

.progress-bar-outer {
  height: 32rpx;
  width: 100%;
  background-color: #f3f4f6;
  border-radius: 40rpx;
  overflow: hidden;
  border: 4rpx solid #f9fafb;
}

.progress-bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #a855f7 0%, #6366f1 100%);
  border-radius: 40rpx;
  transition: all 1s ease-out;
}

.progress-bar-reached {
  background: linear-gradient(90deg, #a855f7 0%, #ec4899 50%, #facc15 100%);
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 32rpx;
  border-top: 4rpx dashed #f3f4f6;
  position: relative;
  z-index: 10;
}

.action-buttons {
  display: flex;
  align-items: center;
  gap: 32rpx;
}

.action-button {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx;
  border-radius: 32rpx;
  background-color: #f3f4f6;
  color: #9ca3af;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.95);
  }
}

.action-button-active {
  color: #ec4899;
  background-color: #fce7f3;
}

.action-icon {
  font-size: 40rpx;
}

.action-count {
  font-size: 24rpx;
  font-weight: 900;
}

.share-button {
  padding: 16rpx;
  border-radius: 32rpx;
  background-color: #f3f4f6;
  color: #9ca3af;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.95);
  }
}

.share-icon {
  font-size: 40rpx;
}
</style>


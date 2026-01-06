<template>
  <view class="resource-card" @click="handleClick">
    <view class="card-image-wrapper">
      <image 
        :src="resource.previewUrl" 
        :alt="resource.title" 
        class="card-image"
        mode="aspectFill"
        lazy-load
      />
      <view class="card-type-badge">
        <text class="type-text">{{ resource.type }}</text>
      </view>
    </view>
    <view class="card-content">
      <view class="card-tags">
        <text class="tag tag-grade">{{ resource.grade }}</text>
        <text class="tag tag-subject">{{ resource.subject }}</text>
      </view>
      <text class="card-title">{{ resource.title }}</text>
      <view class="card-footer">
        <view class="download-info">
          <text class="download-count">📥 {{ resource.downloadCount }}</text>
        </view>
        <view class="points-badge" :class="resource.pointsRequired === 0 ? 'free-badge' : 'points-badge-normal'">
          <text class="points-text">{{ resource.pointsRequired === 0 ? '免费' : resource.pointsRequired + '⚡' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'ResourceCard',
  props: {
    resource: {
      type: Object,
      required: true
    }
  },
  methods: {
    handleClick() {
      this.$emit('click', this.resource);
    }
  }
};
</script>

<style scoped lang="scss">
.resource-card {
  background-color: #fff;
  border-radius: 64rpx;
  border: 8rpx solid #fff;
  box-shadow: 0 16rpx 60rpx rgba(0, 0, 0, 0.08);
  overflow: hidden;
  transition: all 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  
  &:active {
    transform: scale(0.96);
  }
}

.card-image-wrapper {
  position: relative;
  width: 100%;
  height: 0;
  padding-bottom: 75%; /* 4/3 aspect ratio */
  background-color: #f5f5f5;
  overflow: hidden;
}

.card-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.card-type-badge {
  position: absolute;
  top: 24rpx;
  left: 24rpx;
  background-color: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10rpx);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.type-text {
  font-size: 18rpx;
  font-weight: 900;
  color: #333;
}

.card-content {
  padding: 32rpx 32rpx 24rpx;
  background-color: #fff;
  min-height: 200rpx; /* 确保内容区域有足够高度 */
}

.card-tags {
  display: flex;
  gap: 12rpx;
  margin-bottom: 16rpx;
  overflow-x: hidden;
}

.tag {
  font-size: 18rpx;
  font-weight: 900;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
}

.tag-grade {
  background-color: #dbeafe;
  color: #2563eb;
}

.tag-subject {
  background-color: #dcfce7;
  color: #16a34a;
}

.card-title {
  font-weight: 900;
  font-size: 28rpx;
  color: #1f2937;
  line-height: 1.5;
  min-height: auto;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  word-break: break-word;
  margin-bottom: 24rpx;
  max-height: 4.5em; /* 约3行的高度，使用em单位更灵活 */
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.download-info {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.download-count {
  font-size: 20rpx;
  font-weight: 700;
  color: #9ca3af;
}

.points-badge {
  font-size: 20rpx;
  font-weight: 900;
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  box-shadow: 4rpx 4rpx 0px #d97706;
}

.points-badge-normal {
  background-color: #fb923c;
  color: #fff;
}

.free-badge {
  background-color: #fb923c;
  color: #fff;
}

.points-text {
  font-size: 20rpx;
}
</style>


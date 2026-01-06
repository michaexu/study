<template>
  <view class="bind-phone-view">
    <view class="header">
      <view class="header-icon">📱</view>
      <text class="header-title">绑定手机号</text>
      <text class="header-desc">绑定手机号即可获得200积分奖励！</text>
    </view>

    <view class="form-container">
      <!-- 手机号输入 -->
      <view class="form-item">
        <text class="form-label">手机号</text>
        <input 
          class="form-input"
          type="number"
          maxlength="11"
          placeholder="请输入11位手机号"
          v-model="mobile"
        />
      </view>

      <!-- 按钮组 -->
      <view class="button-group">
        <view 
          class="cancel-button"
          @click="handleCancel"
        >
          <text class="cancel-text">取消</text>
        </view>
        <view 
          class="submit-button"
          :class="{ 'submit-button-disabled': !canSubmit }"
          @click="handleSubmit"
        >
          <text class="submit-text">确认绑定</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'BindPhoneView',
  data() {
    return {
      mobile: '',
      isSubmitting: false
    };
  },
  computed: {
    canSubmit() {
      const phoneReg = /^1[3-9]\d{9}$/;
      return phoneReg.test(this.mobile) && !this.isSubmitting;
    }
  },
  methods: {
    // 提交绑定
    async handleSubmit() {
      if (!this.canSubmit) {
        return;
      }

      this.isSubmitting = true;

      try {
        uni.showLoading({ title: '绑定中...', mask: true });
        const request = require('@/utils/request').request;
        
        const requestData = {
          mobile: this.mobile.trim()
        };
        console.log('[handleSubmit] 准备发送请求');
        console.log('[handleSubmit] 请求数据:', JSON.stringify(requestData, null, 2));
        console.log('[handleSubmit] 手机号:', this.mobile);
        
        const bindResponse = await request({
          url: '/api/v1/users/mobile',
          method: 'PUT',
          data: requestData
        });
        
        console.log('[handleSubmit] 响应:', JSON.stringify(bindResponse, null, 2));
        uni.hideLoading();

        if (bindResponse.code === '00000') {
          uni.showToast({
            title: '绑定成功！获得200积分',
            icon: 'success',
            duration: 3000
          });

          // 返回上一页并刷新
          setTimeout(() => {
            uni.navigateBack({
              delta: 1
            });
          }, 1500);
        } else {
          uni.showToast({
            title: bindResponse.msg || '绑定失败，请重试',
            icon: 'none'
          });
        }
      } catch (error) {
        uni.hideLoading();
        console.error('绑定手机号失败:', error);
        console.error('错误详情:', JSON.stringify(error, null, 2));
        console.error('错误数据:', error.data);
        console.error('错误消息:', error.message);
        console.error('状态码:', error.statusCode);
        
        const errorMsg = error.data?.msg || error.message || '绑定失败，请重试';
        console.error('最终错误消息:', errorMsg);
        
        uni.showToast({
          title: errorMsg,
          icon: 'none',
          duration: 3000
        });
      } finally {
        this.isSubmitting = false;
      }
    },
    // 取消绑定
    handleCancel() {
      uni.navigateBack({
        delta: 1
      });
    }
  }
};
</script>

<style scoped lang="scss">
.bind-phone-view {
  min-height: 100vh;
  background-color: #FFFDF0;
  padding: 40rpx;
}

.header {
  text-align: center;
  padding: 80rpx 0 60rpx;
}

.header-icon {
  font-size: 120rpx;
  margin-bottom: 32rpx;
}

.header-title {
  display: block;
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
  margin-bottom: 16rpx;
}

.header-desc {
  display: block;
  font-size: 28rpx;
  color: #f59e0b;
  font-weight: 700;
}

.form-container {
  background-color: #fff;
  border-radius: 80rpx;
  padding: 64rpx 48rpx;
  box-shadow: 0 16rpx 32rpx rgba(0, 0, 0, 0.08);
}

.form-item {
  margin-bottom: 48rpx;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.form-label {
  display: block;
  font-size: 28rpx;
  font-weight: 900;
  color: #374151;
  margin-bottom: 24rpx;
}

.form-input {
  width: 100%;
  height: 96rpx;
  padding: 0 32rpx;
  background-color: #f9fafb;
  border-radius: 60rpx;
  font-size: 32rpx;
  color: #1f2937;
  border: 4rpx solid transparent;
  transition: all 0.2s;
  
  &:focus {
    background-color: #fff;
    border-color: #3b82f6;
  }
}

.button-group {
  margin-top: 64rpx;
  display: flex;
  gap: 24rpx;
  align-items: center;
}

.cancel-button {
  flex: 1;
  height: 96rpx;
  background-color: #f3f4f6;
  border-radius: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  border: 4rpx solid transparent;
  
  &:active {
    transform: scale(0.98);
    background-color: #e5e7eb;
  }
}

.cancel-text {
  font-size: 32rpx;
  font-weight: 900;
  color: #6b7280;
}

.submit-button {
  flex: 1;
  height: 96rpx;
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  border-radius: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 16rpx rgba(245, 158, 11, 0.3);
  border-bottom: 4rpx solid #b45309;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
    border-bottom-width: 2rpx;
  }
}

.submit-button-disabled {
  background: #e5e7eb;
  border-bottom-color: #d1d5db;
  box-shadow: none;
  
  &:active {
    transform: none;
  }
}

.submit-text {
  font-size: 32rpx;
  font-weight: 900;
  color: #fff;
}

.submit-button-disabled .submit-text {
  color: #9ca3af;
}
</style>


<template>
  <view class="wish-list-view">
    <!-- Dreamy Header -->
    <view class="header-section">
      <view class="header-content">
        <view class="header-badge">
          <text class="badge-icon">⭐</text>
          <text class="badge-text">星空许愿池</text>
        </view>
        <text class="header-title">许下你的心愿单 ✨</text>
        <text class="header-subtitle">
          找不到想要的资料？在这里大声许愿！<text class="highlight">50 位小伙伴</text> 支持后，灯塔小精灵将为你送达。
        </text>
      </view>
      <view class="header-decoration header-megaphone">📢</view>
      <view class="header-decoration header-sparkles">✨</view>
    </view>

    <!-- Header Actions -->
    <view class="section-header">
      <text class="section-title">热门愿望</text>
      <view class="post-button" @click="showModal = true">
        <text class="post-icon">➕</text>
        <text class="post-text">我要许愿</text>
      </view>
    </view>

    <!-- Quick Filter Buttons -->
    <view class="filter-section">
      <!-- Grade Filter -->
      <scroll-view class="filter-scroll" scroll-x="true" show-scrollbar="false">
        <view class="filter-list">
          <view 
            v-for="(grade, index) in gradeOptions" 
            :key="'grade-' + index"
            class="filter-button"
            :class="{ 'filter-button-active': selectedGrade === grade }"
            :data-grade="grade"
            @click="selectGrade"
          >
            <text class="filter-text">{{ grade }}</text>
          </view>
        </view>
      </scroll-view>
      
      <!-- Subject Filter -->
      <scroll-view class="filter-scroll" scroll-x="true" show-scrollbar="false">
        <view class="filter-list">
          <view 
            v-for="(subject, index) in subjectOptions" 
            :key="'subject-' + index"
            class="filter-button"
            :class="{ 'filter-button-active': selectedSubject === subject }"
            :data-subject="subject"
            @click="selectSubject"
          >
            <text class="filter-text">{{ subject }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- Wishes List -->
    <view class="wishes-list">
      <WishCard 
        v-for="wish in filteredWishes" 
        :key="wish.id"
        :wish="wish"
        @like="handleLike"
        @share="handleShare"
      />
      <view v-if="filteredWishes.length === 0" class="empty-results">
        <text class="empty-icon">✨</text>
        <text class="empty-text">没有找到相关愿望</text>
        <text class="empty-hint">试试调整筛选条件吧~</text>
      </view>
    </view>



    <!-- Post Modal -->
    <view v-if="showModal" class="modal-overlay" @click="showModal = false">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <view class="modal-icon-wrapper">
            <text class="modal-icon">✨</text>
          </view>
        </view>
        <text class="modal-title">输入你的愿望 ✨</text>
        <view class="modal-form">
          <view class="form-group">
            <text class="form-label">想找什么资料呢?</text>
            <input 
              type="text"
              class="form-input"
              placeholder="如：人教版三年级下册英语听力"
              v-model="newWish.title"
            />
          </view>
          <view class="form-row">
            <view class="form-group form-group-half">
              <text class="form-label">几年级?</text>
              <picker 
                mode="selector"
                :range="gradeOptions"
                :value="gradeIndex"
                @change="handleGradeChange"
              >
                <view class="form-select">
                  <text class="select-text">{{ newWish.grade || '请选择' }}</text>
                  <text class="select-arrow">▼</text>
                </view>
              </picker>
            </view>
            <view class="form-group form-group-half">
              <text class="form-label">哪个科目?</text>
              <picker 
                mode="selector"
                :range="subjectOptions"
                :value="subjectIndex"
                @change="handleSubjectChange"
              >
                <view class="form-select">
                  <text class="select-text">{{ newWish.subject || '请选择' }}</text>
                  <text class="select-arrow">▼</text>
                </view>
              </picker>
            </view>
          </view>
          <view class="form-group">
            <text class="form-label">更多细节</text>
            <textarea 
              class="form-textarea"
              placeholder="详细描述一下你的需求..."
              v-model="newWish.description"
            />
          </view>
          <view class="form-actions">
            <view class="form-button form-button-cancel" @click="showModal = false">
              <text class="button-text">再想想</text>
            </view>
            <view class="form-button form-button-submit" @click="handlePost">
              <text class="button-text">确认发射 🚀</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部导航栏 -->
    <BottomNav :currentTab="currentTab" @change="handleTabChange" />
  </view>
</template>

<script>
import WishCard from '@/components/WishCard.vue';
import BottomNav from '@/components/BottomNav.vue';
import { request } from '@/utils/request.js';

export default {
  name: 'WishListView',
  components: {
    WishCard,
    BottomNav
  },
  data() {
    return {
      wishes: [],
      grades: [], // 年级字典数据
      subjects: [], // 科目字典数据
      gradeMap: {}, // 年级映射：value -> label
      subjectMap: {}, // 科目映射：value -> label
      selectedGrade: '全部', // 选中的年级（标签）
      selectedGradeValue: null, // 选中的年级值（数字）
      selectedSubject: '全部', // 选中的科目（标签）
      selectedSubjectValue: null, // 选中的科目值（数字）
      showModal: false,
      currentShareWish: null, // 当前要分享的愿望
      newWish: {
        title: '',
        grade: '',
        gradeValue: null, // 年级值（数字）
        subject: '',
        subjectValue: null, // 科目值（数字）
        description: ''
      },
      currentTab: 'wishlist',
      pageNum: 1,
      pageSize: 20,
      total: 0,
      loading: false,
      hasMore: true
    };
  },
  computed: {
    gradeOptions() {
      return ['全部', ...this.grades.map(item => item.label)];
    },
    subjectOptions() {
      return ['全部', ...this.subjects.map(item => item.label)];
    },
    filteredWishes() {
      return this.wishes.filter(wish => {
        // 年级匹配（支持标签和原始值匹配）
        const matchGrade = this.selectedGrade === '全部' || 
          wish.grade === this.selectedGrade ||
          (this.selectedGradeValue && (
            String(wish.gradeValue) === String(this.selectedGradeValue) || 
            String(wish.grade) === String(this.selectedGradeValue)
          ));
        
        // 科目匹配（支持标签和原始值匹配）
        const matchSubject = this.selectedSubject === '全部' || 
          wish.subject === this.selectedSubject ||
          (this.selectedSubjectValue && (
            String(wish.subjectValue) === String(this.selectedSubjectValue) || 
            String(wish.subject) === String(this.selectedSubjectValue)
          ));
        
        return matchGrade && matchSubject;
      });
    },
    gradeIndex() {
      if (!this.newWish.grade) return 0;
      const index = this.gradeOptions.indexOf(this.newWish.grade);
      return index >= 0 ? index : 0;
    },
    subjectIndex() {
      if (!this.newWish.subject) return 0;
      const index = this.subjectOptions.indexOf(this.newWish.subject);
      return index >= 0 ? index : 0;
    }
  },
  async onLoad() {
    // 先加载字典数据，再加载愿望列表
    await this.loadDictData();
    this.loadWishes();
    // 检查用户登录状态
    this.checkLoginStatus();
    // 设置默认值
    if (this.gradeOptions.length > 0) {
      this.newWish.grade = this.gradeOptions[2] || this.gradeOptions[0]; // 默认三年级
      const gradeItem = this.grades.find(item => item.label === this.newWish.grade);
      this.newWish.gradeValue = gradeItem ? gradeItem.value : null;
    }
    if (this.subjectOptions.length > 0) {
      this.newWish.subject = this.subjectOptions[0]; // 默认第一个科目
      const subjectItem = this.subjects.find(item => item.label === this.newWish.subject);
      this.newWish.subjectValue = subjectItem ? subjectItem.value : null;
    }
  },
  onShow() {
    // 页面显示时刷新数据
    this.loadWishes();
  },
  onShareAppMessage(options) {
    // 微信小程序分享配置
    const wish = this.currentShareWish || this.wishes[0];
    if (wish) {
      return {
        title: wish.title || '快来支持这个愿望吧！',
        path: `/pages/wish/WishListView?wishId=${wish.id}`,
        imageUrl: '' // 可以设置分享图片
      };
    }
    return {
      title: '星空许愿池 - 许下你的心愿单',
      path: '/pages/wish/WishListView'
    };
  },
  methods: {
    // 检查登录状态
    checkLoginStatus() {
      const userInfo = uni.getStorageSync('userInfo');
      const token = uni.getStorageSync('token') || uni.getStorageSync('accessToken');
      if (!userInfo || !userInfo.userId || !token) {
        console.log('用户未登录');
        // 可以在这里添加未登录的提示或处理逻辑
      } else {
        console.log('当前登录用户ID:', userInfo.userId);
      }
    },
    // 加载字典数据
    async loadDictData() {
      try {
        // 加载年级字典
        const gradeResponse = await request({
          url: '/api/v1/dicts/grade/items',
          method: 'GET'
        });
        if (gradeResponse.code === '00000' && gradeResponse.data) {
          this.grades = gradeResponse.data;
          // 构建年级映射
          this.grades.forEach(item => {
            this.gradeMap[item.value] = item.label;
          });
        }

        // 加载科目字典
        const subjectResponse = await request({
          url: '/api/v1/dicts/subject/items',
          method: 'GET'
        });
        if (subjectResponse.code === '00000' && subjectResponse.data) {
          this.subjects = subjectResponse.data;
          // 构建科目映射
          this.subjects.forEach(item => {
            this.subjectMap[item.value] = item.label;
          });
        }
      } catch (error) {
        console.error('加载字典数据失败:', error);
        uni.showToast({
          title: '加载字典数据失败',
          icon: 'none'
        });
      }
    },
    // 加载愿望列表
    async loadWishes() {
      if (this.loading) {
        return;
      }
      
      this.loading = true;
      try {
        const response = await request({
          url: '/api/v1/wishes/page',
          method: 'GET',
          params: {
            pageNum: this.pageNum,
            pageSize: this.pageSize
          }
        });
        
        if (response.code === '00000' && response.data) {
          const list = response.data.list || [];
          const total = response.data.total || 0;
          
          // 转换数据格式，将数字转换为字典标签
          const transformedList = list.map(item => {
            // 确保 grade 和 subject 是字符串类型进行比较
            const gradeValue = String(item.grade || '');
            const subjectValue = String(item.subject || '');
            
            return {
              ...item,
              id: String(item.id),
              gradeValue: gradeValue, // 保存原始值（字符串格式）
              subjectValue: subjectValue, // 保存原始值（字符串格式）
              grade: this.gradeMap[gradeValue] || item.grade, // 转换为标签
              subject: this.subjectMap[subjectValue] || item.subject, // 转换为标签
              likes: item.likes || 0,
              targetLikes: item.targetLikes || item.target_likes || 50,
              status: item.status || 'active'
            };
          });
          
          if (this.pageNum === 1) {
            this.wishes = transformedList;
          } else {
            this.wishes = [...this.wishes, ...transformedList];
          }
          
          this.total = total;
          this.hasMore = this.wishes.length < total;
        }
      } catch (error) {
        console.error('加载愿望列表失败:', error);
        // 如果接口不存在，给出提示但不显示错误
        if (error.statusCode === 404 || (error.data && error.data.code !== '00000')) {
          console.warn('愿望接口可能还未实现，使用空列表');
          this.wishes = [];
        } else {
          uni.showToast({
            title: '加载愿望列表失败',
            icon: 'none'
          });
        }
      } finally {
        this.loading = false;
      }
    },
    // 点赞愿望
    async handleLike(id) {
      console.log('WishListView: 收到点赞事件，愿望ID:', id);
      // 检查登录状态
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showModal({
          title: '未登录',
          content: '请先登录后再点赞',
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
        const response = await request({
          url: '/api/v1/wish-likes',
          method: 'POST',
          data: {
            wishId: id,
            userId: userInfo.userId || userInfo.id
            // createTime 由后端自动设置，无需传递
          }
        });
        
        if (response.code === '00000') {
          // 更新本地数据
          this.wishes = this.wishes.map(w => {
            if (String(w.id) === String(id)) {
              return { ...w, likes: (w.likes || 0) + 1 };
            }
            return w;
          });
          uni.showToast({
            title: '点赞成功',
            icon: 'success',
            duration: 1000
          });
        }
      } catch (error) {
        console.error('点赞失败:', error);
        // 如果接口不存在，本地更新（临时方案）
        if (error.statusCode === 404) {
          this.wishes = this.wishes.map(w => {
            if (String(w.id) === String(id)) {
              return { ...w, likes: (w.likes || 0) + 1 };
            }
            return w;
          });
          uni.showToast({
            title: '点赞成功',
            icon: 'success',
            duration: 1000
          });
        } else {
          uni.showToast({
            title: error.data?.msg || '点赞失败，请重试',
            icon: 'none'
          });
        }
      }
    },

    // 分享愿望
    handleShare(wish) {
      // 保存当前要分享的愿望，供 onShareAppMessage 使用
      this.currentShareWish = wish;
      
      // 在微信小程序中，分享功能需要通过右上角菜单触发
      // 这里我们提示用户使用右上角分享按钮
      uni.showModal({
        title: '分享愿望',
        content: '请点击右上角"..."按钮进行分享',
        showCancel: false,
        confirmText: '我知道了'
      });
    },
    selectGrade(e) {
      const grade = e.currentTarget.dataset.grade;
      this.selectedGrade = grade;
      if (grade === '全部') {
        this.selectedGradeValue = null;
      } else {
        const gradeItem = this.grades.find(item => item.label === grade);
        this.selectedGradeValue = gradeItem ? String(gradeItem.value) : null;
      }
    },
    selectSubject(e) {
      const subject = e.currentTarget.dataset.subject;
      this.selectedSubject = subject;
      if (subject === '全部') {
        this.selectedSubjectValue = null;
      } else {
        const subjectItem = this.subjects.find(item => item.label === subject);
        this.selectedSubjectValue = subjectItem ? String(subjectItem.value) : null;
      }
    },
    handleGradeChange(e) {
      const selectedGrade = this.gradeOptions[e.detail.value];
      this.newWish.grade = selectedGrade;
      const gradeItem = this.grades.find(item => item.label === selectedGrade);
      this.newWish.gradeValue = gradeItem ? gradeItem.value : null;
    },
    handleSubjectChange(e) {
      const selectedSubject = this.subjectOptions[e.detail.value];
      this.newWish.subject = selectedSubject;
      const subjectItem = this.subjects.find(item => item.label === selectedSubject);
      this.newWish.subjectValue = subjectItem ? subjectItem.value : null;
    },
    // 发布愿望
    async handlePost() {
      if (!this.newWish.title.trim()) {
        uni.showToast({
          title: '请输入愿望标题',
          icon: 'none'
        });
        return;
      }
      
      if (!this.newWish.gradeValue || !this.newWish.subjectValue) {
        uni.showToast({
          title: '请选择年级和科目',
          icon: 'none'
        });
        return;
      }
      
      // 获取当前登录用户信息
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showModal({
          title: '未登录',
          content: '请先登录后再发布愿望',
          showCancel: false,
          success: (res) => {
            if (res.confirm) {
              // 跳转到登录页面
              uni.reLaunch({
                url: '/pages/login/index'
              });
            }
          }
        });
        return;
      }
      
      try {
        uni.showLoading({ title: '发布中...', mask: true });
        
        const response = await request({
          url: '/api/v1/wishes',
          method: 'POST',
          data: {
            title: this.newWish.title,
            description: this.newWish.description,
            grade: this.newWish.gradeValue,
            subject: this.newWish.subjectValue,
            userId: userInfo.userId || userInfo.id // 使用用户ID
          }
        });
        
        uni.hideLoading();
        
        if (response.code === '00000') {
          this.showModal = false;
          this.newWish = {
            title: '',
            grade: this.gradeOptions[2] || this.gradeOptions[0] || '',
            gradeValue: null,
            subject: this.subjectOptions[0] || '',
            subjectValue: null,
            description: ''
          };
          
          // 重置并重新加载愿望列表
          this.pageNum = 1;
          this.loadWishes();
          
          uni.showToast({
            title: '愿望已发布',
            icon: 'success'
          });
        }
      } catch (error) {
        uni.hideLoading();
        console.error('发布愿望失败:', error);
        
        // 如果接口不存在，给出提示
        if (error.statusCode === 404) {
          uni.showModal({
            title: '提示',
            content: '发布愿望功能暂未实现，请等待后端接口开发',
            showCancel: false
          });
        } else {
          uni.showToast({
            title: '发布失败，请重试',
            icon: 'none'
          });
        }
      }
    },
    handleTabChange(tabId) {
      this.currentTab = tabId;
      console.log('切换到:', tabId);
    }
  }
};
</script>

<style scoped lang="scss">
.wish-list-view {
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
    transform: translateX(40rpx);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* Header Section */
.header-section {
  background: linear-gradient(135deg, #4f46e5 0%, #9333ea 50%, #ec4899 100%);
  border-radius: 90rpx;
  padding: 64rpx;
  color: #fff;
  box-shadow: 0 64rpx 100rpx rgba(139, 92, 246, 0.3);
  position: relative;
  overflow: hidden;
  border: 8rpx solid rgba(255, 255, 255, 0.2);
}

.header-content {
  position: relative;
  z-index: 10;
}

.header-badge {
  background-color: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20rpx);
  display: inline-flex;
  align-items: center;
  gap: 16rpx;
  padding: 12rpx 32rpx;
  border-radius: 40rpx;
  font-size: 24rpx;
  font-weight: 900;
  margin-bottom: 32rpx;
}

.badge-icon {
  font-size: 32rpx;
  color: #facc15;
}

.badge-text {
  font-size: 24rpx;
}

.header-title {
  font-size: 60rpx;
  font-weight: 900;
  margin-bottom: 24rpx;
  display: block;
}

.header-subtitle {
  font-size: 28rpx;
  opacity: 0.9;
  line-height: 1.8;
  font-weight: 700;
  display: block;
}

.highlight {
  color: #facc15;
  text-decoration: underline;
  text-decoration-thickness: 4rpx;
}

.header-decoration {
  position: absolute;
  opacity: 0.1;
}

.header-megaphone {
  right: -48rpx;
  bottom: -48rpx;
  font-size: 288rpx;
  transform: rotate(-12deg);
}

.header-sparkles {
  top: 80rpx;
  right: 80rpx;
  font-size: 128rpx;
  opacity: 0.3;
}

/* Section Header */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16rpx;
}

.section-title {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
}

/* Filter Section */
.filter-section {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.filter-scroll {
  white-space: nowrap;
  width: 100%;
}

.filter-list {
  display: flex;
  gap: 16rpx;
  padding-bottom: 16rpx;
}

.filter-button {
  padding: 12rpx 32rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
  white-space: nowrap;
  transition: all 0.3s;
  background-color: #fff;
  color: #4b5563;
  border: 2rpx solid #e5e7eb;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.filter-button-active {
  background-color: #9333ea;
  color: #fff;
  border-color: #9333ea;
  box-shadow: 0 4rpx 12rpx rgba(147, 51, 234, 0.3);
}

.filter-text {
  font-size: 28rpx;
  font-weight: 700;
}

.post-button {
  display: flex;
  align-items: center;
  gap: 16rpx;
  color: #fff;
  font-weight: 900;
  font-size: 28rpx;
  background-color: #9333ea;
  padding: 24rpx 48rpx;
  border-radius: 60rpx;
  border-bottom: 8rpx solid #7e22ce;
  box-shadow: 0 16rpx 32rpx rgba(147, 51, 234, 0.3);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
    border-bottom-width: 4rpx;
  }
}

.post-icon {
  font-size: 40rpx;
}

.post-text {
  font-size: 28rpx;
}

/* Wishes List */
.wishes-list {
  display: flex;
  flex-direction: column;
  gap: 48rpx;
}

/* Modal */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(147, 51, 234, 0.6);
  backdrop-filter: blur(20rpx);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx;
}

.modal-content {
  background-color: #fff;
  border-radius: 100rpx;
  width: 100%;
  max-width: 600rpx;
  overflow: hidden;
  border: 16rpx solid #f3e8ff;
  box-shadow: 0 64rpx 100rpx rgba(0, 0, 0, 0.2);
  animation: zoomIn 0.3s ease-out;
}

@keyframes zoomIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 48rpx;
  padding-top: 64rpx;
}

.modal-icon-wrapper {
  background-color: #f3e8ff;
  padding: 32rpx;
  border-radius: 60rpx;
}

.modal-icon {
  font-size: 64rpx;
}

.modal-title {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
  margin-bottom: 64rpx;
  text-align: center;
  display: block;
}

.modal-form {
  padding: 0 64rpx 64rpx;
  display: flex;
  flex-direction: column;
  gap: 40rpx;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.form-group-half {
  flex: 1;
}

.form-row {
  display: flex;
  gap: 32rpx;
}

.form-label {
  font-size: 20rpx;
  font-weight: 900;
  color: #9333ea;
  text-transform: uppercase;
  letter-spacing: 4rpx;
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 32rpx;
  background-color: #f9fafb;
  border: 4rpx solid #f9fafb;
  border-radius: 60rpx;
  font-size: 28rpx;
  font-weight: 700;
  transition: all 0.2s;
  
  &:focus {
    border-color: #c084fc;
    background-color: #fff;
  }
}

.form-textarea {
  min-height: 120rpx;
}

.form-hint {
  font-size: 24rpx;
  color: #9ca3af;
  font-weight: 500;
  text-align: right;
  margin-top: 8rpx;
}

.form-select {
  width: 100%;
  padding: 32rpx;
  background-color: #f9fafb;
  border: 4rpx solid #f9fafb;
  border-radius: 60rpx;
  font-size: 28rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.select-text {
  font-size: 28rpx;
}

.select-arrow {
  font-size: 24rpx;
  color: #9ca3af;
}

.form-actions {
  display: flex;
  gap: 32rpx;
  padding-top: 48rpx;
}

.form-button {
  padding: 32rpx 0;
  border-radius: 60rpx;
  font-size: 28rpx;
  font-weight: 900;
  text-align: center;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.form-button-cancel {
  flex: 1;
  color: #9ca3af;
}

.form-button-submit {
  flex: 2;
  background-color: #9333ea;
  color: #fff;
  box-shadow: 0 16rpx 32rpx rgba(147, 51, 234, 0.3);
  border-bottom: 8rpx solid #7e22ce;
}

.button-text {
  font-size: 28rpx;
}

/* Empty Results */
.empty-results {
  text-align: center;
  padding: 120rpx 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
}

.empty-icon {
  font-size: 120rpx;
  display: block;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 32rpx;
  color: #4b5563;
  font-weight: 900;
}

.empty-hint {
  font-size: 24rpx;
  color: #9ca3af;
  font-weight: 500;
}
</style>


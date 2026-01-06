<template>
  <view class="explore-view">
    <!-- Search Bar -->
    <view class="search-section">
      <view class="search-wrapper">
        <view class="search-icon">🔍</view>
        <input 
          type="text" 
          placeholder="搜索试卷、课件、手抄报..."
          class="search-input"
          :value="searchTerm"
          @input="handleSearchInput"
        />
      </view>

      <!-- Quick Filter - Grades -->
      <scroll-view class="quick-filter" scroll-x="true" show-scrollbar="false">
        <view class="filter-list">
          <view 
            v-for="(grade, index) in gradeOptions" 
            :key="index"
            class="filter-button"
            :class="{ 'filter-button-active': selectedGrade === grade }"
            @click="selectGrade(grade)"
          >
            <text class="filter-text">{{ grade }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- Quick Filter - Subjects -->
      <scroll-view class="quick-filter" scroll-x="true" show-scrollbar="false">
        <view class="filter-list">
          <view 
            v-for="(subject, index) in subjectOptions" 
            :key="index"
            class="filter-button"
            :class="{ 'filter-button-active': selectedSubject === subject }"
            @click="selectSubject(subject)"
          >
            <text class="filter-text">{{ subject }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- Filter Controls -->
    <view class="filter-controls">
      <text class="result-count">
        共找到 <text class="count-number">{{ filteredResources.length }}</text> 份资料
      </text>
      <view class="control-buttons">
        <view 
          class="view-toggle"
          @click="toggleViewMode"
        >
          <text class="view-icon">{{ viewMode === 'grid' ? '☰' : '⊞' }}</text>
          <text class="view-label">{{ viewMode === 'grid' ? '列表' : '网格' }}</text>
        </view>
        <view 
          class="filter-toggle"
          @click="toggleFilters"
        >
          <text class="filter-icon">⚙️</text>
          <text class="filter-label">筛选</text>
        </view>
      </view>
    </view>

    <!-- Filter Panel -->
    <view v-if="showFilters" class="filter-panel">
      <view class="filter-group">
        <text class="filter-group-title">按年级</text>
        <view class="filter-options">
          <view 
            v-for="(grade, index) in gradeOptions" 
            :key="index"
            class="filter-option"
            :class="{ 'filter-option-active': selectedGrade === grade }"
            @click="selectGrade(grade)"
          >
            <text class="option-text">{{ grade }}</text>
          </view>
        </view>
      </view>
      
      <view class="filter-group">
        <text class="filter-group-title">按类型</text>
        <view class="filter-options">
          <view 
            v-for="(type, index) in typeOptions" 
            :key="index"
            class="filter-option"
            :class="{ 'filter-option-active': selectedType === type }"
            @click="selectType(type)"
          >
            <text class="option-text">{{ type }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- Results Grid -->
    <view v-if="viewMode === 'grid'" class="results-grid">
      <ResourceCard 
        v-for="resource in filteredResources" 
        :key="resource.id"
        :resource="resource"
        @click="handleResourceClick"
      />
      <view v-if="filteredResources.length === 0" class="empty-results">
        <text class="empty-icon">🔍</text>
        <text class="empty-text">没有找到相关资源</text>
        <text class="empty-hint">试试调整筛选条件吧~</text>
      </view>
    </view>

    <!-- Results List -->
    <view v-else class="results-list">
      <view 
        v-for="resource in filteredResources" 
        :key="resource.id"
        class="resource-list-item"
        @click="handleResourceClick(resource)"
      >
        <view class="list-item-content">
          <view class="list-item-header">
            <text class="list-item-title">{{ resource.title }}</text>
            <view class="list-item-badge" :class="resource.pointsRequired === 0 ? 'free-badge' : 'points-badge'">
              <text class="badge-text">{{ resource.pointsRequired === 0 ? '免费' : resource.pointsRequired + '⚡' }}</text>
            </view>
          </view>
          <view class="list-item-tags">
            <text class="list-tag tag-grade">{{ resource.grade }}</text>
            <text class="list-tag tag-subject">{{ resource.subject }}</text>
            <text class="list-tag tag-type" v-if="resource.type">{{ resource.type }}</text>
          </view>
          <view class="list-item-footer">
            <text class="list-item-count">📥 {{ resource.downloadCount || 0 }}</text>
            <text class="list-item-size" v-if="resource.fileSize">{{ resource.fileSize }}</text>
          </view>
        </view>
      </view>
      <view v-if="filteredResources.length === 0" class="empty-results">
        <text class="empty-icon">🔍</text>
        <text class="empty-text">没有找到相关资源</text>
        <text class="empty-hint">试试调整筛选条件吧~</text>
      </view>
    </view>
    
    <!-- 底部导航栏 -->
    <BottomNav :currentTab="currentTab" @change="handleTabChange" />
  </view>
</template>

<script>
import { TYPES, getGradesByEducationLevel } from '@/utils/constants.js';
import ResourceCard from '@/components/ResourceCard.vue';
import BottomNav from '@/components/BottomNav.vue';
import { request } from '@/utils/request.js';

export default {
  name: 'ExploreView',
  components: {
    ResourceCard,
    BottomNav
  },
  props: {
    onSelectResource: {
      type: Function,
      default: null
    }
  },
  data() {
    return {
      searchTerm: '',
      selectedSubject: '全部',
      selectedSubjectValue: null, // 选中的科目值（数字）
      selectedGrade: '全部',
      selectedGradeValue: null, // 选中的年级值（数字）
      selectedType: '全部',
      showFilters: false,
      resources: [],
      grades: [], // 年级字典数据
      subjects: [], // 科目字典数据
      gradeMap: {}, // 年级映射：value -> label
      subjectMap: {}, // 科目映射：value -> label
      currentTab: 'explore', // 当前选中的 tab
      pageNum: 1,
      pageSize: 20,
      total: 0,
      loading: false,
      hasMore: true,
      userEducationLevel: null, // 用户选择的学段
      viewMode: 'grid' // 视图模式：grid-网格，list-列表
    };
  },
  computed: {
    gradeOptions() {
      // 如果用户选择了学段，根据学段过滤年级选项
      if (this.userEducationLevel && this.grades.length > 0) {
        const educationLevelGrades = getGradesByEducationLevel(this.userEducationLevel);
        console.log('[ExploreView gradeOptions] 学段:', this.userEducationLevel);
        console.log('[ExploreView gradeOptions] 学段对应的年级:', educationLevelGrades);
        console.log('[ExploreView gradeOptions] 所有年级字典:', this.grades);
        
        // 从年级字典中筛选出属于当前学段的年级
        const filteredGrades = this.grades.filter(item => 
          educationLevelGrades.includes(item.label)
        );
        console.log('[ExploreView gradeOptions] 筛选后的年级:', filteredGrades.map(item => item.label));
        return ['全部', ...filteredGrades.map(item => item.label)];
      }
      // 如果没有选择学段，返回所有年级
      return ['全部', ...this.grades.map(item => item.label)];
    },
    typeOptions() {
      return ['全部', ...TYPES];
    },
    subjectOptions() {
      return ['全部', ...this.subjects.map(item => item.label)];
    },
    filteredResources() {
      return this.resources.filter(r => {
        // 搜索匹配
        const matchSearch = !this.searchTerm || 
          r.title.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
          (r.description && r.description.toLowerCase().includes(this.searchTerm.toLowerCase()));
        
        // 科目匹配（支持标签和原始值匹配）
        const matchSubject = this.selectedSubject === '全部' || 
          r.subject === this.selectedSubject ||
          (this.selectedSubjectValue && (r.subjectValue === this.selectedSubjectValue || r.subject === this.selectedSubjectValue));
        
        // 年级匹配（支持标签和原始值匹配）
        const matchGrade = this.selectedGrade === '全部' || 
          r.grade === this.selectedGrade ||
          (this.selectedGradeValue && (r.gradeValue === this.selectedGradeValue || r.grade === this.selectedGradeValue));
        
        // 类型匹配
        const matchType = this.selectedType === '全部' || r.type === this.selectedType;
        
        return matchSearch && matchSubject && matchGrade && matchType;
      });
    }
  },
  async onLoad() {
    // 先加载字典数据
    await this.loadDictData();
    // 然后加载用户学段信息（需要字典数据来验证年级是否有效）
    this.loadUserEducationLevel();
    // 加载用户视图偏好
    const savedViewMode = uni.getStorageSync('resourceViewMode');
    if (savedViewMode === 'grid' || savedViewMode === 'list') {
      this.viewMode = savedViewMode;
    }
    // 最后加载资源数据
    this.loadResources();
  },
  onShow() {
    // 页面显示时刷新数据和学段信息
    this.loadUserEducationLevel();
    this.loadResources();
  },
  methods: {
    // 加载用户学段信息
    loadUserEducationLevel() {
      console.log('[ExploreView loadUserEducationLevel] 开始加载用户学段信息');
      try {
        const userInfo = uni.getStorageSync('userInfo');
        console.log('[ExploreView loadUserEducationLevel] 从本地存储读取的 userInfo:', userInfo);
        
        if (userInfo && userInfo.educationLevel) {
          const newEducationLevel = userInfo.educationLevel;
          const oldEducationLevel = this.userEducationLevel;
          console.log('[ExploreView loadUserEducationLevel] 用户学段:', newEducationLevel);
          console.log('[ExploreView loadUserEducationLevel] 旧的学段:', oldEducationLevel);
          
          // 设置新的学段
          this.userEducationLevel = newEducationLevel;
          
          // 如果学段发生了变化，需要检查当前选中的年级是否还有效
          if (oldEducationLevel !== newEducationLevel && this.selectedGrade !== '全部' && this.grades.length > 0) {
            const educationLevelGrades = getGradesByEducationLevel(newEducationLevel);
            const gradeLabels = this.grades
              .filter(item => educationLevelGrades.includes(item.label))
              .map(item => item.label);
            
            console.log('[ExploreView loadUserEducationLevel] 新学段对应的年级标签:', gradeLabels);
            console.log('[ExploreView loadUserEducationLevel] 当前选中的年级:', this.selectedGrade);
            
            if (!gradeLabels.includes(this.selectedGrade)) {
              console.log('[ExploreView loadUserEducationLevel] 当前选中的年级不在新学段中，重置为"全部"');
              this.selectedGrade = '全部';
              this.selectedGradeValue = null;
            }
          }
        } else {
          console.log('[ExploreView loadUserEducationLevel] 没有找到学段信息');
          this.userEducationLevel = null;
        }
        
        console.log('[ExploreView loadUserEducationLevel] 最终 userEducationLevel:', this.userEducationLevel);
      } catch (error) {
        console.error('[ExploreView loadUserEducationLevel] 加载用户学段信息失败:', error);
        this.userEducationLevel = null;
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
          // 构建年级映射（双向映射：value -> label 和 label -> value）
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
          // 构建科目映射（双向映射：value -> label 和 label -> value）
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
    // 加载资源列表
    async loadResources() {
      if (this.loading || !this.hasMore) {
        return;
      }
      
      this.loading = true;
      try {
        const response = await request({
          url: '/api/v1/resources/page',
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
          // 同时保留原始值用于筛选匹配
          const transformedList = list.map(item => {
            const gradeLabel = this.gradeMap[item.grade] || item.grade;
            const subjectLabel = this.subjectMap[item.subject] || item.subject;
            return {
              ...item,
              id: String(item.id),
              grade: gradeLabel, // 显示用的标签
              gradeValue: item.grade, // 原始值，用于筛选
              subject: subjectLabel, // 显示用的标签
              subjectValue: item.subject, // 原始值，用于筛选
              previewUrl: item.previewUrl || 'https://picsum.photos/seed/resource' + item.id + '/800/1000',
              downloadCount: item.downloadCount || 0,
              pointsRequired: item.pointsRequired || 0,
              fileSize: this.formatFileSize(item.fileSize || 0),
              // 兼容 ResourceCard 组件需要的字段
              tags: [] // 如果需要标签，可以从 resource_tags 表关联获取
            };
          });
          
          if (this.pageNum === 1) {
            this.resources = transformedList;
          } else {
            this.resources = [...this.resources, ...transformedList];
          }
          
          this.total = total;
          this.hasMore = this.resources.length < total;
        }
      } catch (error) {
        console.error('加载资源列表失败:', error);
        uni.showToast({
          title: '加载资源列表失败',
          icon: 'none'
        });
      } finally {
        this.loading = false;
      }
    },
    // 格式化文件大小
    formatFileSize(bytes) {
      if (bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
    },
    handleSearchInput(e) {
      this.searchTerm = e.detail.value;
      // 可以在这里实现防抖搜索
    },
    selectSubject(subject) {
      this.selectedSubject = subject;
      if (subject === '全部') {
        this.selectedSubjectValue = null;
      } else {
        const subjectItem = this.subjects.find(item => item.label === subject);
        this.selectedSubjectValue = subjectItem ? subjectItem.value : null;
      }
      // 不需要重新加载资源，前端筛选即可
      // this.pageNum = 1;
      // this.loadResources();
    },
    selectGrade(grade) {
      this.selectedGrade = grade;
      if (grade === '全部') {
        this.selectedGradeValue = null;
      } else {
        const gradeItem = this.grades.find(item => item.label === grade);
        this.selectedGradeValue = gradeItem ? gradeItem.value : null;
      }
      // 不需要重新加载资源，前端筛选即可
      // this.pageNum = 1;
      // this.loadResources();
    },
    selectType(type) {
      this.selectedType = type;
      // 不需要重新加载资源，前端筛选即可
      // this.pageNum = 1;
      // this.loadResources();
    },
    toggleFilters() {
      this.showFilters = !this.showFilters;
    },
    toggleViewMode() {
      this.viewMode = this.viewMode === 'grid' ? 'list' : 'grid';
      // 保存用户偏好到本地存储
      uni.setStorageSync('resourceViewMode', this.viewMode);
    },
    handleResourceClick(resource) {
      console.log('点击资源:', resource);
      if (this.onSelectResource) {
        this.onSelectResource(resource);
      } else {
        // 跳转到详情页
        uni.navigateTo({
          url: `/pages/explore/DetailView?resourceId=${resource.id}`
        });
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
.explore-view {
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
  gap: 32rpx;
}

/* Search Section */
.search-section {
  position: sticky;
  top: 0;
  z-index: 30;
  background-color: #f9fafb;
  margin: -40rpx -40rpx 0;
  padding-left: 40rpx;
  padding-right: 40rpx;
  padding-bottom: 32rpx;
  /* 适配安全区域，避免被状态栏和摄像头遮挡 */
  /* 微信小程序中，状态栏高度通常是 44px (88rpx)，刘海屏会更高 */
  /* 使用固定值确保不被遮挡，大多数设备的状态栏高度在 44-88px 之间 */
  padding-top: 100rpx; /* 16rpx 基础 + 88rpx 状态栏高度，确保不被遮挡 */
}

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 24rpx;
  top: 50%;
  transform: translateY(-50%);
  font-size: 40rpx;
  z-index: 1;
}

.search-input {
  width: 100%;
  padding-left: 80rpx;
  padding-right: 32rpx;
  padding-top: 24rpx;
  padding-bottom: 24rpx;
  border-radius: 32rpx;
  border: 2rpx solid #e5e7eb;
  background-color: #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  font-size: 28rpx;
  
  &:focus {
    border-color: #60a5fa;
    box-shadow: 0 0 0 4rpx rgba(96, 165, 250, 0.1);
  }
}

.quick-filter {
  margin-top: 32rpx;
  white-space: nowrap;
  width: 100%;
  
  &:first-of-type {
    margin-top: 32rpx;
  }
  
  &:not(:first-of-type) {
    margin-top: 24rpx;
  }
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
}

.filter-button-active {
  background-color: #2563eb;
  color: #fff;
  border-color: #2563eb;
}

.filter-text {
  font-size: 28rpx;
  font-weight: 700;
}

/* Filter Controls */
.filter-controls {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-count {
  font-size: 28rpx;
  color: #6b7280;
}

.count-number {
  color: #2563eb;
  font-weight: 900;
}

.control-buttons {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.view-toggle {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  color: #4b5563;
  background-color: #fff;
  border: 2rpx solid #e5e7eb;
  padding: 12rpx 24rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.view-icon {
  font-size: 32rpx;
}

.view-label {
  font-size: 28rpx;
  font-weight: 700;
}

.filter-toggle {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 28rpx;
  color: #4b5563;
  background-color: #fff;
  border: 2rpx solid #e5e7eb;
  padding: 12rpx 24rpx;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.filter-icon {
  font-size: 32rpx;
}

.filter-label {
  font-size: 28rpx;
  font-weight: 700;
}

/* Filter Panel */
.filter-panel {
  background-color: #fff;
  border: 2rpx solid #e5e7eb;
  border-radius: 32rpx;
  padding: 32rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 32rpx;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-20rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.filter-group-title {
  font-size: 24rpx;
  font-weight: 900;
  color: #9ca3af;
  text-transform: uppercase;
  letter-spacing: 2rpx;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.filter-option {
  padding: 8rpx 24rpx;
  border-radius: 16rpx;
  font-size: 24rpx;
  border: 2rpx solid #e5e7eb;
  background-color: #fff;
  color: #4b5563;
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.95);
  }
}

.filter-option-active {
  background-color: #dbeafe;
  border-color: #2563eb;
  color: #2563eb;
}

.option-text {
  font-size: 24rpx;
  font-weight: 700;
}

/* Results Grid */
.results-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 32rpx;
}

.empty-results {
  grid-column: 1 / -1;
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

/* Results List */
.results-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.resource-list-item {
  background-color: #fff;
  border-radius: 24rpx;
  padding: 20rpx 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  border: 2rpx solid #f3f4f6;
  transition: all 0.2s;
  
  &:active {
    border-color: #dbeafe;
    transform: scale(0.98);
    box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.08);
  }
}

.list-item-content {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 10rpx;
  justify-content: flex-start;
}

.list-item-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.list-item-title {
  flex: 1;
  font-size: 28rpx;
  font-weight: 900;
  color: #1f2937;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  word-break: break-word;
  min-height: 1.5em;
  max-height: 4.5em; /* 最多3行的高度 */
}

.list-item-badge {
  padding: 4rpx 12rpx;
  border-radius: 12rpx;
  font-size: 20rpx;
  font-weight: 900;
  flex-shrink: 0;
}

.free-badge {
  background-color: #dcfce7;
  color: #16a34a;
  border: 2rpx solid #86efac;
}

.points-badge {
  background-color: #fef3c7;
  color: #d97706;
  border: 2rpx solid #fde68a;
}

.badge-text {
  font-size: 20rpx;
}

.list-item-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8rpx;
  margin-top: 4rpx;
}

.list-tag {
  padding: 4rpx 12rpx;
  border-radius: 12rpx;
  font-size: 20rpx;
  font-weight: 700;
  border: 1rpx solid;
}

.tag-grade {
  background-color: #dbeafe;
  color: #2563eb;
  border-color: #93c5fd;
}

.tag-subject {
  background-color: #fce7f3;
  color: #db2777;
  border-color: #f9a8d4;
}

.tag-type {
  background-color: #f3f4f6;
  color: #6b7280;
  border-color: #d1d5db;
}

.list-item-footer {
  display: flex;
  align-items: center;
  gap: 16rpx;
  font-size: 22rpx;
  color: #9ca3af;
  margin-top: 4rpx;
}

.list-item-count {
  font-weight: 700;
}

.list-item-size {
  font-weight: 500;
}
</style>


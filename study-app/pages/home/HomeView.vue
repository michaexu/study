<template>
  <view class="home-view">
    <!-- Welcome & Grade -->
    <view class="welcome-section">
      <view class="welcome-header">
        <view class="welcome-text-wrapper">
          <text class="welcome-title">早上好，小伙伴! 👋</text>
          <text class="welcome-subtitle">今天也要一起加油学习哦~</text>
        </view>
        <view class="avatar-wrapper">
          <view class="avatar-container">
            <image 
              src="https://api.dicebear.com/7.x/adventurer/svg?seed=Lucky" 
              class="avatar-image"
              mode="aspectFill"
            />
          </view>
          <view class="level-badge">L3</view>
        </view>
      </view>
      
      <scroll-view class="grade-scroll" scroll-x="true" show-scrollbar="false">
        <view class="grade-list">
          <view 
            v-for="(grade, index) in availableGrades" 
            :key="index"
            class="grade-button"
            :class="selectedGrade === grade ? 'grade-button-active' : ''"
            @click="selectGrade(grade)"
          >
            <text class="grade-text">{{ grade }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- Cartoon Banner -->
    <view v-if="featuredBanner" class="banner-section">
      <view class="banner-content">
        <view v-if="featuredBanner.badgeText" class="banner-badge">{{ featuredBanner.badgeText }}</view>
        <text class="banner-title">{{ featuredBanner.title || '期中宝典大公开' }}</text>
        <text class="banner-subtitle">{{ featuredBanner.subtitle || '全场精品试卷 0 积分领取!' }}</text>
        <view class="banner-button" @click.stop="handleBannerClick">
          <text class="banner-button-text">{{ featuredBanner.buttonText || '立即抢购' }}</text>
        </view>
      </view>
      <view class="banner-decoration banner-rocket">🚀</view>
      <view class="banner-decoration banner-star">⭐</view>
    </view>

    <!-- Recommended for you -->
    <view class="section">
      <view class="section-header">
        <view class="section-title-wrapper">
          <view class="section-icon section-icon-yellow">👑</view>
          <text class="section-title">今日宝藏</text>
        </view>
        <view 
          v-if="showRefreshButton" 
          class="refresh-button"
          @click="refreshTreasures"
        >
          <text class="refresh-button-text">换一批</text>
          <text class="refresh-icon">🔄</text>
        </view>
      </view>
      <view class="resource-grid">
        <ResourceCard 
          v-for="resource in displayedTreasures" 
          :key="resource.id"
          :resource="resource"
          @click="handleResourceClick"
        />
        <view v-if="filteredResources.length === 0" class="empty-state">
          <text class="empty-icon">🎈</text>
          <text class="empty-text">该年级还没有宝藏，快去求助吧!</text>
        </view>
      </view>
    </view>

    <!-- Trending Section -->
    <view class="trending-section">
      <view class="section-header">
        <view class="section-icon section-icon-pink">✨</view>
        <text class="section-title">大家都在看</text>
      </view>
      <view class="trending-list">
        <view 
          v-for="(resource, index) in trendingResources" 
          :key="resource.id"
          class="trending-item"
          @click="handleResourceClick(resource)"
        >
          <view class="trending-rank">{{ index + 1 }}</view>
          <image 
            :src="resource.previewUrl" 
            :alt="resource.title"
            class="trending-image"
            mode="aspectFill"
          />
          <view class="trending-content">
            <text class="trending-title">{{ resource.title }}</text>
            <view class="trending-footer">
              <text class="trending-count">{{ resource.downloadCount }}次寻宝</text>
              <text class="trending-points">{{ resource.pointsRequired }}⚡</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 百度网盘信息弹窗 -->
    <view v-if="showBaiduInfoModal" class="modal-overlay" @click="closeBaiduInfoModal">
      <view class="modal-content" @click.stop>
        <view class="modal-header">
          <text class="modal-title">资源获取成功</text>
          <view class="modal-close" @click="closeBaiduInfoModal">✕</view>
        </view>
        <view class="modal-body">
          <view v-if="baiduInfo" class="baidu-info">
            <view class="info-item">
              <text class="info-label">资源名称：</text>
              <text class="info-value">{{ baiduInfo.title }}</text>
            </view>
            <view class="info-item">
              <text class="info-label">扣除积分：</text>
              <text class="info-value points-deducted">-{{ baiduInfo.pointsDeducted }} ⚡</text>
            </view>
            <view class="info-item">
              <text class="info-label">剩余积分：</text>
              <text class="info-value points-remaining">{{ baiduInfo.remainingPoints }} ⚡</text>
            </view>
            <view class="divider"></view>
            <view class="baidu-link-section">
              <view class="link-header">
                <text class="link-label">百度网盘链接</text>
                <view class="copy-button" @click="copyBaiduLink">
                  <text class="copy-icon">📋</text>
                  <text class="copy-text">复制</text>
                </view>
              </view>
              <view class="link-content">{{ baiduInfo.baiduShareUrl }}</view>
            </view>
            <view class="baidu-code-section">
              <view class="code-header">
                <text class="code-label">提取码</text>
                <view class="copy-button" @click="copyExtractCode">
                  <text class="copy-icon">📋</text>
                  <text class="copy-text">复制</text>
                </view>
              </view>
              <view class="code-content">{{ baiduInfo.baiduExtractCode }}</view>
            </view>
          </view>
        </view>
        <view class="modal-footer">
          <view class="modal-button" @click="closeBaiduInfoModal">
            <text class="modal-button-text">知道了</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部导航栏 -->
    <BottomNav :currentTab="currentTab" @change="handleTabChange" />
  </view>
</template>

<script>
import { GRADES, getGradesByEducationLevel, MOCK_RESOURCES } from '@/utils/constants.js';
import ResourceCard from '@/components/ResourceCard.vue';
import BottomNav from '@/components/BottomNav.vue';
import { request } from '@/utils/request.js';

export default {
  name: 'HomeView',
  components: {
    ResourceCard,
    BottomNav
  },
  props: {
    onSelectResource: {
      type: Function,
      default: null
    },
    isBackground: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      GRADES,
      selectedGrade: null,
      resources: [], // 从数据库获取的资源列表
      userEducationLevel: '小学', // 用户选择的学段，默认小学
      grades: [], // 年级字典数据
      subjects: [], // 科目字典数据
      gradeMap: {}, // 年级映射：value -> label
      gradeReverseMap: {}, // 年级反向映射：label -> value
      subjectMap: {}, // 科目映射：value -> label
      loading: false, // 加载状态
      pageNum: 1,
      pageSize: 50, // 首页加载更多资源
      treasureDisplayCount: 4, // 每次显示的宝藏数量
      treasureShuffleSeed: 0, // 用于打乱资源的种子
      featuredBanner: null, // 重点资源横幅推荐
      showBaiduInfoModal: false, // 显示百度网盘信息弹窗
      baiduInfo: null, // 百度网盘信息
      currentTab: 'home', // 当前选中的 tab
      isBannerProcessing: false, // 是否正在处理横幅点击
      userEducationLevelLoaded: false // 是否已加载用户学段信息
    };
  },
  computed: {
    // 根据用户学段筛选的年级列表
    availableGrades() {
      // 确保 userEducationLevel 有值
      const educationLevel = this.userEducationLevel || '小学';
      const grades = getGradesByEducationLevel(educationLevel);
      return grades;
    },
    filteredResources() {
      // 防御性检查：如果没有资源数据，返回空数组
      if (!this.resources || this.resources.length === 0) {
        return [];
      }
      
      // 如果没有选中年级或可用年级列表为空，返回空数组
      // 注意：不在计算属性中修改 selectedGrade，避免副作用
      if (!this.selectedGrade || !this.availableGrades || this.availableGrades.length === 0) {
        return [];
      }
      
      // 将选中的年级标签转换为字典值，然后与资源的原始grade值比较
      const selectedGradeValue = this.gradeReverseMap[this.selectedGrade] || this.selectedGrade;
      
      const filtered = this.resources.filter((r) => {
        if (!r) return false;
        
        // 如果资源有 gradeValue，使用它；否则使用 grade（可能是标签或值）
        const resourceGradeValue = r.gradeValue || r.grade;
        
        // 多种匹配方式，提高容错性
        const match1 = resourceGradeValue == selectedGradeValue; // 数值匹配
        const match2 = r.grade === this.selectedGrade; // 标签匹配
        const match3 = resourceGradeValue === this.selectedGrade; // 直接匹配
        const match4 = r.grade === selectedGradeValue; // 反向匹配
        
        return match1 || match2 || match3 || match4;
      });
      
      return filtered;
    },
    // 显示的宝藏资源（打乱后取前N个）
    displayedTreasures() {
      if (this.filteredResources.length === 0) {
        return [];
      }
      
      // 创建一个打乱后的副本
      const shuffled = [...this.filteredResources];
      
      // 使用种子进行伪随机打乱，确保每次换一批时顺序不同
      const seed = this.treasureShuffleSeed || Date.now();
      let currentSeed = seed;
      
      // 简单的伪随机数生成器
      const random = () => {
        currentSeed = (currentSeed * 9301 + 49297) % 233280;
        return currentSeed / 233280;
      };
      
      // Fisher-Yates 洗牌算法
      for (let i = shuffled.length - 1; i > 0; i--) {
        const j = Math.floor(random() * (i + 1));
        [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
      }
      
      // 返回前N个
      return shuffled.slice(0, this.treasureDisplayCount);
    },
    // 是否显示换一批按钮
    showRefreshButton() {
      return this.filteredResources.length > this.treasureDisplayCount;
    },
    trendingResources() {
      // 按下载量排序，取前3个
      return [...this.resources]
        .sort((a, b) => (b.downloadCount || 0) - (a.downloadCount || 0))
        .slice(0, 3);
    }
  },
  created() {
    console.log('[HomeView.created] 🚀 组件创建, isBackground:', this.isBackground);
    
    // 无论是背景模式还是非背景模式，都先尝试加载用户学段信息（至少从缓存）
    console.log('[HomeView.created] 📋 尝试从缓存加载用户学段信息');
    this.loadUserEducationLevelFromCache().then(async () => {
      console.log('[HomeView.created] ✅ 缓存加载完成, educationLevel:', this.userEducationLevel);
      this.userEducationLevelLoaded = true;
      
      // 确保设置默认年级（在加载模拟数据之前）
      await this.$nextTick();
      this.setDefaultGrade();
      
      // 如果是背景模式，在加载学段信息后再加载模拟数据
      if (this.isBackground) {
        console.log('[HomeView.created] 🎭 背景模式，加载模拟数据（使用已加载的学段信息）');
        this.loadMockData();
      }
    }).catch(async (error) => {
      console.error('[HomeView.created] ❌ 缓存加载失败:', error);
      // 即使失败也要设置默认值
      this.userEducationLevel = '小学';
      this.userEducationLevelLoaded = true;
      console.log('[HomeView.created] ⚠️ 使用默认值: 小学');
      
      // 确保设置默认年级
      await this.$nextTick();
      this.setDefaultGrade();
      
      // 如果是背景模式，使用默认值后加载模拟数据
      if (this.isBackground) {
        console.log('[HomeView.created] 🎭 背景模式，加载模拟数据（使用默认值）');
        this.loadMockData();
      }
    });
  },
  async onLoad() {
    console.log('[HomeView.onLoad] 📄 页面加载, isBackground:', this.isBackground);
    
    if (this.isBackground) {
      console.log('[HomeView.onLoad] 🎭 背景模式，跳过加载');
      return;
    }
    
    try {
      console.log('[HomeView.onLoad] 🔄 开始加载页面数据');
      
      // 先加载字典数据
      console.log('[HomeView.onLoad] 📚 步骤1: 加载字典数据');
      await this.loadDictData();
      
      // 然后加载用户学段信息（从服务器获取最新信息，即使 created 中已加载缓存）
      console.log('[HomeView.onLoad] 👤 步骤2: 加载用户学段信息（从服务器）');
      await this.loadUserEducationLevel();
      this.userEducationLevelLoaded = true;
      console.log('[HomeView.onLoad] ✅ 用户学段信息加载完成, educationLevel:', this.userEducationLevel);
      
      // 加载横幅推荐
      console.log('[HomeView.onLoad] 🎨 步骤3: 加载横幅推荐');
      await this.loadFeaturedBanner();
      
      // 最后加载资源数据
      console.log('[HomeView.onLoad] 📦 步骤4: 加载资源数据');
      await this.loadResources();
      
      console.log('[HomeView.onLoad] ✅ 所有数据加载完成');
    } catch (error) {
      console.error('[HomeView.onLoad] ❌ 加载数据失败:', error);
      // 确保即使出错也要标记已尝试加载
      this.userEducationLevelLoaded = true;
    }
  },
  async mounted() {
    console.log('[HomeView.mounted] 🔧 组件挂载, isBackground:', this.isBackground, 'userEducationLevelLoaded:', this.userEducationLevelLoaded);
    
    // 如果不是背景模式，确保用户学段信息已加载
    if (!this.isBackground) {
      // 如果用户学段信息还没有加载，先加载它
      if (!this.userEducationLevelLoaded) {
        console.log('[HomeView.mounted] ⚠️ 用户学段信息未加载，开始加载');
        try {
          console.log('[HomeView.mounted] 📚 加载字典数据');
          await this.loadDictData();
          console.log('[HomeView.mounted] 👤 加载用户学段信息（从服务器）');
          await this.loadUserEducationLevel();
          this.userEducationLevelLoaded = true;
          console.log('[HomeView.mounted] ✅ 用户学段信息加载成功, educationLevel:', this.userEducationLevel);
        } catch (error) {
          console.error('[HomeView.mounted] ❌ 加载用户学段信息失败:', error);
          // 即使失败也要从缓存加载
          console.log('[HomeView.mounted] 🔄 fallback 到缓存加载');
          await this.loadUserEducationLevelFromCache();
          this.userEducationLevelLoaded = true;
          console.log('[HomeView.mounted] ✅ 从缓存加载完成, educationLevel:', this.userEducationLevel);
        }
      } else {
        console.log('[HomeView.mounted] ✓ 用户学段信息已加载, educationLevel:', this.userEducationLevel);
      }
      
      // 如果资源未加载，执行完整初始化
      if (this.resources.length === 0 && !this.loading) {
        console.log('[HomeView.mounted] 📦 资源未加载，执行完整初始化');
        this.initPage();
      } else {
        console.log('[HomeView.mounted] ✓ 资源已加载或正在加载中');
      }
    } else {
      console.log('[HomeView.mounted] 🎭 背景模式，跳过加载');
    }
  },
  watch: {
    isBackground(newVal) {
      console.log('[HomeView.watch.isBackground] 🔄 背景模式状态变化:', { oldVal: this.isBackground, newVal });
      
      if (!newVal) {
        console.log('[HomeView.watch.isBackground] 🔓 切换到前台模式，开始加载真实数据');
        // 切换到前台时，立即尝试加载用户信息（包括学段）
        this.loadUserEducationLevel().then(() => {
          console.log('[HomeView.watch.isBackground] ✅ 用户学段信息加载成功, educationLevel:', this.userEducationLevel);
          this.userEducationLevelLoaded = true;
          this.initPage();
        }).catch((error) => {
          console.error('[HomeView.watch.isBackground] ❌ 加载用户学段信息失败:', error);
          // 即使失败也要从缓存加载
          console.log('[HomeView.watch.isBackground] 🔄 fallback 到缓存加载');
          this.loadUserEducationLevelFromCache().then(() => {
            console.log('[HomeView.watch.isBackground] ✅ 从缓存加载成功, educationLevel:', this.userEducationLevel);
            this.userEducationLevelLoaded = true;
            this.initPage();
          }).catch((cacheError) => {
            console.error('[HomeView.watch.isBackground] ❌ 缓存加载也失败:', cacheError);
            this.userEducationLevel = '小学';
            this.userEducationLevelLoaded = true;
            console.log('[HomeView.watch.isBackground] ⚠️ 使用默认值: 小学');
            this.initPage();
          });
        });
      } else {
        console.log('[HomeView.watch.isBackground] 🔒 切换到背景模式');
      }
    }
  },
  async onShow() {
    console.log('[HomeView.onShow] 👁️ 页面显示, isBackground:', this.isBackground);
    
    if (this.isBackground) {
      console.log('[HomeView.onShow] 🎭 背景模式，跳过加载');
      return;
    }
    
    try {
      // 每次页面显示时也重新加载一次，以防用户在其他页面修改了学段或新增了资源
      console.log('[HomeView.onShow] 🔄 重新加载数据（确保数据最新）');
      console.log('[HomeView.onShow] 👤 步骤1: 重新加载用户学段信息');
      await this.loadUserEducationLevel();
      this.userEducationLevelLoaded = true;
      console.log('[HomeView.onShow] ✅ 用户学段信息加载完成, educationLevel:', this.userEducationLevel);
      
      console.log('[HomeView.onShow] 🎨 步骤2: 重新加载横幅推荐');
      await this.loadFeaturedBanner();
      
      console.log('[HomeView.onShow] 📦 步骤3: 重新加载资源数据');
      await this.loadResources();
      
      console.log('[HomeView.onShow] ✅ 所有数据重新加载完成');
    } catch (error) {
      console.error('[HomeView.onShow] ❌ 加载数据失败:', error);
      // 确保即使出错也要标记已加载
      if (!this.userEducationLevelLoaded) {
        console.log('[HomeView.onShow] 🔄 fallback 到缓存加载用户学段信息');
        await this.loadUserEducationLevelFromCache();
        this.userEducationLevelLoaded = true;
        console.log('[HomeView.onShow] ✅ 从缓存加载完成, educationLevel:', this.userEducationLevel);
      }
    }
  },
  methods: {
    // 初始化页面数据
    async initPage() {
      console.log('[HomeView.initPage] 🔄 开始初始化页面, isBackground:', this.isBackground, 'userEducationLevelLoaded:', this.userEducationLevelLoaded);
      
      if (this.isBackground) {
        console.log('[HomeView.initPage] 🎭 背景模式，跳过初始化');
        return;
      }
      
      try {
        // 先加载字典数据
        console.log('[HomeView.initPage] 📚 步骤1: 加载字典数据');
        await this.loadDictData();
        
        // 然后加载用户学段信息（如果还未加载）
        if (!this.userEducationLevelLoaded) {
          console.log('[HomeView.initPage] 👤 步骤2: 加载用户学段信息（从服务器）');
          await this.loadUserEducationLevel();
          this.userEducationLevelLoaded = true;
          console.log('[HomeView.initPage] ✅ 用户学段信息加载完成, educationLevel:', this.userEducationLevel);
        } else {
          console.log('[HomeView.initPage] ✓ 步骤2: 用户学段信息已加载, educationLevel:', this.userEducationLevel);
        }
        
        // 加载横幅推荐
        console.log('[HomeView.initPage] 🎨 步骤3: 加载横幅推荐');
        await this.loadFeaturedBanner();
        
        // 最后加载资源数据
        console.log('[HomeView.initPage] 📦 步骤4: 加载资源数据');
        await this.loadResources();
        
        // 确保默认年级已设置（loadResources 中已经设置，这里作为保险）
        if (!this.selectedGrade && this.availableGrades.length > 0) {
          console.log('[HomeView.initPage] ⚠️ 资源加载后年级仍未设置，强制设置默认年级');
          this.setDefaultGrade();
        }
        
        console.log('[HomeView.initPage] ✅ 页面初始化完成');
      } catch (error) {
        console.error('[HomeView.initPage] ❌ 初始化页面失败:', error);
        // 确保即使出错也标记已尝试加载用户学段信息
        if (!this.userEducationLevelLoaded) {
          console.log('[HomeView.initPage] 🔄 fallback 到缓存加载用户学段信息');
          await this.loadUserEducationLevelFromCache();
          this.userEducationLevelLoaded = true;
          console.log('[HomeView.initPage] ✅ 从缓存加载完成, educationLevel:', this.userEducationLevel);
        }
      }
    },
    // 加载重点资源横幅推荐
    async loadFeaturedBanner() {
      if (!this.userEducationLevel) {
        return;
      }
      
      try {
        const response = await request({
          url: '/api/v1/featured-banner/by-education-level',
          method: 'GET',
          params: {
            educationLevel: this.userEducationLevel
          }
        });
        
        console.log('[loadFeaturedBanner] API响应:', response);
        console.log('[loadFeaturedBanner] response.data:', response.data);
        console.log('[loadFeaturedBanner] response.data.resourceIds:', response.data?.resourceIds);
        console.log('[loadFeaturedBanner] response.data.resourceIds 类型:', typeof response.data?.resourceIds);
        console.log('[loadFeaturedBanner] response.data.resourceIds 是否为数组:', Array.isArray(response.data?.resourceIds));
        
        if (response.code === '00000' && response.data) {
          this.featuredBanner = response.data;
          console.log('[loadFeaturedBanner] 赋值后的 featuredBanner:', this.featuredBanner);
          console.log('[loadFeaturedBanner] 原始数据 resourceIds:', this.featuredBanner.resourceIds);
          console.log('[loadFeaturedBanner] resourceIds 类型:', typeof this.featuredBanner.resourceIds);
          console.log('[loadFeaturedBanner] resourceIds 是否为数组:', Array.isArray(this.featuredBanner.resourceIds));
          
          // 确保 resourceIds 是数组格式
          if (this.featuredBanner.resourceIds && !Array.isArray(this.featuredBanner.resourceIds)) {
            // 如果是字符串，转换为数组
            const ids = String(this.featuredBanner.resourceIds).split(',').map(id => {
              const num = parseInt(id.trim());
              return isNaN(num) ? null : num;
            }).filter(id => id !== null);
            this.featuredBanner.resourceIds = ids.length > 0 ? ids : null;
            console.log('[loadFeaturedBanner] 转换后的 resourceIds:', this.featuredBanner.resourceIds);
          }
          
          // 如果没有百度网盘链接，不显示横幅
          if (!this.featuredBanner.baiduShareUrl) {
            console.log('[loadFeaturedBanner] ⚠️ 没有百度网盘链接，不显示横幅');
            this.featuredBanner = null;
            return;
          }
          
          console.log('[loadFeaturedBanner] ✓ 横幅加载成功:', this.featuredBanner);
        } else {
          console.log('[loadFeaturedBanner] ⚠️ 没有找到横幅数据');
          this.featuredBanner = null;
        }
      } catch (error) {
        console.error('[loadFeaturedBanner] ❌ 加载横幅失败:', error);
        this.featuredBanner = null;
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
          // 构建年级映射：value -> label 和 label -> value
          this.grades.forEach(item => {
            this.gradeMap[item.value] = item.label;
            this.gradeReverseMap[item.label] = item.value;
          });
        }

        // 加载科目字典
        const subjectResponse = await request({
          url: '/api/v1/dicts/subject/items',
          method: 'GET'
        });
        if (subjectResponse.code === '00000' && subjectResponse.data) {
          this.subjects = subjectResponse.data;
          // 构建科目映射：value -> label
          this.subjects.forEach(item => {
            this.subjectMap[item.value] = item.label;
          });
        }
      } catch (error) {
        // 静默处理错误
      }
    },
    // 加载资源列表
    async loadResources() {
      if (this.loading) {
        return;
      }
      
      this.loading = true;
      try {
        const response = await request({
          url: '/api/v1/resources/page',
          method: 'GET',
          params: {
            pageNum: this.pageNum,
            pageSize: this.pageSize,
            status: 1 // 只获取上架的资源
          }
        });
        
        if (response.code === '00000' && response.data) {
          const list = response.data.list || [];
          const total = response.data.total || 0;
          
          // 转换数据格式，将数字ID转换为字典标签，同时保留原始值用于筛选
          const transformedList = list.map((item) => {
            const gradeLabel = this.gradeMap[item.grade] || item.grade;
            const subjectLabel = this.subjectMap[item.subject] || item.subject;
            return {
              ...item,
              id: String(item.id),
              grade: gradeLabel, // 显示用的标签
              gradeValue: item.grade, // 原始值，用于筛选匹配
              subject: subjectLabel, // 显示用的标签
              subjectValue: item.subject, // 原始值，用于筛选
              previewUrl: item.previewUrl || `https://picsum.photos/seed/resource${item.id}/800/1000`,
              downloadCount: item.downloadCount || 0,
              pointsRequired: item.pointsRequired || 0,
              fileSize: this.formatFileSize(item.fileSize || 0),
              // 兼容 ResourceCard 组件需要的字段
              tags: [],
              uploader: item.uploadUserName || '未知用户',
              uploadDate: item.createTime || ''
            };
          });
          
          this.resources = transformedList;
          
          console.log('[loadResources] ✅ 资源数据加载完成，数量:', transformedList.length);
          
          // 分析资源中的年级分布
          const gradeDistribution = {};
          transformedList.forEach(item => {
            const grade = item.grade || item.gradeValue;
            gradeDistribution[grade] = (gradeDistribution[grade] || 0) + 1;
            // 同时记录 gradeValue 的分布
            if (item.gradeValue && item.gradeValue !== grade) {
              gradeDistribution[item.gradeValue] = (gradeDistribution[item.gradeValue] || 0) + 1;
            }
          });
          
          console.log('[loadResources] 📊 年级分布:', gradeDistribution);
          console.log('[loadResources] 🎯 当前选中年级:', this.selectedGrade);
          console.log('[loadResources] 📋 可用年级列表:', this.availableGrades);
          
          // 确保在资源加载完成后，设置正确的默认年级
          // 优先选择当前学段中有资源的年级
          let selectedGradeFound = false;
          
          // 如果还没有选中年级，或者选中的年级不在可用列表中
          if (!this.selectedGrade || !this.availableGrades.includes(this.selectedGrade)) {
            console.log('[loadResources] 🔍 年级未设置或无效，开始查找有资源的年级');
            // 优先选择当前学段中有资源的年级
            for (const grade of this.availableGrades) {
              const gradeValue = this.gradeReverseMap[grade] || grade;
              if (gradeDistribution[grade] > 0 || gradeDistribution[gradeValue] > 0) {
                this.selectedGrade = grade;
                selectedGradeFound = true;
                console.log('[loadResources] ✅ 找到有资源的年级:', grade);
                break;
              }
            }
            // 如果当前学段没有资源，选择第一个年级
            if (!selectedGradeFound && this.availableGrades.length > 0) {
              this.selectedGrade = this.availableGrades[0];
              console.log('[loadResources] ⚠️ 当前学段没有资源，选择第一个年级:', this.selectedGrade);
            }
          } else {
            // 检查当前选中的年级是否有资源
            const currentGradeValue = this.gradeReverseMap[this.selectedGrade] || this.selectedGrade;
            const hasResources = gradeDistribution[this.selectedGrade] > 0 || gradeDistribution[currentGradeValue] > 0;
            console.log('[loadResources] 🔍 检查当前选中年级是否有资源:', {
              selectedGrade: this.selectedGrade,
              currentGradeValue: currentGradeValue,
              hasResources: hasResources
            });
            
            if (!hasResources) {
              console.log('[loadResources] ⚠️ 当前选中年级没有资源，尝试查找其他有资源的年级');
              // 尝试在当前学段中找到有资源的年级
              for (const grade of this.availableGrades) {
                const gradeValue = this.gradeReverseMap[grade] || grade;
                if (gradeDistribution[grade] > 0 || gradeDistribution[gradeValue] > 0) {
                  this.selectedGrade = grade;
                  console.log('[loadResources] ✅ 切换到有资源的年级:', grade);
                  break;
                }
              }
            } else {
              console.log('[loadResources] ✓ 当前选中年级有资源，保持不变');
            }
          }
          
          // 使用 $nextTick 确保响应式更新
          await this.$nextTick();
          
          // 再次验证筛选结果
          const filteredCount = this.filteredResources.length;
          console.log('[loadResources] 📊 筛选后的资源数量:', filteredCount);
          
          // 初始化宝藏打乱种子
          if (this.treasureShuffleSeed === 0) {
            this.treasureShuffleSeed = Date.now();
          }
          
          console.log('[loadResources] ✅ 资源加载和年级设置完成，最终选中年级:', this.selectedGrade, '筛选结果数量:', filteredCount);
        }
      } catch (error) {
        uni.showToast({
          title: '加载资源失败',
          icon: 'none'
        });
      } finally {
        this.loading = false;
      }
    },
    // 格式化文件大小
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + ' ' + sizes[i];
    },
    // 加载用户学段信息（从服务器获取最新信息）
    async loadUserEducationLevel() {
      console.log('[loadUserEducationLevel] 🔍 开始加载用户学段信息（从服务器）');
      
      // 先尝试从服务器获取最新的用户信息（使用 profile 接口，包含学段信息）
      try {
        console.log('[loadUserEducationLevel] 📡 请求 /api/v1/users/profile 接口');
        const profileResponse = await request({
          url: '/api/v1/users/profile',
          method: 'GET'
        });
        
        console.log('[loadUserEducationLevel] 📥 profile 接口响应:', {
          code: profileResponse.code,
          hasData: !!profileResponse.data,
          educationLevel: profileResponse.data?.educationLevel
        });
        
        if (profileResponse.code === '00000' && profileResponse.data) {
          const profileData = profileResponse.data;
          console.log('[loadUserEducationLevel] ✅ profile 数据获取成功, educationLevel:', profileData.educationLevel);
          
          // 同时获取基础用户信息（用于更新本地存储）
          try {
            console.log('[loadUserEducationLevel] 📡 请求 /api/v1/users/me 接口');
            const userResponse = await request({
              url: '/api/v1/users/me',
              method: 'GET'
            });
            
            console.log('[loadUserEducationLevel] 📥 users/me 接口响应:', {
              code: userResponse.code,
              hasData: !!userResponse.data
            });
            
            if (userResponse.code === '00000' && userResponse.data) {
              const userData = userResponse.data;
              // 更新本地存储的用户信息（包含学段信息）
              const userInfo = {
                id: userData.userId || profileData.id,
                userId: userData.userId || profileData.id,
                username: userData.username || profileData.username,
                nickname: userData.nickname || profileData.nickname || '微信用户',
                avatar: userData.avatar || profileData.avatar,
                roles: userData.roles || [],
                permissions: userData.perms || [],
                educationLevel: profileData.educationLevel || null // 从 profile 获取学段信息
              };
              
              console.log('[loadUserEducationLevel] 💾 保存用户信息到本地存储, educationLevel:', userInfo.educationLevel);
              uni.setStorageSync('userInfo', userInfo);
            } else {
              console.warn('[loadUserEducationLevel] ⚠️ users/me 接口返回异常, code:', userResponse.code);
            }
          } catch (userError) {
            console.error('[loadUserEducationLevel] ❌ 获取 users/me 失败:', userError);
            // 如果获取基础信息失败，至少保存 profile 中的学段信息
            const cachedUserInfo = uni.getStorageSync('userInfo') || {};
            cachedUserInfo.educationLevel = profileData.educationLevel || null;
            console.log('[loadUserEducationLevel] 💾 仅保存学段信息到缓存, educationLevel:', cachedUserInfo.educationLevel);
            uni.setStorageSync('userInfo', cachedUserInfo);
          }
          
          // 设置学段信息
          if (profileData.educationLevel) {
            this.userEducationLevel = profileData.educationLevel;
            console.log('[loadUserEducationLevel] ✅ 设置用户学段信息为:', this.userEducationLevel);
          } else {
            this.userEducationLevel = '小学';
            console.warn('[loadUserEducationLevel] ⚠️ profile 中没有学段信息，使用默认值: 小学');
          }
        } else {
          console.warn('[loadUserEducationLevel] ⚠️ profile 接口返回异常, code:', profileResponse.code, 'fallback 到缓存');
          // 如果服务器获取失败，使用本地存储
          await this.loadUserEducationLevelFromCache();
        }
      } catch (error) {
        console.error('[loadUserEducationLevel] ❌ API 调用失败:', error);
        console.log('[loadUserEducationLevel] 🔄 fallback 到缓存加载');
        // 如果API调用失败，使用本地存储的缓存
        await this.loadUserEducationLevelFromCache();
      }
      
      // 设置默认选中的年级
      console.log('[loadUserEducationLevel] 🎯 最终用户学段信息:', this.userEducationLevel);
      // 使用 $nextTick 确保学段信息更新后再设置默认年级
      await this.$nextTick();
      this.setDefaultGrade();
    },
    // 从本地缓存加载用户学段信息
    async loadUserEducationLevelFromCache() {
      console.log('[loadUserEducationLevelFromCache] 🔍 开始从缓存加载用户学段信息, isBackground:', this.isBackground);
      
      try {
        const userInfo = uni.getStorageSync('userInfo');
        console.log('[loadUserEducationLevelFromCache] 📦 从缓存读取 userInfo:', {
          hasUserInfo: !!userInfo,
          hasEducationLevel: !!(userInfo && userInfo.educationLevel),
          educationLevel: userInfo?.educationLevel
        });
        
        if (userInfo && userInfo.educationLevel) {
          this.userEducationLevel = userInfo.educationLevel;
          console.log('[loadUserEducationLevelFromCache] ✅ 从缓存成功加载学段信息:', this.userEducationLevel);
          
          // 在背景模式下，不加载字典数据（会在 loadMockData 中初始化）
          // 在非背景模式下，如果字典未初始化，才加载字典数据
          if (!this.isBackground && Object.keys(this.gradeReverseMap).length === 0) {
            console.log('[loadUserEducationLevelFromCache] 📚 非背景模式且 gradeReverseMap 未初始化，加载字典数据');
            await this.loadDictData(); // 紧急加载字典
            console.log('[loadUserEducationLevelFromCache] ✅ 字典数据加载完成');
          } else if (this.isBackground) {
            console.log('[loadUserEducationLevelFromCache] 🎭 背景模式，跳过字典加载（将在 loadMockData 中初始化）');
          } else {
            console.log('[loadUserEducationLevelFromCache] ✓ gradeReverseMap 已初始化，跳过字典加载');
          }
          return;
        }
        
        console.warn('[loadUserEducationLevelFromCache] ⚠️ 缓存中没有学段信息，使用默认值: 小学');
        this.userEducationLevel = '小学';
      } catch (e) {
        console.error('[loadUserEducationLevelFromCache] ❌ 从缓存加载失败:', e);
        console.warn('[loadUserEducationLevelFromCache] ⚠️ 使用默认值: 小学');
        this.userEducationLevel = '小学';
      }
      
      console.log('[loadUserEducationLevelFromCache] 🎯 最终学段信息:', this.userEducationLevel);
    },
    // 加载模拟数据（用于背景显示）
    loadMockData() {
      console.log('[loadMockData] 🎭 开始加载模拟数据, 当前学段信息:', this.userEducationLevel);
      
      // 确保学段信息有值（如果之前没有加载到，使用默认值）
      if (!this.userEducationLevel) {
        console.warn('[loadMockData] ⚠️ 学段信息为空，使用默认值: 小学');
        this.userEducationLevel = '小学';
      } else {
        console.log('[loadMockData] ✅ 使用已加载的学段信息:', this.userEducationLevel);
      }
      
      // 1. 初始化字典
      this.grades = GRADES.map((label, index) => ({ label, value: index + 1 }));
      this.grades.forEach(item => {
        this.gradeMap[item.value] = item.label;
        this.gradeReverseMap[item.label] = item.value;
      });
      console.log('[loadMockData] ✅ 字典数据初始化完成');
      
      // 2. 加载模拟资源
      this.resources = MOCK_RESOURCES.map(item => ({
        ...item,
        gradeValue: item.grade, // 模拟数据中grade直接是标签
        downloadCount: item.downloadCount || Math.floor(Math.random() * 1000),
        pointsRequired: item.pointsRequired || 0
      }));
      console.log('[loadMockData] ✅ 模拟资源加载完成, 数量:', this.resources.length);
      
      // 3. 模拟横幅
      this.featuredBanner = {
        title: '期中宝典大公开',
        subtitle: '全场精品试卷 0 积分领取!',
        buttonText: '立即抢购',
        badgeText: '限时',
        redirectType: 0
      };
      console.log('[loadMockData] ✅ 模拟横幅设置完成');
      
      // 4. 初始化种子
      this.treasureShuffleSeed = Date.now();
      
      // 5. 设置默认年级
      this.setDefaultGrade();
      
      console.log('[loadMockData] ✅ 模拟数据加载完成, 最终学段:', this.userEducationLevel, '选中年级:', this.selectedGrade);
    },
    // 设置默认选中的年级
    setDefaultGrade() {
      console.log('[setDefaultGrade] 🎯 开始设置默认年级, userEducationLevel:', this.userEducationLevel, 'selectedGrade:', this.selectedGrade);
      
      // 确保 userEducationLevel 有值
      if (!this.userEducationLevel) {
        console.warn('[setDefaultGrade] ⚠️ userEducationLevel 为空，使用默认值: 小学');
        this.userEducationLevel = '小学';
      }
      
      const grades = getGradesByEducationLevel(this.userEducationLevel);
      console.log('[setDefaultGrade] 📋 根据学段获取年级列表:', {
        educationLevel: this.userEducationLevel,
        grades: grades,
        gradesCount: grades.length
      });
      
      if (grades.length > 0) {
        // 如果当前选中的年级不在新学段的年级列表中，则重新选择第一个年级
        if (!this.selectedGrade || !grades.includes(this.selectedGrade)) {
          const oldSelectedGrade = this.selectedGrade;
          this.selectedGrade = grades[0];
          console.log('[setDefaultGrade] ✅ 设置默认年级:', {
            old: oldSelectedGrade,
            new: this.selectedGrade
          });
          
          // 使用 $nextTick 确保响应式更新
          this.$nextTick(() => {
            console.log('[setDefaultGrade] ✅ 响应式更新完成, selectedGrade:', this.selectedGrade);
            console.log('[setDefaultGrade] 📊 筛选后的资源数量:', this.filteredResources.length);
          });
        } else {
          console.log('[setDefaultGrade] ✓ 当前选中的年级有效，保持:', this.selectedGrade);
        }
      } else {
        console.warn('[setDefaultGrade] ⚠️ 该学段没有可用年级列表');
      }
    },
    selectGrade(grade) {
      this.selectedGrade = grade;
      // 切换年级时重置打乱种子，显示新的资源
      this.treasureShuffleSeed = Date.now();
    },
    // 换一批宝藏
    refreshTreasures() {
      // 更新种子以打乱顺序
      this.treasureShuffleSeed = Date.now();
      uni.showToast({
        title: '已刷新',
        icon: 'success',
        duration: 1000
      });
    },
    handleResourceClick(resource) {
      if (!resource || !resource.id) {
        uni.showToast({
          title: '资源信息错误',
          icon: 'none'
        });
        return;
      }
      
      if (this.onSelectResource) {
        this.onSelectResource(resource);
      } else {
        // 跳转到详情页
        uni.navigateTo({
          url: `/pages/explore/DetailView?resourceId=${resource.id}`
        });
      }
    },
    async handleBannerClick() {
      if (this.isBannerProcessing) return;
      
      if (!this.featuredBanner) {
        console.warn('[handleBannerClick] ⚠️ 横幅数据不存在');
        return;
      }
      
      // 检查是否有百度网盘链接
      if (!this.featuredBanner.baiduShareUrl) {
        console.warn('[handleBannerClick] ⚠️ 横幅没有百度网盘链接，执行跳转逻辑');
        this.handleBannerRedirect();
        return;
      }
      
      this.isBannerProcessing = true;
      const bannerId = this.featuredBanner.id;
      const pointsToDeduct = this.featuredBanner.pointsRequired || 100;
      
      try {
        // 先检查是否已经购买过
        const checkResponse = await request({
          url: '/api/v1/user-purchase-history/check',
          method: 'GET',
          params: {
            purchaseType: 'banner',
            relatedId: bannerId
          }
        });
        
        // 如果已购买过，直接显示信息
        if (checkResponse.code === '00000' && checkResponse.data) {
          const purchaseHistory = checkResponse.data;
          this.baiduInfo = {
            resourceId: purchaseHistory.relatedId,
            title: purchaseHistory.title,
            baiduShareUrl: purchaseHistory.baiduShareUrl,
            baiduExtractCode: purchaseHistory.baiduExtractCode,
            pointsDeducted: purchaseHistory.pointsDeducted,
            remainingPoints: 0 // 已购买时不显示剩余积分，或者可以从用户信息中获取
          };
          
          // 获取用户当前积分用于显示
          const userInfo = uni.getStorageSync('userInfo');
          if (userInfo && userInfo.points) {
            this.baiduInfo.remainingPoints = userInfo.points;
          }
          
          this.showBaiduInfoModal = true;
          return;
        }
        
        // 未购买过，需要扣除积分，弹出确认对话框
        uni.showModal({
          title: '确认扣除积分',
          content: `确定要扣除 ${pointsToDeduct} 积分获取资源吗？`,
          confirmText: '确定',
          cancelText: '取消',
          success: (res) => {
            if (res.confirm) {
              // 延迟执行，确保弹窗完全关闭
              setTimeout(() => {
                this.deductPointsAndGetBaiduInfo(bannerId, pointsToDeduct);
              }, 100);
            }
          }
        });
      } catch (error) {
        console.error('[handleBannerClick] 检查购买历史失败:', error);
        // 如果检查失败，仍然弹出确认对话框
        uni.showModal({
          title: '确认扣除积分',
          content: `确定要扣除 ${pointsToDeduct} 积分获取资源吗？`,
          confirmText: '确定',
          cancelText: '取消',
          success: (res) => {
            if (res.confirm) {
              // 延迟执行，确保弹窗完全关闭
              setTimeout(() => {
                this.deductPointsAndGetBaiduInfo(bannerId, pointsToDeduct);
              }, 100);
            }
          }
        });
      } finally {
        // 注意：如果是通过弹窗确认后的后续操作，这里的 finally 会在弹窗显示前或者弹窗显示时就执行完毕
        // 因为 uni.showModal 是异步（非阻塞）的 UI 调用（但 success 回调是异步的）
        // 不过对于 async handleBannerClick 来说，它执行到 uni.showModal 就结束了（如果没有 await modal）
        // 所以这里的 flag 释放可能过早。
        // 但对于 "防止双击" 来说，只要阻挡了最初的连续点击即可。
        // 用户点击后，await request 期间是锁住的。
        // 等弹出 modal 后，锁释放，用户可以再次点击，但此时 modal 已在。
        // 如果用户在 modal 上点击取消，再次点击 banner，应该允许。
        this.isBannerProcessing = false;
      }
    },
    // 处理横幅跳转（原有逻辑）
    handleBannerRedirect() {
      const redirectType = this.featuredBanner.redirectType || 1;
      
      switch (redirectType) {
        case 1:
          // 跳转到资源列表（筛选）
          const filterParams = this.featuredBanner.filterParams || {};
          const queryParts = [];
          
          // 构建查询参数（兼容小程序环境，不使用URLSearchParams）
          if (filterParams.grade) {
            queryParts.push(`grade=${encodeURIComponent(filterParams.grade)}`);
          }
          if (filterParams.subject) {
            queryParts.push(`subject=${encodeURIComponent(filterParams.subject)}`);
          }
          if (filterParams.type) {
            queryParts.push(`type=${encodeURIComponent(filterParams.type)}`);
          }
          if (filterParams.pointsRequired !== undefined) {
            queryParts.push(`pointsRequired=${encodeURIComponent(filterParams.pointsRequired)}`);
          }
          
          const queryString = queryParts.length > 0 ? '?' + queryParts.join('&') : '';
          uni.navigateTo({
            url: `/pages/explore/ExploreView${queryString}`
          });
          break;
          
        case 2:
          // 跳转到指定资源详情
          if (this.featuredBanner.targetResourceId) {
            uni.navigateTo({
              url: `/pages/explore/DetailView?resourceId=${this.featuredBanner.targetResourceId}`
            });
          }
          break;
          
        case 3:
          // 自定义链接
          if (this.featuredBanner.redirectUrl) {
            // 如果是外部链接，使用web-view或复制链接
            if (this.featuredBanner.redirectUrl.startsWith('http')) {
              // 小程序中可以使用web-view或复制链接
              uni.setClipboardData({
                data: this.featuredBanner.redirectUrl,
                success: () => {
                  uni.showToast({
                    title: '链接已复制',
                    icon: 'success'
                  });
                }
              });
            } else {
              // 内部页面跳转
              uni.navigateTo({
                url: this.featuredBanner.redirectUrl
              });
            }
          }
          break;
          
        default:
          break;
      }
    },
    // 扣除积分并获取百度网盘信息
    async deductPointsAndGetBaiduInfo(bannerId, points) {
      console.log('[deductPointsAndGetBaiduInfo] 开始扣除积分, bannerId:', bannerId, '前端传递的points:', points);
      
      try {
        const response = await request({
          url: `/api/v1/featured-banner/${bannerId}/deduct-points`,
          method: 'POST',
          params: {
            points: points
          }
        });
        
        console.log('[deductPointsAndGetBaiduInfo] 接口响应:', response);
        console.log('[deductPointsAndGetBaiduInfo] response.data:', response.data);
        
        if (response.code === '00000') {
          if (response.data) {
            console.log('[deductPointsAndGetBaiduInfo] 扣除的积分:', response.data.pointsDeducted);
            console.log('[deductPointsAndGetBaiduInfo] 剩余积分:', response.data.remainingPoints);
            
            this.baiduInfo = response.data;
            this.showBaiduInfoModal = true;
            
            // 更新用户信息中的积分
            const userInfo = uni.getStorageSync('userInfo');
            if (userInfo) {
              const oldPoints = userInfo.points;
              userInfo.points = response.data.remainingPoints !== undefined ? response.data.remainingPoints : userInfo.points;
              uni.setStorageSync('userInfo', userInfo);
              console.log('[deductPointsAndGetBaiduInfo] 用户积分已更新, 旧积分:', oldPoints, '新积分:', userInfo.points);
            }
          } else {
            console.error('[deductPointsAndGetBaiduInfo] ⚠️ 接口返回成功但data为null, response:', response);
            uni.showToast({
              title: '获取资源信息失败，请重试',
              icon: 'none',
              duration: 2000
            });
          }
        } else {
          const errorMsg = response.msg || '获取失败';
          
          // 检查是否是积分不足的错误
          if (errorMsg.includes('积分不足')) {
            uni.showModal({
              title: '积分不足',
              content: errorMsg,
              showCancel: false,
              confirmText: '去充值',
              success: (res) => {
                if (res.confirm) {
                  uni.navigateTo({
                    url: '/pages/profile/ProfileView'
                  });
                }
              }
            });
          } else {
            uni.showToast({
              title: errorMsg,
              icon: 'none',
              duration: 2000
            });
          }
        }
      } catch (error) {
        const errorMsg = error.data?.msg || error.message || '操作失败';
        
        // 检查是否是积分不足的错误
        if (errorMsg.includes('积分不足')) {
          uni.showModal({
            title: '积分不足',
            content: errorMsg,
            showCancel: false,
            confirmText: '去充值',
            success: (res) => {
              if (res.confirm) {
                uni.navigateTo({
                  url: '/pages/profile/ProfileView'
                });
              }
            }
          });
        } else {
          uni.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          });
        }
      }
    },
    // 复制百度网盘链接
    copyBaiduLink() {
      if (this.baiduInfo && this.baiduInfo.baiduShareUrl) {
        uni.setClipboardData({
          data: this.baiduInfo.baiduShareUrl,
          success: () => {
            uni.showToast({
              title: '链接已复制',
              icon: 'success'
            });
          }
        });
      }
    },
    // 复制提取码
    copyExtractCode() {
      if (this.baiduInfo && this.baiduInfo.baiduExtractCode) {
        uni.setClipboardData({
          data: this.baiduInfo.baiduExtractCode,
          success: () => {
            uni.showToast({
              title: '提取码已复制',
              icon: 'success'
            });
          }
        });
      }
    },
    // 关闭百度网盘信息弹窗
    closeBaiduInfoModal() {
      this.showBaiduInfoModal = false;
      this.baiduInfo = null;
    },
    // 处理底部导航切换
    handleTabChange(tabId) {
      this.currentTab = tabId;
    }
  }
};
</script>

<style scoped lang="scss">
.home-view {
  min-height: 100vh;
  padding: 40rpx;
  background-color: #FFFDF0;
  background-image: 
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx),
    radial-gradient(#FFE5B4 3rpx, transparent 3rpx);
  background-size: 60rpx 60rpx;
  background-position: 0 0, 30rpx 30rpx;
  display: flex;
  flex-direction: column;
  gap: 64rpx;
  animation: fadeIn 0.5s ease-out;
  padding-bottom: 200rpx;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

// Welcome Section
.welcome-section {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.welcome-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.welcome-text-wrapper {
  display: flex;
  flex-direction: column;
}

.welcome-title {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
  line-height: 1.2;
}

.welcome-subtitle {
  font-size: 24rpx;
  color: #9ca3af;
  font-weight: 700;
  margin-top: 8rpx;
}

.avatar-wrapper {
  position: relative;
}

.avatar-container {
  width: 112rpx;
  height: 112rpx;
  background-color: #fce7f3;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 8rpx 8rpx 0px rgba(0, 0, 0, 0.1);
  border: 4rpx solid #fff;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.level-badge {
  position: absolute;
  bottom: -8rpx;
  right: -8rpx;
  width: 48rpx;
  height: 48rpx;
  background-color: #facc15;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20rpx;
  font-weight: 900;
  border: 4rpx solid #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.grade-scroll {
  white-space: nowrap;
  width: 100%;
}

.grade-list {
  display: flex;
  gap: 16rpx;
  padding-bottom: 16rpx;
}

.grade-button {
  padding: 16rpx 48rpx;
  border-radius: 32rpx;
  font-size: 24rpx;
  font-weight: 900;
  white-space: nowrap;
  transition: all 0.3s;
  border-bottom: 8rpx solid #f3f4f6;
  background-color: #fff;
  color: #9ca3af;
}

.grade-button-active {
  background-color: #fb923c;
  border-bottom-color: #ea580c;
  color: #fff;
  transform: scale(1.05);
}

.grade-text {
  font-size: 24rpx;
}

// Banner Section
.banner-section {
  background: linear-gradient(135deg, #60a5fa 0%, #6366f1 100%);
  border-radius: 80rpx;
  padding: 64rpx;
  color: #fff;
  box-shadow: 0 32rpx 60rpx rgba(96, 165, 250, 0.3);
  position: relative;
  overflow: hidden;
  border: 8rpx solid rgba(255, 255, 255, 0.2);
}

.banner-content {
  position: relative;
  z-index: 10;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.banner-badge {
  background-color: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20rpx);
  display: inline-block;
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  font-size: 20rpx;
  font-weight: 900;
}

.banner-title {
  font-size: 48rpx;
  font-weight: 900;
}

.banner-subtitle {
  font-size: 24rpx;
  opacity: 0.8;
  font-weight: 500;
}

.banner-button {
  margin-top: 32rpx;
  background-color: #fff;
  color: #2563eb;
  display: inline-block;
  padding: 16rpx 48rpx;
  border-radius: 32rpx;
  font-size: 24rpx;
  font-weight: 900;
  box-shadow: 0 16rpx 32rpx rgba(0, 0, 0, 0.1);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.95);
  }
}

.banner-button-text {
  font-size: 24rpx;
}

.banner-decoration {
  position: absolute;
  opacity: 0.1;
}

.banner-rocket {
  top: 32rpx;
  right: 32rpx;
  font-size: 256rpx;
  transform: rotate(45deg);
  animation: float 3s ease-in-out infinite;
}

.banner-star {
  bottom: -40rpx;
  left: -40rpx;
  font-size: 192rpx;
  opacity: 0.05;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(45deg);
  }
  50% {
    transform: translateY(-20rpx) rotate(45deg);
  }
}

// Section Styles
.section {
  display: flex;
  flex-direction: column;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 40rpx;
}

.section-title-wrapper {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.section-icon {
  width: 64rpx;
  height: 64rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
}

.section-icon-yellow {
  background-color: #facc15;
}

.section-icon-pink {
  background-color: #f472b6;
}

.section-title {
  font-size: 40rpx;
  font-weight: 900;
  color: #1f2937;
}

.refresh-button {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background-color: #fef3c7;
  border-radius: 32rpx;
  border: 2rpx solid #fbbf24;
  transition: all 0.3s;
  
  &:active {
    transform: scale(0.95);
    background-color: #fde68a;
  }
}

.refresh-button-text {
  font-size: 24rpx;
  font-weight: 700;
  color: #f59e0b;
}

.refresh-icon {
  font-size: 24rpx;
  animation: rotate 0.3s ease-out;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// Resource Grid
.resource-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 40rpx;
}

.empty-state {
  grid-column: 1 / -1;
  text-align: center;
  padding: 96rpx 0;
  background-color: #fff;
  border-radius: 80rpx;
  border: 8rpx dashed #f3f4f6;
}

.empty-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 16rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #9ca3af;
  font-weight: 900;
}

// Trending Section
.trending-section {
  background-color: rgba(255, 255, 255, 0.5);
  border-radius: 80rpx;
  padding: 48rpx;
  border: 8rpx solid #fff;
}

.trending-list {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.trending-item {
  background-color: #fff;
  padding: 32rpx;
  border-radius: 48rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  border: 4rpx solid #f9fafb;
  display: flex;
  gap: 32rpx;
  position: relative;
  transition: all 0.3s;
  overflow: hidden; // 防止内容溢出容器
  min-width: 0; // 确保 flex 子元素可以收缩
  
  &:active {
    border-color: #fed7aa;
  }
}

.trending-rank {
  position: absolute;
  left: -16rpx;
  top: -16rpx;
  width: 64rpx;
  height: 64rpx;
  background-color: #fb923c;
  color: #fff;
  font-weight: 900;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 8rpx solid #fff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
  font-size: 24rpx;
}

.trending-image {
  width: 128rpx;
  height: 128rpx;
  border-radius: 32rpx;
  overflow: hidden;
  background-color: #f3f4f6;
  flex-shrink: 0;
  border: 4rpx solid #f9fafb;
}

.trending-content {
  flex: 1;
  min-width: 0; // 确保文本截断正常工作
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8rpx;
  overflow: hidden; // 防止内容溢出
}

.trending-title {
  font-weight: 900;
  font-size: 28rpx;
  color: #1f2937;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%; // 确保宽度限制
  max-width: 100%; // 防止超出容器
  line-height: 1.4; // 设置行高，确保文本垂直居中
}

.trending-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx; // 添加间距，防止内容挤压
  flex-shrink: 0; // 防止底部信息被压缩
}

.trending-count {
  font-size: 20rpx;
  font-weight: 700;
  color: #9ca3af;
  flex-shrink: 0; // 防止被压缩
  white-space: nowrap; // 防止换行
}

.trending-points {
  color: #f97316;
  font-weight: 900;
  font-size: 24rpx;
  flex-shrink: 0; // 防止被压缩
  white-space: nowrap; // 防止换行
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

.info-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.info-label {
  font-size: 28rpx;
  color: #6b7280;
  font-weight: 700;
  min-width: 140rpx;
}

.info-value {
  font-size: 28rpx;
  color: #1f2937;
  font-weight: 900;
  flex: 1;
}

.points-deducted {
  color: #ef4444;
}

.points-remaining {
  color: #10b981;
}

.divider {
  height: 2rpx;
  background-color: #f3f4f6;
  margin: 8rpx 0;
}

.baidu-link-section,
.baidu-code-section {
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


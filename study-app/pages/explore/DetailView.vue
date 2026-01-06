<template>
  <view class="detail-view">
    <!-- Header -->
    <view class="header">
      <view class="header-content">
        <view class="back-button" @click="handleBack">
          <text class="back-icon">←</text>
        </view>
        <view class="header-title-wrapper">
          <text class="header-title">{{ resource.title || '资源详情' }}</text>
        </view>
        <view class="header-actions">
          <view class="header-action-button" @click="handleShare">
            <text class="header-action-icon">📤</text>
          </view>
          <view class="header-action-button" @click="handleFavorite">
            <text class="header-action-icon">⭐</text>
          </view>
        </view>
      </view>
    </view>

    <scroll-view class="content-scroll" scroll-y="true">
      <!-- Resource Meta -->
      <view class="resource-meta">
        <view class="tag-list">
          <view class="tag tag-blue">{{ resource.grade || '未知' }}</view>
          <view class="tag tag-green">{{ resource.subject || '未知' }}</view>
          <view class="tag tag-orange">{{ resource.type || '未知' }}</view>
        </view>
        <text class="resource-title">{{ resource.title }}</text>
        <view class="resource-info">
          <view class="info-item">
            <text class="info-icon">👤</text>
            <text class="info-text">{{ resource.uploader || resource.uploadUserName || '未知用户' }}</text>
          </view>
          <view class="info-item">
            <text class="info-icon">📅</text>
            <text class="info-text">{{ resource.uploadDate || resource.createTime || '未知日期' }}</text>
          </view>
          <view class="info-item">
            <text class="info-icon">📄</text>
            <text class="info-text">{{ resource.fileSize || '未知大小' }}</text>
          </view>
        </view>
        <view class="description-box">
          <text class="description-text">{{ resource.description || '暂无描述' }}</text>
        </view>
      </view>

      <!-- AI Recommendations -->
      <view class="ai-section">
        <view class="ai-box">
          <view class="ai-header">
            <text class="ai-icon">💡</text>
            <text class="ai-title">AI 使用建议</text>
          </view>
          <view v-if="loadingAi" class="ai-loading">
            <view class="loading-dot"></view>
            <text class="loading-text">小灯塔AI正在智能分析...</text>
          </view>
          <view v-else class="ai-suggestions">
            <view 
              v-for="(suggestion, idx) in aiSuggestions" 
              :key="idx" 
              class="ai-suggestion-item"
            >
              <view class="suggestion-number">{{ idx + 1 }}</view>
              <text class="suggestion-text">{{ suggestion }}</text>
            </view>
            <view v-if="aiSuggestions.length === 0" class="ai-empty">
              <text class="ai-empty-text">暂无AI建议</text>
            </view>
          </view>
        </view>
      </view>


    </scroll-view>

    <!-- Footer Actions -->
    <view class="footer-actions">
      <view class="points-info">
        <text class="points-label">消耗积分</text>
        <text class="points-value">{{ pointsDisplay }}</text>
      </view>
      <view class="download-button" @click.stop="handleDownload" :class="{ 'button-disabled': isDownloadProcessing }">
        <text class="download-icon">⬇️</text>
        <text class="download-text">{{ isDownloadProcessing ? '处理中...' : downloadButtonText }}</text>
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
            <view v-if="baiduInfo.pointsDeducted > 0" class="info-item">
              <text class="info-label">扣除积分：</text>
              <text class="info-value points-deducted">-{{ baiduInfo.pointsDeducted }} ⚡</text>
            </view>
            <view v-if="baiduInfo.remainingPoints !== undefined" class="info-item">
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
  </view>
</template>

<script>
import { request } from '@/utils/request.js';

export default {
  name: 'DetailView',
  data() {
    return {
      resource: {},
      aiSuggestions: [],
      loadingAi: false,
      showBaiduInfoModal: false, // 显示百度网盘信息弹窗
      baiduInfo: null, // 百度网盘信息
      isDownloadProcessing: false // 是否正在处理下载
    };
  },
  computed: {
    pointsDisplay() {
      const points = this.resource.pointsRequired || this.resource.points_required || 0;
      return points === 0 ? '免费' : `${points} 积分`;
    },
    downloadButtonText() {
      const points = this.resource.pointsRequired || this.resource.points_required || 0;
      return points === 0 ? '立即下载' : '兑换并获取资料';
    }
  },
  onLoad(options) {
    // 接收路由参数
    if (options.resourceId) {
      this.loadResourceDetail(options.resourceId);
    } else if (options.resource) {
      // 如果传递的是 JSON 字符串
      try {
        this.resource = JSON.parse(decodeURIComponent(options.resource));
      } catch (e) {
        console.error('解析资源数据失败:', e);
      }
    }
    
    // 加载 AI 建议
    if (this.resource.title || this.resource.description) {
      this.loadAiSuggestions();
    }
  },
  methods: {
    handleBack() {
      uni.navigateBack();
    },
    handleShare() {
      uni.showToast({
        title: '分享功能',
        icon: 'none'
      });
    },
    handleFavorite() {
      uni.showToast({
        title: '收藏功能',
        icon: 'none'
      });
    },
    // 加载资源详情
    async loadResourceDetail(resourceId) {
      try {
        uni.showLoading({ title: '加载中...' });
        const response = await request({
          url: `/api/v1/resources/${resourceId}/form`,
          method: 'GET'
        });
        uni.hideLoading();
        
        if (response.code === '00000' && response.data) {
          const data = response.data;
          // 转换数据格式，匹配前端需要的字段
          // 注意：grade 和 subject 在后端可能是数字（字典值），这里直接使用，因为列表页已经转换过
          const previewUrl = data.previewUrl || data.preview_url || `https://picsum.photos/seed/resource${data.id}/800/1000`;
          
          this.resource = {
            ...data,
            id: String(data.id),
            grade: data.grade || '未知',
            subject: data.subject || '未知',
            type: data.type || '未知',
            title: data.title || '',
            description: data.description || '',
            previewUrl: previewUrl,
            pointsRequired: data.pointsRequired || data.points_required || 0,
            fileSize: this.formatFileSize(data.fileSize || data.file_size || 0),
            uploadDate: data.createTime || data.create_time || '',
            uploader: data.uploadUserName || data.upload_user_name || '未知用户',
            storageType: data.storageType || data.storage_type || 1, // 存储类型：1-直接下载，2-百度网盘
            fileUrl: data.fileUrl || data.file_url || '', // 文件下载地址（直接下载方式）
            baiduShareUrl: data.baiduShareUrl || data.baidu_share_url || '', // 百度网盘分享链接
            baiduExtractCode: data.baiduExtractCode || data.baidu_extract_code || '' // 百度网盘提取码
          };
          
          // 加载 AI 建议
          this.loadAiSuggestions();
        } else {
          uni.showToast({
            title: '资源不存在',
            icon: 'none'
          });
          setTimeout(() => {
            uni.navigateBack();
          }, 1500);
        }
      } catch (error) {
        uni.hideLoading();
        console.error('加载资源详情失败:', error);
        uni.showToast({
          title: error.data?.msg || '加载失败',
          icon: 'none'
        });
        setTimeout(() => {
          uni.navigateBack();
        }, 1500);
      }
    },
    // 初始化预览图片列表
    initPreviewImages(previewUrl) {
      if (!previewUrl) {
        this.previewImages = [];
        return;
      }
      
      // 目前只使用单个预览图
      // 如果未来需要多页预览，可以从后端获取预览图列表
      this.previewImages = [previewUrl];
      
      // 重置当前索引
      this.currentPreviewIndex = 0;
    },
    // 预览图切换
    handlePreviewChange(e) {
      this.currentPreviewIndex = e.detail.current;
    },
    // 上一页预览
    goToPrevPreview() {
      if (this.currentPreviewIndex > 0) {
        this.currentPreviewIndex--;
      }
    },
    // 下一页预览
    goToNextPreview() {
      if (this.currentPreviewIndex < this.previewImages.length - 1) {
        this.currentPreviewIndex++;
      }
    },
    // 点击预览图放大查看
    handlePreviewImageClick(index) {
      uni.previewImage({
        current: index,
        urls: this.previewImages,
        fail: (err) => {
          console.error('预览图片失败:', err);
          uni.showToast({
            title: '预览失败',
            icon: 'none'
          });
        }
      });
    },
    // 图片加载成功
    handleImageLoad(e) {
      // 可以在这里处理图片加载成功后的逻辑
    },
    // 图片加载失败
    handleImageError(index) {
      const failedUrl = this.previewImages[index];
      console.warn(`预览图 ${index + 1} 加载失败，URL: ${failedUrl}`);
      
      // 如果图片加载失败，使用占位图替换（避免显示空白）
      if (this.previewImages[index] && !this.previewImages[index].includes('picsum.photos')) {
        // 使用占位图替换失败的图片（避免无限循环）
        this.$set(this.previewImages, index, `https://picsum.photos/seed/resource${this.resource.id || 'placeholder'}/800/1000`);
      }
    },
    // 格式化文件大小
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) {
        return '未知大小';
      }
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i];
    },
    // 加载 AI 建议（暂时使用模拟数据）
    async loadAiSuggestions() {
      this.loadingAi = true;
      try {
        // TODO: 实现真实的 AI 服务调用
        // const response = await request({
        //   url: '/api/v1/ai/suggestions',
        //   method: 'POST',
        //   data: {
        //     title: this.resource.title,
        //     description: this.resource.description
        //   }
        // });
        
        // 模拟延迟
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // 模拟 AI 建议
        this.aiSuggestions = [
          '建议配合课本使用，可以先让孩子通读一遍资料内容',
          '试题难度适中，适合作为课后练习使用',
          '可以打印出来，方便孩子做笔记和标注',
          '建议定期复习，加深对知识点的理解'
        ];
      } catch (error) {
        console.error('加载AI建议失败:', error);
      } finally {
        this.loadingAi = false;
      }
    },

    // 处理下载
    async handleDownload() {
      console.log('========== 开始处理下载 ==========');
      console.log('[handleDownload] 点击下载按钮');
      console.log('[handleDownload] isDownloadProcessing:', this.isDownloadProcessing);
      
      if (this.isDownloadProcessing) {
        console.log('[handleDownload] ⚠️ 正在处理下载中，跳过');
        return;
      }
      
      const userInfo = uni.getStorageSync('userInfo');
      console.log('[handleDownload] 用户信息:', userInfo ? `已登录 (userId: ${userInfo.userId})` : '未登录');
      
      if (!userInfo || !userInfo.userId) {
        console.log('[handleDownload] ❌ 用户未登录，显示登录提示');
        uni.showModal({
          title: '未登录',
          content: '请先登录后再下载',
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

      const resourceId = this.resource.id;
      console.log('[handleDownload] 资源ID:', resourceId);
      console.log('[handleDownload] 完整资源信息:', JSON.stringify(this.resource, null, 2));
      
      if (!resourceId) {
        console.error('[handleDownload] ❌ 资源ID为空');
        uni.showToast({
          title: '资源信息错误',
          icon: 'none'
        });
        return;
      }

      const storageType = this.resource.storageType || this.resource.storage_type || 1;
      const fileUrl = this.resource.fileUrl || this.resource.file_url || '';
      const pointsRequired = this.resource.pointsRequired || this.resource.points_required || 0;
      
      console.log('[handleDownload] 存储类型 (storageType):', storageType);
      console.log('[handleDownload] 文件URL (fileUrl):', fileUrl || '无');
      console.log('[handleDownload] 所需积分 (pointsRequired):', pointsRequired);
      
      // 根据存储类型区分处理
      // storage_type = 1: 直接下载（有file_url）
      // storage_type = 2: 百度网盘（或file_url为空时也显示百度网盘）
      if (storageType === 1 && fileUrl) {
        console.log('[handleDownload] ✅ 判断为直接下载方式，调用 handleDirectDownload');
        // 直接下载资源
        this.handleDirectDownload(resourceId);
      } else {
        console.log('[handleDownload] ✅ 判断为百度网盘方式，调用 handleBaiduNetdiskDownload');
        // 百度网盘资源（storage_type=2 或 file_url为空）
        this.handleBaiduNetdiskDownload(resourceId);
      }
    },
    // 处理直接下载（storage_type=1）
    async handleDirectDownload(resourceId) {
      console.log('========== 处理直接下载 ==========');
      console.log('[handleDirectDownload] resourceId:', resourceId);
      
      const points = this.resource.pointsRequired || this.resource.points_required || 0;
      const fileUrl = this.resource.fileUrl || this.resource.file_url || '';
      
      console.log('[handleDirectDownload] 所需积分:', points);
      console.log('[handleDirectDownload] 文件URL:', fileUrl || '无');
      
      // 如果是需要积分的资源，先检查是否已购买过
      if (points > 0) {
        console.log('[handleDirectDownload] 需要积分，检查是否已购买');
        try {
          console.log('[handleDirectDownload] 调用检查购买历史接口');
          // 先检查是否已经购买过
          const checkResponse = await request({
            url: '/api/v1/user-purchase-history/check',
            method: 'GET',
            params: {
              purchaseType: 'resource',
              relatedId: resourceId
            }
          });
          
          console.log('[handleDirectDownload] 检查购买历史响应:', JSON.stringify(checkResponse, null, 2));
          
          // 如果已购买过，通过后端接口获取带签名的URL（不扣除积分）
          if (checkResponse.code === '00000' && checkResponse.data) {
            console.log('[handleDirectDownload] ✅ 已购买过，通过后端接口获取签名URL');
            // 调用下载接口获取带签名的URL（后端会检测到已购买过，不扣除积分）
            this.deductPointsAndDownloadFile(resourceId, points, fileUrl);
            return;
          } else {
            console.log('[handleDirectDownload] 未购买过，需要扣除积分');
          }
        } catch (error) {
          console.error('[handleDirectDownload] ❌ 检查购买历史失败:', error);
          console.error('[handleDirectDownload] 错误详情:', JSON.stringify(error, null, 2));
        }
        
        // 未购买过，检查积分并扣除
        const userInfo = uni.getStorageSync('userInfo');
        const userPoints = userInfo.points || 0;
        console.log('[handleDirectDownload] 用户当前积分:', userPoints);
        console.log('[handleDirectDownload] 所需积分:', points);
        
        if (userPoints < points) {
          console.log('[handleDirectDownload] ❌ 积分不足');
          uni.showModal({
            title: '积分不足',
            content: `需要 ${points} 积分，当前只有 ${userPoints} 积分`,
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
          return;
        }
        
        console.log('[handleDirectDownload] 积分充足，弹出确认对话框');
        // 弹出确认对话框
        uni.showModal({
          title: '确认扣除积分',
          content: `确定要扣除 ${points} 积分下载资源吗？`,
          confirmText: '确定',
          cancelText: '取消',
          success: (res) => {
            console.log('[handleDirectDownload] 用户确认结果:', res.confirm ? '确定' : '取消');
            if (res.confirm) {
              setTimeout(() => {
                console.log('[handleDirectDownload] 调用 deductPointsAndDownloadFile');
                this.deductPointsAndDownloadFile(resourceId, points, fileUrl);
              }, 100);
            }
          }
        });
      } else {
        // 免费资源，通过后端接口获取带签名的URL（不扣除积分）
        console.log('[handleDirectDownload] ✅ 免费资源，通过后端接口获取签名URL');
        // 调用下载接口获取带签名的URL（后端会检测到是免费资源，不扣除积分）
        this.deductPointsAndDownloadFile(resourceId, 0, fileUrl);
      }
    },
    // 处理百度网盘下载（storage_type=2 或 file_url为空）
    async handleBaiduNetdiskDownload(resourceId) {
      console.log('========== 处理百度网盘下载 ==========');
      console.log('[handleBaiduNetdiskDownload] resourceId:', resourceId);
      
      const points = this.resource.pointsRequired || this.resource.points_required || 0;
      const userInfo = uni.getStorageSync('userInfo');
      
      console.log('[handleBaiduNetdiskDownload] 所需积分:', points);
      console.log('[handleBaiduNetdiskDownload] 用户信息:', userInfo ? `userId: ${userInfo.userId}, points: ${userInfo.points || 0}` : '无');
      
      // 如果是需要积分的资源，先检查是否已购买过
      if (points > 0) {
        console.log('[handleBaiduNetdiskDownload] 需要积分，检查是否已购买');
        try {
          console.log('[handleBaiduNetdiskDownload] 调用检查购买历史接口');
          // 先检查是否已经购买过
          const checkResponse = await request({
            url: '/api/v1/user-purchase-history/check',
            method: 'GET',
            params: {
              purchaseType: 'resource',
              relatedId: resourceId
            }
          });
          
          console.log('[handleBaiduNetdiskDownload] 检查购买历史响应:', JSON.stringify(checkResponse, null, 2));
          
          // 如果已购买过，直接显示百度网盘信息
          if (checkResponse.code === '00000' && checkResponse.data) {
            console.log('[handleBaiduNetdiskDownload] ✅ 已购买过，直接显示百度网盘信息');
            const purchaseHistory = checkResponse.data;
            this.baiduInfo = {
              resourceId: purchaseHistory.relatedId,
              title: purchaseHistory.title,
              baiduShareUrl: purchaseHistory.baiduShareUrl,
              baiduExtractCode: purchaseHistory.baiduExtractCode,
              pointsDeducted: 0, // 已购买过，不显示扣除积分
              remainingPoints: userInfo.points || 0
            };
            console.log('[handleBaiduNetdiskDownload] 百度网盘信息:', JSON.stringify(this.baiduInfo, null, 2));
            this.showBaiduInfoModal = true;
            return;
          } else {
            console.log('[handleBaiduNetdiskDownload] 未购买过，需要扣除积分');
          }
        } catch (error) {
          console.error('[handleBaiduNetdiskDownload] ❌ 检查购买历史失败:', error);
          console.error('[handleBaiduNetdiskDownload] 错误详情:', JSON.stringify(error, null, 2));
        }
        
        // 未购买过，检查积分是否足够
        const userPoints = userInfo.points || 0;
        console.log('[handleBaiduNetdiskDownload] 用户当前积分:', userPoints);
        console.log('[handleBaiduNetdiskDownload] 所需积分:', points);
        
        if (userPoints < points) {
          console.log('[handleBaiduNetdiskDownload] ❌ 积分不足');
          uni.showModal({
            title: '积分不足',
            content: `需要 ${points} 积分，当前只有 ${userPoints} 积分`,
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
          return;
        }
        
        console.log('[handleBaiduNetdiskDownload] 积分充足，弹出确认对话框');
        // 弹出确认对话框
        uni.showModal({
          title: '确认扣除积分',
          content: `确定要扣除 ${points} 积分获取资源吗？`,
          confirmText: '确定',
          cancelText: '取消',
          success: (res) => {
            console.log('[handleBaiduNetdiskDownload] 用户确认结果:', res.confirm ? '确定' : '取消');
            if (res.confirm) {
              setTimeout(() => {
                console.log('[handleBaiduNetdiskDownload] 调用 deductPointsAndGetBaiduInfo');
                this.deductPointsAndGetBaiduInfo(resourceId, points);
              }, 100);
            }
          }
        });
      } else {
        // 免费资源，直接调用接口获取百度网盘信息
        console.log('[handleBaiduNetdiskDownload] ✅ 免费资源，直接获取百度网盘信息');
        this.deductPointsAndGetBaiduInfo(resourceId, 0);
      }
    },
    // 直接下载文件
    downloadFile(fileUrl) {
      console.log('========== 直接下载文件 ==========');
      console.log('[downloadFile] 文件URL:', fileUrl);
      
      if (!fileUrl) {
        console.error('[downloadFile] ❌ 文件URL为空');
        uni.showToast({
          title: '文件地址错误',
          icon: 'none'
        });
        return;
      }
      
      // 在小程序中，可以直接使用uni.downloadFile或打开链接
      // #ifdef H5
      console.log('[downloadFile] H5环境，使用 window.open');
      window.open(fileUrl, '_blank');
      uni.showToast({
        title: '开始下载',
        icon: 'success'
      });
      // #endif
      
      // #ifndef H5
      console.log('[downloadFile] 小程序环境，使用 uni.downloadFile');
      
      // 检查是否是 OSS 链接，可能需要签名
      const isOssUrl = fileUrl.includes('oss-cn-') || fileUrl.includes('aliyuncs.com');
      console.log('[downloadFile] 是否为 OSS 链接:', isOssUrl);
      
      uni.downloadFile({
        url: fileUrl,
        header: {
          // 添加一些常见的请求头，可能有助于某些 OSS 配置
        },
        success: (res) => {
          console.log('[downloadFile] 下载响应:', JSON.stringify(res, null, 2));
          console.log('[downloadFile] 状态码:', res.statusCode);
          console.log('[downloadFile] 响应头:', JSON.stringify(res.header, null, 2));
          
          if (res.statusCode === 200) {
            console.log('[downloadFile] ✅ 下载成功');
            uni.showToast({
              title: '下载成功',
              icon: 'success'
            });
            // 在小程序中，可以打开文件预览
            console.log('[downloadFile] 打开文档预览');
            uni.openDocument({
              filePath: res.tempFilePath,
              success: () => {
                console.log('[downloadFile] ✅ 打开文档成功');
              },
              fail: (err) => {
                console.error('[downloadFile] ❌ 打开文档失败:', err);
                console.error('[downloadFile] 错误详情:', JSON.stringify(err, null, 2));
              }
            });
          } else if (res.statusCode === 403) {
            // 403 错误，可能是 OSS 需要签名
            console.error('[downloadFile] ❌ 403 错误，文件可能需要签名访问');
            console.error('[downloadFile] 响应内容类型:', res.header?.['Content-Type']);
            
            // 尝试解析错误信息
            if (res.tempFilePath) {
              uni.getFileSystemManager().readFile({
                filePath: res.tempFilePath,
                encoding: 'utf8',
                success: (readRes) => {
                  console.error('[downloadFile] OSS 错误响应内容:', readRes.data);
                },
                fail: (readErr) => {
                  console.error('[downloadFile] 读取错误响应失败:', readErr);
                }
              });
            }
            
            // 403 错误说明 OSS 文件是私有的，需要签名 URL
            // 后端下载接口应该返回带签名的 URL，如果仍然返回 403，说明后端没有生成签名
            console.error('[downloadFile] ⚠️ OSS 文件需要签名访问');
            console.error('[downloadFile] ⚠️ 后端下载接口应该返回带签名的 URL');
            console.error('[downloadFile] ⚠️ 如果后端返回的 fileUrl 没有签名，请联系后端开发者生成签名 URL');
            
            uni.showModal({
              title: '下载失败',
              content: '文件需要授权访问。如果后端已返回下载链接但仍无法下载，请联系管理员检查 OSS 配置和签名生成。',
              showCancel: false,
              confirmText: '知道了'
            });
          } else {
            console.error('[downloadFile] ❌ 下载失败，状态码:', res.statusCode);
            uni.showToast({
              title: `下载失败 (${res.statusCode})`,
              icon: 'none',
              duration: 2000
            });
          }
        },
        fail: (err) => {
          console.error('[downloadFile] ❌ 下载失败:', err);
          console.error('[downloadFile] 错误详情:', JSON.stringify(err, null, 2));
          uni.showToast({
            title: '下载失败',
            icon: 'none'
          });
        }
      });
      // #endif
    },
    // 扣除积分并下载文件（直接下载资源）
    async deductPointsAndDownloadFile(resourceId, points, fileUrl) {
      console.log('========== 扣除积分并下载文件 ==========');
      console.log('[deductPointsAndDownloadFile] 开始扣除积分');
      console.log('[deductPointsAndDownloadFile] resourceId:', resourceId);
      console.log('[deductPointsAndDownloadFile] 前端传递的points:', points);
      console.log('[deductPointsAndDownloadFile] 资源所需积分:', this.resource.pointsRequired || this.resource.points_required);
      console.log('[deductPointsAndDownloadFile] fileUrl:', fileUrl);
      
      this.isDownloadProcessing = true;
      console.log('[deductPointsAndDownloadFile] 设置 isDownloadProcessing = true');
      
      try {
        uni.showLoading({ title: '处理中...' });
        console.log('[deductPointsAndDownloadFile] 显示加载提示');
        
        // 调用后端接口：检查购买历史、扣除积分、返回file_url
        // 注意：后端会忽略前端传递的points参数，使用资源本身的pointsRequired
        const requestUrl = `/api/v1/resources/${resourceId}/download`;
        const requestParams = { points: points };
        console.log('[deductPointsAndDownloadFile] 准备调用接口');
        console.log('[deductPointsAndDownloadFile] URL:', requestUrl);
        console.log('[deductPointsAndDownloadFile] 参数:', JSON.stringify(requestParams, null, 2));
        
        const response = await request({
          url: requestUrl,
          method: 'POST',
          params: requestParams
        });
        
        uni.hideLoading();
        console.log('[deductPointsAndDownloadFile] 隐藏加载提示');
        
        console.log('[deductPointsAndDownloadFile] ========== 接口响应 ==========');
        console.log('[deductPointsAndDownloadFile] 完整响应:', JSON.stringify(response, null, 2));
        console.log('[deductPointsAndDownloadFile] response.code:', response.code);
        console.log('[deductPointsAndDownloadFile] response.msg:', response.msg);
        console.log('[deductPointsAndDownloadFile] response.data:', response.data);
        
        if (response.code === '00000') {
          console.log('[deductPointsAndDownloadFile] ✅ 接口调用成功');
          if (response.data) {
            const data = response.data;
            console.log('[deductPointsAndDownloadFile] ========== 解析响应数据 ==========');
            console.log('[deductPointsAndDownloadFile] data 完整对象:', JSON.stringify(data, null, 2));
            console.log('[deductPointsAndDownloadFile] 实际扣除的积分:', data.pointsDeducted);
            console.log('[deductPointsAndDownloadFile] 剩余积分:', data.remainingPoints);
            console.log('[deductPointsAndDownloadFile] 返回的fileUrl:', data.fileUrl);
            
            // 更新用户信息中的积分
            const userInfo = uni.getStorageSync('userInfo');
            if (userInfo && data.remainingPoints !== undefined) {
              const oldPoints = userInfo.points;
              userInfo.points = data.remainingPoints;
              uni.setStorageSync('userInfo', userInfo);
              console.log('[deductPointsAndDownloadFile] ✅ 用户积分已更新');
              console.log('[deductPointsAndDownloadFile] 旧积分:', oldPoints, '新积分:', userInfo.points);
            }
            
            // 下载文件（优先使用后端返回的fileUrl）
            const downloadUrl = data.fileUrl || fileUrl;
            console.log('[deductPointsAndDownloadFile] ========== 准备下载文件 ==========');
            console.log('[deductPointsAndDownloadFile] 后端返回的 fileUrl:', data.fileUrl);
            console.log('[deductPointsAndDownloadFile] 资源中的 fileUrl:', fileUrl);
            console.log('[deductPointsAndDownloadFile] 最终使用的 downloadUrl:', downloadUrl);
            
            // 检查 URL 是否包含签名参数
            const hasSignature = downloadUrl && (downloadUrl.includes('Signature=') || downloadUrl.includes('signature=') || downloadUrl.includes('?Expires=') || downloadUrl.includes('&Expires='));
            console.log('[deductPointsAndDownloadFile] URL 是否包含签名参数:', hasSignature);
            
            if (!hasSignature && downloadUrl && (downloadUrl.includes('oss-cn-') || downloadUrl.includes('aliyuncs.com'))) {
              console.warn('[deductPointsAndDownloadFile] ⚠️ 警告：OSS URL 没有签名参数，可能会遇到 403 错误');
              console.warn('[deductPointsAndDownloadFile] ⚠️ 后端需要在 ResourcesServiceImpl.deductPointsAndGetDownloadInfo 中生成带签名的 OSS URL');
            }
            
            this.downloadFile(downloadUrl);
          } else {
            console.error('[deductPointsAndDownloadFile] ❌ 接口返回成功但data为null');
            console.error('[deductPointsAndDownloadFile] 完整响应:', JSON.stringify(response, null, 2));
            uni.showToast({
              title: '获取下载链接失败，请重试',
              icon: 'none',
              duration: 2000
            });
          }
        } else {
          console.error('[deductPointsAndDownloadFile] ❌ 接口返回失败');
          console.error('[deductPointsAndDownloadFile] 错误码:', response.code);
          console.error('[deductPointsAndDownloadFile] 错误信息:', response.msg);
          const errorMsg = response.msg || '获取失败';
          uni.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          });
        }
      } catch (error) {
        uni.hideLoading();
        console.error('[deductPointsAndDownloadFile] ========== 异常捕获 ==========');
        console.error('[deductPointsAndDownloadFile] 错误对象:', error);
        console.error('[deductPointsAndDownloadFile] 错误详情:', JSON.stringify(error, null, 2));
        console.error('[deductPointsAndDownloadFile] error.message:', error.message);
        console.error('[deductPointsAndDownloadFile] error.data:', error.data);
        
        // 如果接口不存在或失败，先扣除积分然后直接下载（临时方案）
        // 注意：这里应该调用后端接口来扣除积分，而不是前端直接操作
        // 暂时先显示错误，等后端接口准备好
        const errorMsg = error.data?.msg || error.message || '操作失败';
        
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
          // 如果接口不存在（404），暂时直接使用fileUrl下载（不扣除积分，仅用于测试）
          // 正式环境应该要求后端提供接口
          console.warn('[deductPointsAndDownloadFile] 接口可能不存在，直接下载文件（不扣除积分）');
          this.downloadFile(fileUrl);
        }
      } finally {
        this.isDownloadProcessing = false;
        console.log('[deductPointsAndDownloadFile] 重置 isDownloadProcessing = false');
        console.log('[deductPointsAndDownloadFile] ========== 处理完成 ==========');
      }
    },
    // 扣除积分并获取百度网盘信息
    async deductPointsAndGetBaiduInfo(resourceId, points) {
      console.log('========== 扣除积分并获取百度网盘信息 ==========');
      console.log('[deductPointsAndGetBaiduInfo] 开始扣除积分');
      console.log('[deductPointsAndGetBaiduInfo] resourceId:', resourceId);
      console.log('[deductPointsAndGetBaiduInfo] 前端传递的points:', points);
      console.log('[deductPointsAndGetBaiduInfo] 资源所需积分:', this.resource.pointsRequired || this.resource.points_required);
      
      this.isDownloadProcessing = true;
      console.log('[deductPointsAndGetBaiduInfo] 设置 isDownloadProcessing = true');
      
      try {
        uni.showLoading({ title: '处理中...' });
        console.log('[deductPointsAndGetBaiduInfo] 显示加载提示');
        
        // 调用后端接口：检查购买历史、扣除积分、返回百度网盘信息
        // 注意：后端会忽略前端传递的points参数，使用资源本身的pointsRequired
        const requestUrl = `/api/v1/resources/${resourceId}/deduct-points`;
        const requestParams = { points: points };
        console.log('[deductPointsAndGetBaiduInfo] 准备调用接口');
        console.log('[deductPointsAndGetBaiduInfo] URL:', requestUrl);
        console.log('[deductPointsAndGetBaiduInfo] 参数:', JSON.stringify(requestParams, null, 2));
        
        const response = await request({
          url: requestUrl,
          method: 'POST',
          params: requestParams
        });
        
        uni.hideLoading();
        console.log('[deductPointsAndGetBaiduInfo] 隐藏加载提示');
        
        console.log('[deductPointsAndGetBaiduInfo] ========== 接口响应 ==========');
        console.log('[deductPointsAndGetBaiduInfo] 完整响应:', JSON.stringify(response, null, 2));
        console.log('[deductPointsAndGetBaiduInfo] response.code:', response.code);
        console.log('[deductPointsAndGetBaiduInfo] response.msg:', response.msg);
        console.log('[deductPointsAndGetBaiduInfo] response.data:', response.data);
        
        if (response.code === '00000') {
          console.log('[deductPointsAndGetBaiduInfo] ✅ 接口调用成功');
          if (response.data) {
            console.log('[deductPointsAndGetBaiduInfo] ========== 解析响应数据 ==========');
            console.log('[deductPointsAndGetBaiduInfo] data 完整对象:', JSON.stringify(response.data, null, 2));
            console.log('[deductPointsAndGetBaiduInfo] 实际扣除的积分:', response.data.pointsDeducted);
            console.log('[deductPointsAndGetBaiduInfo] 剩余积分:', response.data.remainingPoints);
            console.log('[deductPointsAndGetBaiduInfo] 百度网盘链接:', response.data.baiduShareUrl);
            console.log('[deductPointsAndGetBaiduInfo] 提取码:', response.data.baiduExtractCode);
            
            this.baiduInfo = response.data;
            console.log('[deductPointsAndGetBaiduInfo] 设置 baiduInfo:', JSON.stringify(this.baiduInfo, null, 2));
            this.showBaiduInfoModal = true;
            console.log('[deductPointsAndGetBaiduInfo] ✅ 显示百度网盘信息弹窗');
            
            // 更新用户信息中的积分
            const userInfo = uni.getStorageSync('userInfo');
            if (userInfo && response.data.remainingPoints !== undefined) {
              const oldPoints = userInfo.points;
              userInfo.points = response.data.remainingPoints;
              uni.setStorageSync('userInfo', userInfo);
              console.log('[deductPointsAndGetBaiduInfo] ✅ 用户积分已更新');
              console.log('[deductPointsAndGetBaiduInfo] 旧积分:', oldPoints, '新积分:', userInfo.points);
            }
          } else {
            console.error('[deductPointsAndGetBaiduInfo] ❌ 接口返回成功但data为null');
            console.error('[deductPointsAndGetBaiduInfo] 完整响应:', JSON.stringify(response, null, 2));
            uni.showToast({
              title: '获取资源信息失败，请重试',
              icon: 'none',
              duration: 2000
            });
          }
        } else {
          console.error('[deductPointsAndGetBaiduInfo] ❌ 接口返回失败');
          console.error('[deductPointsAndGetBaiduInfo] 错误码:', response.code);
          console.error('[deductPointsAndGetBaiduInfo] 错误信息:', response.msg);
          const errorMsg = response.msg || '获取失败';
          uni.showToast({
            title: errorMsg,
            icon: 'none',
            duration: 2000
          });
        }
      } catch (error) {
        uni.hideLoading();
        console.error('[deductPointsAndGetBaiduInfo] ========== 异常捕获 ==========');
        console.error('[deductPointsAndGetBaiduInfo] 错误对象:', error);
        console.error('[deductPointsAndGetBaiduInfo] 错误详情:', JSON.stringify(error, null, 2));
        console.error('[deductPointsAndGetBaiduInfo] error.message:', error.message);
        console.error('[deductPointsAndGetBaiduInfo] error.data:', error.data);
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
      } finally {
        this.isDownloadProcessing = false;
        console.log('[deductPointsAndGetBaiduInfo] 重置 isDownloadProcessing = false');
        console.log('[deductPointsAndGetBaiduInfo] ========== 处理完成 ==========');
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
    
  }
};
</script>

<style scoped lang="scss">
.detail-view {
  min-height: 100vh;
  background-color: #fff;
  display: flex;
  flex-direction: column;
}

/* Header */
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background-color: #fff;
  border-bottom: 1rpx solid #e5e7eb;
}

.header-content {
  padding: 32rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.back-button {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background-color 0.2s;
  
  &:active {
    background-color: #f3f4f6;
  }
}

.back-icon {
  font-size: 48rpx;
  color: #1f2937;
  font-weight: 900;
}

.header-title-wrapper {
  flex: 1;
  padding: 0 32rpx;
  text-align: center;
}

.header-title {
  font-size: 28rpx;
  font-weight: 900;
  color: #1f2937;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.header-action-button {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background-color 0.2s;
  
  &:active {
    background-color: #f3f4f6;
  }
}

.header-action-icon {
  font-size: 40rpx;
}

.content-scroll {
  flex: 1;
  height: calc(100vh - 200rpx);
}

/* Resource Meta */
.resource-meta {
  padding: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.tag-list {
  display: flex;
  gap: 16rpx;
  flex-wrap: wrap;
}

.tag {
  padding: 8rpx 24rpx;
  border-radius: 40rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.tag-blue {
  background-color: #dbeafe;
  color: #2563eb;
}

.tag-green {
  background-color: #dcfce7;
  color: #16a34a;
}

.tag-orange {
  background-color: #fed7aa;
  color: #ea580c;
}

.resource-title {
  font-size: 40rpx;
  font-weight: 900;
  color: #1f2937;
  line-height: 1.4;
}

.resource-info {
  display: flex;
  align-items: center;
  gap: 48rpx;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.info-icon {
  font-size: 32rpx;
}

.info-text {
  font-size: 24rpx;
  color: #6b7280;
}

.description-box {
  background-color: #f9fafb;
  padding: 24rpx;
  border-radius: 24rpx;
}

.description-text {
  font-size: 28rpx;
  color: #4b5563;
  line-height: 1.6;
}

/* AI Section */
.ai-section {
  padding: 16rpx 32rpx;
}

.ai-box {
  background: linear-gradient(135deg, #eef2ff 0%, #dbeafe 100%);
  border: 1rpx solid #c7d2fe;
  border-radius: 32rpx;
  padding: 32rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.ai-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.ai-icon {
  font-size: 32rpx;
}

.ai-title {
  font-size: 28rpx;
  font-weight: 900;
  color: #4338ca;
}

.ai-loading {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.loading-dot {
  width: 16rpx;
  height: 16rpx;
  background-color: #818cf8;
  border-radius: 50%;
  animation: bounce 1s infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-16rpx);
  }
}

.loading-text {
  font-size: 24rpx;
  color: #818cf8;
}

.ai-suggestions {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.ai-suggestion-item {
  display: flex;
  gap: 16rpx;
  align-items: flex-start;
}

.suggestion-number {
  width: 32rpx;
  height: 32rpx;
  flex-shrink: 0;
  background-color: #c7d2fe;
  color: #4338ca;
  border-radius: 50%;
  font-size: 20rpx;
  font-weight: 900;
  display: flex;
  align-items: center;
  justify-content: center;
}

.suggestion-text {
  font-size: 24rpx;
  color: #4338ca;
  line-height: 1.5;
  flex: 1;
}

.ai-empty {
  padding: 32rpx;
  text-align: center;
}

.ai-empty-text {
  font-size: 24rpx;
  color: #9ca3af;
}



/* Footer Actions */
.footer-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  border-top: 1rpx solid #e5e7eb;
  padding: 32rpx;
  display: flex;
  gap: 32rpx;
  align-items: center;
  z-index: 100;
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.points-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.points-label {
  font-size: 24rpx;
  color: #9ca3af;
}

.points-value {
  font-size: 36rpx;
  font-weight: 900;
  color: #f97316;
}

.download-button {
  flex: 1;
  background-color: #2563eb;
  color: #fff;
  border-radius: 32rpx;
  padding: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  font-weight: 900;
  transition: transform 0.1s;
  box-shadow: 0 4rpx 12rpx rgba(37, 99, 235, 0.3);
  
  &:active {
    transform: scale(0.98);
  }
}

.download-icon {
  font-size: 40rpx;
}

.download-text {
  font-size: 28rpx;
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

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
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


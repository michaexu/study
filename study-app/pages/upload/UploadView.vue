<template>
  <view class="upload-view">
    <!-- Success State -->
    <view v-if="isSuccess" class="success-view">
      <view class="success-icon-wrapper">
        <text class="success-icon">✅</text>
      </view>
      <text class="success-title">提交成功！</text>
      <text class="success-message">
        您的资料正在后台安全审核中，预计24小时内通过后上架。审核通过可获得20积分奖励！
      </text>
      <view class="success-button" @click="handleContinue">
        <text class="button-text">继续分享</text>
      </view>
    </view>

    <!-- Upload Form -->
    <view v-else class="upload-form">
      <!-- Info Banner -->
      <view class="info-banner">
        <text class="info-icon">ℹ️</text>
        <view class="info-content">
          <text class="info-title">分享规则：</text>
          <view class="info-list">
            <text class="info-item">• 资料仅限小学学习相关内容（试卷/笔记等）。</text>
            <text class="info-item">• 禁止上传含商业广告、违规信息的资料。</text>
            <text class="info-item">• 建议上传PDF或清晰图片，通过率更高。</text>
          </view>
        </view>
      </view>

      <!-- Upload Area -->
      <view class="upload-area" @click="handleFileSelect">
        <text class="upload-icon">📤</text>
        <text v-if="!selectedFileName" class="upload-text">点击选择文件</text>
        <text v-if="!selectedFileName" class="upload-hint">支持 PDF, Word, PPT, 图片 (最大20MB)</text>
        <view v-if="selectedFileName" class="selected-file-info">
          <text class="selected-file-name">{{ selectedFileName }}</text>
          <text class="selected-file-size">{{ formatFileSize(selectedFileSize) }}</text>
        </view>
      </view>

      <!-- Form Fields -->
      <view class="form-fields">
        <view class="form-group">
          <text class="form-label">资料标题</text>
          <input 
            type="text"
            class="form-input"
            placeholder="例如：2024人教版三年级数学期中考卷"
            v-model="formData.title"
          />
        </view>

        <view class="form-row">
          <view class="form-group form-group-half">
            <text class="form-label">对应年级</text>
            <picker 
              mode="selector"
              :range="gradeOptions"
              range-key="label"
              :value="gradeIndex"
              @change="handleGradeChange"
            >
              <view class="form-select">
                <text class="select-text">{{ formData.grade || '请选择' }}</text>
                <text class="select-arrow">▼</text>
              </view>
            </picker>
          </view>
          <view class="form-group form-group-half">
            <text class="form-label">所属科目</text>
            <picker 
              mode="selector"
              :range="subjectOptions"
              range-key="label"
              :value="subjectIndex"
              @change="handleSubjectChange"
            >
              <view class="form-select">
                <text class="select-text">{{ formData.subject || '请选择' }}</text>
                <text class="select-arrow">▼</text>
              </view>
            </picker>
          </view>
        </view>

        <view class="form-row">
          <view class="form-group form-group-half">
            <text class="form-label">资料类型</text>
            <picker 
              mode="selector"
              :range="TYPES"
              :value="typeIndex"
              @change="handleTypeChange"
            >
              <view class="form-select">
                <text class="select-text">{{ formData.type }}</text>
                <text class="select-arrow">▼</text>
              </view>
            </picker>
          </view>
          <view class="form-group form-group-half">
            <text class="form-label">获取所需积分</text>
            <picker 
              mode="selector"
              :range="pointsOptions"
              :value="pointsIndex"
              @change="handlePointsChange"
            >
              <view class="form-select">
                <text class="select-text">{{ formData.points === '0' ? '免费' : formData.points + '积分' }}</text>
                <text class="select-arrow">▼</text>
              </view>
            </picker>
          </view>
        </view>
      </view>

      <!-- Submit Button -->
      <view 
        class="submit-button"
        :class="{ 'submit-button-disabled': isUploading }"
        @click="handleSubmit"
      >
        <text class="submit-text">{{ isUploading ? '正在上传及安全检测...' : '立即上传分享' }}</text>
      </view>

      <!-- Agreement Text -->
      <text class="agreement-text">
        上传即表示您已阅读并同意《资料共享协议》，保证对所上传资料拥有合法版权，且不含有任何违法违规信息。
      </text>
    </view>

    <!-- 底部导航栏 -->
    <BottomNav :currentTab="currentTab" @change="handleTabChange" />
  </view>
</template>

<script>
import { GRADES, SUBJECTS, TYPES, VERSIONS } from '@/utils/constants.js';
import BottomNav from '@/components/BottomNav.vue';

export default {
  name: 'UploadView',
  components: {
    BottomNav
  },
  data() {
    return {
      GRADES,
      SUBJECTS,
      TYPES,
      VERSIONS,
      isUploading: false,
      isSuccess: false,
      formData: {
        title: '',
        grade: GRADES[0],
        subject: SUBJECTS[0],
        type: TYPES[0],
        version: VERSIONS[0],
        points: '5'
      },
      pointsOptions: ['免费', '5积分', '10积分', '20积分'],
      currentTab: 'upload',
      selectedFileName: '',
      selectedFilePath: '', // 选择的文件路径
      selectedFileSize: 0, // 文件大小
      grades: [], // 年级字典数据
      subjects: [], // 科目字典数据
      gradeMap: {}, // 年级标签到值的映射
      subjectMap: {}, // 科目标签到值的映射
      gradeValueMap: {}, // 年级值到标签的反向映射
      subjectValueMap: {} // 科目值到标签的反向映射
    };
  },
  computed: {
    gradeOptions() {
      // 如果没有加载字典数据，使用常量数组作为备选
      if (this.grades.length === 0) {
        return this.GRADES.map((label, index) => ({ label, value: String(index + 1) }));
      }
      return this.grades.map(item => ({ label: item.label, value: item.value }));
    },
    subjectOptions() {
      // 如果没有加载字典数据，使用常量数组作为备选
      if (this.subjects.length === 0) {
        return this.SUBJECTS.map((label, index) => ({ label, value: String(index + 1) }));
      }
      return this.subjects.map(item => ({ label: item.label, value: item.value }));
    },
    gradeIndex() {
      const index = this.gradeOptions.findIndex(item => item.label === this.formData.grade);
      return index >= 0 ? index : 0;
    },
    subjectIndex() {
      const index = this.subjectOptions.findIndex(item => item.label === this.formData.subject);
      return index >= 0 ? index : 0;
    },
    typeIndex() {
      return this.TYPES.indexOf(this.formData.type);
    },
    pointsIndex() {
      const pointsMap = { '0': 0, '5': 1, '10': 2, '20': 3 };
      return pointsMap[this.formData.points] || 0;
    }
  },
  onLoad() {
    this.loadDictData();
  },
  methods: {
    async loadDictData() {
      try {
        const request = require('@/utils/request').request;
        // 加载年级字典
        const gradeResponse = await request({
          url: '/api/v1/dicts/grade/items',
          method: 'GET'
        });
        if (gradeResponse.code === '00000' && gradeResponse.data) {
          this.grades = gradeResponse.data;
          this.grades.forEach(item => {
            this.gradeMap[item.label] = item.value;
            this.gradeValueMap[item.value] = item.label;
          });
          // 初始化默认选择第一个年级
          if (this.grades.length > 0 && !this.formData.grade) {
            this.formData.grade = this.grades[0].label;
          }
        }

        // 加载科目字典
        const subjectResponse = await request({
          url: '/api/v1/dicts/subject/items',
          method: 'GET'
        });
        if (subjectResponse.code === '00000' && subjectResponse.data) {
          this.subjects = subjectResponse.data;
          this.subjects.forEach(item => {
            this.subjectMap[item.label] = item.value;
            this.subjectValueMap[item.value] = item.label;
          });
          // 初始化默认选择第一个科目
          if (this.subjects.length > 0 && !this.formData.subject) {
            this.formData.subject = this.subjects[0].label;
          }
        }
      } catch (error) {
        console.error('加载字典数据失败:', error);
      }
    },
    // 提取文件名（不含扩展名）
    getFileNameWithoutExtension(fileName) {
      if (!fileName) return '';
      const lastDotIndex = fileName.lastIndexOf('.');
      if (lastDotIndex === -1) return fileName;
      return fileName.substring(0, lastDotIndex);
    },
    // 处理文件选择成功的通用逻辑
    handleFileSelected(file) {
      // 检查文件大小（20MB = 20 * 1024 * 1024 字节）
      const maxSize = 20 * 1024 * 1024;
      if (file.size > maxSize) {
        uni.showToast({
          title: '文件大小不能超过20MB',
          icon: 'none',
          duration: 2000
        });
        return;
      }
      
      this.selectedFileName = file.name;
      this.selectedFilePath = file.path;
      this.selectedFileSize = file.size;
      
      // 自动将文件名（不含扩展名）填充到标题，如果标题为空
      if (!this.formData.title || this.formData.title.trim() === '') {
        this.formData.title = this.getFileNameWithoutExtension(file.name);
      }
      
      uni.showToast({
        title: '文件已选择',
        icon: 'success'
      });
    },
    handleFileSelect() {
      // #ifdef MP-WEIXIN
      // 微信小程序使用 wx.chooseMessageFile（从聊天记录中选择文件）
      // 注意：wx.chooseMessageFile 只能从聊天记录中选择文件
      wx.chooseMessageFile({
        count: 1,
        type: 'all', // 使用 'all' 支持所有文件类型（'file' 可能导致界面空白）
        success: (res) => {
          console.log('选择的文件:', res);
          if (res.tempFiles && res.tempFiles.length > 0) {
            this.handleFileSelected(res.tempFiles[0]);
          }
        },
        fail: (err) => {
          console.error('选择文件失败:', err);
          // 如果用户取消选择，不显示错误提示
          if (err.errMsg && !err.errMsg.includes('cancel')) {
            uni.showToast({
              title: '选择文件失败',
              icon: 'none'
            });
          }
        }
      });
      // #endif
      
      // #ifndef MP-WEIXIN
      // 其他平台（H5、APP等）使用 uni.chooseFile
      uni.chooseFile({
        count: 1,
        type: 'file',
        extension: ['pdf', 'doc', 'docx', 'ppt', 'pptx', 'jpg', 'jpeg', 'png'],
        success: (res) => {
          console.log('选择的文件:', res);
          if (res.tempFiles && res.tempFiles.length > 0) {
            this.handleFileSelected(res.tempFiles[0]);
          }
        },
        fail: (err) => {
          console.error('选择文件失败:', err);
          uni.showToast({
            title: '选择文件失败',
            icon: 'none'
          });
        }
      });
      // #endif
    },
    handleGradeChange(e) {
      const index = e.detail.value;
      if (this.gradeOptions[index]) {
        this.formData.grade = this.gradeOptions[index].label;
      }
    },
    handleSubjectChange(e) {
      const index = e.detail.value;
      if (this.subjectOptions[index]) {
        this.formData.subject = this.subjectOptions[index].label;
      }
    },
    handleTypeChange(e) {
      this.formData.type = this.TYPES[e.detail.value];
    },
    handlePointsChange(e) {
      const pointsMap = ['0', '5', '10', '20'];
      this.formData.points = pointsMap[e.detail.value];
    },
    async handleSubmit() {
      if (!this.formData.title.trim()) {
        uni.showToast({
          title: '请输入资料标题',
          icon: 'none'
        });
        return;
      }

      if (!this.selectedFilePath) {
        uni.showToast({
          title: '请选择要上传的文件',
          icon: 'none'
        });
        return;
      }

      // 检查登录状态
      const userInfo = uni.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        uni.showModal({
          title: '未登录',
          content: '请先登录后再上传资源',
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

      if (this.isUploading) {
        return;
      }

      this.isUploading = true;
      uni.showLoading({
        title: '正在上传...',
        mask: true
      });

      try {
        const request = require('@/utils/request').request;
        const baseURL = require('@/utils/request').baseURL;
        const token = uni.getStorageSync('token') || uni.getStorageSync('accessToken') || '';

        // 第一步：上传文件到OSS
        const uploadResult = await new Promise((resolve, reject) => {
          uni.uploadFile({
            url: baseURL + '/api/v1/files',
            filePath: this.selectedFilePath,
            name: 'file',
            header: {
              'Authorization': 'Bearer ' + token
            },
            success: (res) => {
              try {
                const data = typeof res.data === 'string' ? JSON.parse(res.data) : res.data;
                if (data.code === '00000') {
                  resolve(data.data);
                } else {
                  reject(new Error(data.msg || '文件上传失败'));
                }
              } catch (e) {
                reject(new Error('解析上传响应失败'));
              }
            },
            fail: (err) => {
              console.error('文件上传失败:', err);
              reject(new Error('文件上传失败，请检查网络连接'));
            }
          });
        });

        console.log('文件上传成功:', uploadResult);
        const fileUrl = uploadResult.url;
        const fileName = uploadResult.name;

        // 获取文件扩展名
        const fileExt = fileName.split('.').pop()?.toLowerCase() || '';
        const fileTypeMap = {
          'pdf': 'pdf',
          'doc': 'doc',
          'docx': 'doc',
          'ppt': 'ppt',
          'pptx': 'ppt',
          'jpg': 'image',
          'jpeg': 'image',
          'png': 'image'
        };
        const fileType = fileTypeMap[fileExt] || 'other';

        // 第二步：创建资源记录
        // 将年级和科目标签转换为字典值
        const gradeValue = this.gradeMap[this.formData.grade];
        const subjectValue = this.subjectMap[this.formData.subject];
        
        if (!gradeValue) {
          throw new Error('年级数据错误，请重新选择年级');
        }
        if (!subjectValue) {
          throw new Error('科目数据错误，请重新选择科目');
        }

        const resourceData = {
          id: null, // 新建资源，id为null（由数据库自动生成）
          userId: userInfo.userId || userInfo.id,
          title: this.formData.title.trim(),
          description: '',
          grade: String(gradeValue), // 转换为字符串
          subject: String(subjectValue), // 转换为字符串
          version: this.formData.version,
          type: this.formData.type,
          fileUrl: fileUrl,
          storageType: 1, // 直接下载方式
          baiduShareUrl: null,
          baiduExtractCode: null,
          previewUrl: null,
          fileName: fileName,
          fileSize: this.selectedFileSize,
          fileType: fileType,
          pointsRequired: parseInt(this.formData.points) || 0,
          downloadCount: 0,
          likeCount: 0,
          favoriteCount: 0,
          status: 2, // 审核中
          isFeatured: 0
        };

        const createResult = await request({
          url: '/api/v1/resources',
          method: 'POST',
          data: resourceData
        });

        if (createResult.code === '00000') {
          uni.hideLoading();
          this.isUploading = false;
          this.isSuccess = true;
          uni.showToast({
            title: '上传成功',
            icon: 'success'
          });
        } else {
          throw new Error(createResult.msg || '创建资源失败');
        }
      } catch (error) {
        console.error('上传失败:', error);
        uni.hideLoading();
        this.isUploading = false;
        uni.showToast({
          title: error.message || '上传失败，请重试',
          icon: 'none',
          duration: 2000
        });
      }
    },
    handleContinue() {
      this.isSuccess = false;
      // 重置表单，使用字典数据的第一个选项作为默认值
      const defaultGrade = this.grades.length > 0 ? this.grades[0].label : (this.GRADES.length > 0 ? this.GRADES[0] : '');
      const defaultSubject = this.subjects.length > 0 ? this.subjects[0].label : (this.SUBJECTS.length > 0 ? this.SUBJECTS[0] : '');
      
      this.formData = {
        title: '',
        grade: defaultGrade,
        subject: defaultSubject,
        type: TYPES[0],
        version: VERSIONS[0],
        points: '5'
      };
      this.selectedFileName = '';
      this.selectedFilePath = '';
      this.selectedFileSize = 0;
    },
    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return '0 B';
      const k = 1024;
      const sizes = ['B', 'KB', 'MB', 'GB'];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i];
    },
    handleTabChange(tabId) {
      this.currentTab = tabId;
      console.log('切换到:', tabId);
    }
  }
};
</script>

<style scoped lang="scss">
.upload-view {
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
  gap: 48rpx;
}

/* Success View */
.success-view {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 160rpx 0;
  text-align: center;
  animation: zoomIn 0.5s ease-out;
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

.success-icon-wrapper {
  width: 160rpx;
  height: 160rpx;
  background-color: #dcfce7;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32rpx;
}

.success-icon {
  font-size: 96rpx;
}

.success-title {
  font-size: 48rpx;
  font-weight: 900;
  color: #1f2937;
  margin-bottom: 16rpx;
  display: block;
}

.success-message {
  font-size: 28rpx;
  color: #6b7280;
  line-height: 1.8;
  padding: 0 64rpx;
  margin-bottom: 64rpx;
  display: block;
}

.success-button {
  background-color: #2563eb;
  color: #fff;
  padding: 24rpx 64rpx;
  border-radius: 40rpx;
  font-weight: 900;
  box-shadow: 0 16rpx 32rpx rgba(37, 99, 235, 0.3);
  transition: all 0.2s;
  
  &:active {
    transform: scale(0.98);
  }
}

.button-text {
  font-size: 32rpx;
}

/* Upload Form */
.upload-form {
  display: flex;
  flex-direction: column;
  gap: 48rpx;
}

/* Info Banner */
.info-banner {
  background-color: #dbeafe;
  border: 2rpx solid #bfdbfe;
  padding: 32rpx;
  border-radius: 24rpx;
  display: flex;
  gap: 24rpx;
  align-items: flex-start;
}

.info-icon {
  font-size: 40rpx;
  flex-shrink: 0;
  margin-top: 4rpx;
}

.info-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.info-title {
  font-size: 24rpx;
  font-weight: 900;
  color: #1e40af;
  margin-bottom: 8rpx;
  display: block;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.info-item {
  font-size: 24rpx;
  color: #1e3a8a;
  line-height: 1.6;
  display: block;
}

/* Upload Area */
.upload-area {
  border: 4rpx dashed #d1d5db;
  border-radius: 32rpx;
  padding: 64rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background-color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  
  &:active {
    border-color: #60a5fa;
    background-color: rgba(96, 165, 250, 0.05);
  }
}

.file-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  z-index: 1;
}

.upload-icon {
  font-size: 80rpx;
  margin-bottom: 16rpx;
}

.upload-text {
  font-size: 28rpx;
  font-weight: 700;
  color: #4b5563;
  margin-bottom: 8rpx;
  display: block;
}

.upload-hint {
  font-size: 24rpx;
  color: #9ca3af;
  display: block;
}

.selected-file-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  margin-top: 16rpx;
}

.selected-file-name {
  font-size: 28rpx;
  color: #2563eb;
  font-weight: 700;
  display: block;
  text-align: center;
  word-break: break-all;
}

.selected-file-size {
  font-size: 24rpx;
  color: #9ca3af;
  display: block;
}

/* Form Fields */
.form-fields {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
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
  font-size: 28rpx;
  font-weight: 900;
  color: #374151;
  display: block;
}

.form-input,
.form-select {
  width: 100%;
  padding: 24rpx;
  border-radius: 24rpx;
  border: 2rpx solid #e5e7eb;
  background-color: #fff;
  font-size: 28rpx;
  transition: all 0.2s;
}

.form-input {
  &:focus {
    border-color: #60a5fa;
    box-shadow: 0 0 0 4rpx rgba(96, 165, 250, 0.1);
  }
}

.form-select {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.select-text {
  font-size: 28rpx;
  color: #1f2937;
}

.select-arrow {
  font-size: 24rpx;
  color: #9ca3af;
}

/* Submit Button */
.submit-button {
  width: 100%;
  background-color: #2563eb;
  color: #fff;
  padding: 32rpx 0;
  border-radius: 32rpx;
  font-weight: 900;
  box-shadow: 0 16rpx 32rpx rgba(37, 99, 235, 0.3);
  transition: all 0.2s;
  text-align: center;
  
  &:active {
    transform: scale(0.98);
  }
}

.submit-button-disabled {
  opacity: 0.5;
}

.submit-text {
  font-size: 32rpx;
  color: #fff;
}

/* Agreement Text */
.agreement-text {
  font-size: 20rpx;
  color: #9ca3af;
  text-align: center;
  line-height: 1.8;
  padding: 0 32rpx;
  display: block;
}
</style>


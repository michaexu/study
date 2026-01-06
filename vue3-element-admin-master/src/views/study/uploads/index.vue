<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>批量上传资源</span>
        </div>
      </template>

      <el-form
        ref="uploadFormRef"
        :model="uploadForm"
        :rules="rules"
        label-width="120px"
        style="max-width: 800px"
      >
        <el-form-item label="目录路径" prop="directoryPath" required>
          <el-input
            v-model="uploadForm.directoryPath"
            placeholder="请输入要上传的文件目录路径，例如：/home/user/documents"
            clearable
          />
          <div class="form-item-tip">
            <el-text type="info" size="small">
              请输入服务器上的目录路径，系统将遍历该目录下的所有文件并上传到OSS
            </el-text>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            v-hasPerm="['study:resources:add']"
            type="primary"
            :loading="uploading"
            icon="upload"
            @click="handleBatchUpload"
          >
            开始上传
          </el-button>
          <el-button icon="refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 上传结果展示 -->
      <el-divider v-if="uploadResult" />
      <div v-if="uploadResult" class="result-container">
        <el-alert :title="uploadResultTitle" :type="uploadResultType" :closable="false" show-icon>
          <template #default>
            <div class="result-content">
              <pre>{{ uploadResult }}</pre>
            </div>
          </template>
        </el-alert>
      </div>
    </el-card>

    <!-- OSS文件列表 -->
    <el-card shadow="never" class="mt-4">
      <template #header>
        <div class="card-header">
          <span>OSS文件列表</span>
          <div>
            <el-input
              v-model="filePrefix"
              placeholder="文件前缀过滤（可选）"
              style="width: 200px; margin-right: 10px"
              clearable
            />
            <el-button type="primary" icon="search" @click="handleListFiles">查询</el-button>
            <el-button icon="refresh" @click="handleRefreshFiles">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table v-loading="fileListLoading" :data="fileList" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="fileName" label="文件名" min-width="300" show-overflow-tooltip />
        <el-table-column prop="fileSize" label="文件大小" width="120" align="right">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="contentType" label="文件类型" width="120" />
        <el-table-column prop="lastModified" label="最后修改时间" width="180" align="center">
          <template #default="scope">
            {{ formatDateTime(scope.row.lastModified) }}
          </template>
        </el-table-column>
        <el-table-column prop="fileUrl" label="文件URL" min-width="300" show-overflow-tooltip>
          <template #default="scope">
            <el-link :href="scope.row.fileUrl" target="_blank" type="primary">
              {{ scope.row.fileUrl }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="120" align="center">
          <template #default="scope">
            <el-button
              v-hasPerm="['study:resources:delete']"
              type="danger"
              size="small"
              link
              icon="delete"
              @click="handleDeleteFile(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="fileList.length === 0 && !fileListLoading" class="empty-state">
        <el-empty description="暂无文件" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
defineOptions({
  name: "BatchUpload",
  inheritAttrs: false,
});

import ResourcesAPI from "@/api/study/resources-api";
import FileAPI, { FileItemVO } from "@/api/file-api";

const uploadFormRef = ref();

const uploading = ref(false);
const uploadResult = ref<string>("");
const uploadResultType = ref<"success" | "warning" | "error" | "info">("info");
const uploadResultTitle = ref("上传结果");

const fileListLoading = ref(false);
const fileList = ref<FileItemVO[]>([]);
const filePrefix = ref<string>("");

const uploadForm = reactive({
  directoryPath: "",
});

const rules = {
  directoryPath: [{ required: true, message: "请输入目录路径", trigger: "blur" }],
};

/** 批量上传 */
function handleBatchUpload() {
  uploadFormRef.value.validate((valid: boolean) => {
    if (valid) {
      uploading.value = true;
      uploadResult.value = "";
      uploadResultTitle.value = "上传中...";
      uploadResultType.value = "info";

      ResourcesAPI.batchUpload(uploadForm.directoryPath)
        .then((data: string) => {
          uploadResult.value = data;
          uploadResultTitle.value = "上传完成";
          uploadResultType.value = "success";
          ElMessage.success("批量上传完成，请查看详细结果");
          // 上传成功后刷新文件列表
          handleListFiles();
        })
        .catch((error: any) => {
          const errorMsg = error?.message || error?.msg || "上传失败，请稍后重试";
          uploadResult.value = errorMsg;
          uploadResultTitle.value = "上传失败";
          uploadResultType.value = "error";
          ElMessage.error(errorMsg);
        })
        .finally(() => {
          uploading.value = false;
        });
    }
  });
}

/** 重置表单 */
function handleReset() {
  uploadFormRef.value.resetFields();
  uploadResult.value = "";
  uploadResultTitle.value = "上传结果";
  uploadResultType.value = "info";
}

/** 列出文件 */
function handleListFiles() {
  fileListLoading.value = true;
  FileAPI.list(filePrefix.value || undefined)
    .then((data: FileItemVO[]) => {
      fileList.value = data;
      ElMessage.success(`共找到 ${data.length} 个文件`);
    })
    .catch((error: any) => {
      const errorMsg = error?.message || error?.msg || "获取文件列表失败";
      ElMessage.error(errorMsg);
    })
    .finally(() => {
      fileListLoading.value = false;
    });
}

/** 刷新文件列表 */
function handleRefreshFiles() {
  filePrefix.value = "";
  handleListFiles();
}

/** 删除文件 */
function handleDeleteFile(file: FileItemVO) {
  ElMessageBox.confirm(`确认删除文件 "${file.fileName}" 吗？`, "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      fileListLoading.value = true;
      FileAPI.delete(file.fileUrl)
        .then(() => {
          ElMessage.success("删除成功");
          handleListFiles();
        })
        .catch((error: any) => {
          const errorMsg = error?.message || error?.msg || "删除失败";
          ElMessage.error(errorMsg);
        })
        .finally(() => {
          fileListLoading.value = false;
        });
    })
    .catch(() => {
      ElMessage.info("已取消删除");
    });
}

/** 格式化文件大小 */
function formatFileSize(bytes: number): string {
  if (bytes === 0) return "0 B";
  const k = 1024;
  const sizes = ["B", "KB", "MB", "GB", "TB"];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + " " + sizes[i];
}

/** 格式化日期时间 */
function formatDateTime(dateTime: string): string {
  if (!dateTime) return "-";
  try {
    const date = new Date(dateTime);
    return date.toLocaleString("zh-CN", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
    });
  } catch {
    return dateTime;
  }
}

onMounted(() => {
  handleListFiles();
});
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.form-item-tip {
  margin-top: 8px;
}

.result-container {
  margin-top: 20px;
}

.result-content {
  margin-top: 10px;
  pre {
    margin: 0;
    padding: 0;
    white-space: pre-wrap;
    word-wrap: break-word;
    font-family: "Monaco", "Menlo", "Ubuntu Mono", "Consolas", "source-code-pro", monospace;
    font-size: 13px;
    line-height: 1.6;
  }
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

.mt-4 {
  margin-top: 20px;
}
</style>

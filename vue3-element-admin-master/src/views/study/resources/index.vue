<template>
  <div class="app-container">
    <div class="search-container">
      <el-form ref="queryFormRef" :model="queryParams" :inline="true">
        <el-form-item class="search-buttons">
          <el-button type="primary" icon="search" @click="handleQuery">搜索</el-button>
          <el-button icon="refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card shadow="never">
      <div class="mb-10px">
        <el-button
            v-hasPerm="['study:resources:add']"
            type="success"
            icon="plus"
            @click="handleOpenDialog()"
        >新增</el-button>
        <el-button
            v-hasPerm="['study:resources:delete']"
            type="danger"
            :disabled="removeIds.length === 0"
            icon="delete"
            @click="handleDelete()"
        >删除</el-button>
      </div>

      <el-table
        ref="dataTableRef"
        v-loading="loading"
        :data="pageData"
        highlight-current-row
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />
              <el-table-column
                key="id"
                label="资源ID"
                prop="id"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="userId"
                label="上传用户ID"
                prop="userId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="title"
                label="资源标题"
                prop="title"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="description"
                label="资源描述"
                prop="description"
                min-width="150"
                align="center"
              />
              <el-table-column label="适用年级" width="150" align="center">
                <template #default="scope">
                  <DictLabel v-model="scope.row.grade" code="grade" />
                </template>
              </el-table-column>
              <el-table-column label="科目" width="150" align="center">
                <template #default="scope">
                  <DictLabel v-model="scope.row.subject" code="subject" />
                </template>
              </el-table-column>
              <el-table-column
                key="version"
                label="教材版本（人教版、北师大版等）"
                prop="version"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="type"
                label="资源类型（试卷、课件、电子书、手抄报、笔记）"
                prop="type"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="fileUrl"
                label="文件下载地址（直接下载方式）"
                prop="fileUrl"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="storageType"
                label="存储类型：1-直接下载，2-百度网盘"
                prop="storageType"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="baiduShareUrl"
                label="百度网盘分享链接"
                prop="baiduShareUrl"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="baiduExtractCode"
                label="百度网盘提取码"
                prop="baiduExtractCode"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="previewUrl"
                label="预览图地址"
                prop="previewUrl"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="fileName"
                label="原始文件名"
                prop="fileName"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="fileSize"
                label="文件大小（字节）"
                prop="fileSize"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="fileType"
                label="文件类型（pdf、doc、ppt等）"
                prop="fileType"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="pointsRequired"
                label="所需积分（0表示免费）"
                prop="pointsRequired"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="downloadCount"
                label="下载次数"
                prop="downloadCount"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="likeCount"
                label="点赞数"
                prop="likeCount"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="favoriteCount"
                label="收藏数"
                prop="favoriteCount"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="status"
                label="状态：0-下架，1-上架，2-审核中"
                prop="status"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="isFeatured"
                label="是否推荐：0-否，1-是"
                prop="isFeatured"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="createdAt"
                label="创建时间"
                prop="createdAt"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="updatedAt"
                label="更新时间"
                prop="updatedAt"
                min-width="150"
                align="center"
              />
        <el-table-column fixed="right" label="操作" width="220">
          <template #default="scope">
            <el-button
                v-hasPerm="['study:resources:edit']"
                type="primary"
                size="small"
                link
                icon="edit"
                @click="handleOpenDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
                v-hasPerm="['study:resources:delete']"
                type="danger"
                size="small"
                link
                icon="delete"
                @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
          v-if="total > 0"
          v-model:total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="handleQuery()"
      />
    </el-card>

    <!-- 资源表单弹窗 -->
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="500px"
        @close="handleCloseDialog"
    >
      <el-form ref="dataFormRef" :model="formData" :rules="rules" label-width="100px">
                <el-form-item label="资源ID" prop="id">
                      <el-input
                          v-model="formData.id"
                          placeholder="资源ID"
                      />
                </el-form-item>

                <el-form-item label="上传用户ID" prop="userId">
                      <el-input
                          v-model="formData.userId"
                          placeholder="上传用户ID"
                      />
                </el-form-item>

                <el-form-item label="资源标题" prop="title">
                      <el-input
                          v-model="formData.title"
                          placeholder="资源标题"
                      />
                </el-form-item>

                <el-form-item label="资源描述" prop="description">
                      <el-input
                          v-model="formData.description"
                          placeholder="资源描述"
                      />
                </el-form-item>

                <el-form-item label="适用年级" prop="grade">
                          <Dict v-model="formData.grade" code="grade" />
                </el-form-item>

                <el-form-item label="科目" prop="subject">
                          <Dict v-model="formData.subject" code="subject" />
                </el-form-item>

                <el-form-item label="教材版本（人教版、北师大版等）" prop="version">
                      <el-input
                          v-model="formData.version"
                          placeholder="教材版本（人教版、北师大版等）"
                      />
                </el-form-item>

                <el-form-item label="资源类型（试卷、课件、电子书、手抄报、笔记）" prop="type">
                      <el-input
                          v-model="formData.type"
                          placeholder="资源类型（试卷、课件、电子书、手抄报、笔记）"
                      />
                </el-form-item>

                <el-form-item label="文件下载地址（直接下载方式）" prop="fileUrl">
                      <el-input
                          v-model="formData.fileUrl"
                          placeholder="文件下载地址（直接下载方式）"
                      />
                </el-form-item>

                <el-form-item label="存储类型：1-直接下载，2-百度网盘" prop="storageType">
                      <el-input
                          v-model="formData.storageType"
                          placeholder="存储类型：1-直接下载，2-百度网盘"
                      />
                </el-form-item>

                <el-form-item label="百度网盘分享链接" prop="baiduShareUrl">
                      <el-input
                          v-model="formData.baiduShareUrl"
                          placeholder="百度网盘分享链接"
                      />
                </el-form-item>

                <el-form-item label="百度网盘提取码" prop="baiduExtractCode">
                      <el-input
                          v-model="formData.baiduExtractCode"
                          placeholder="百度网盘提取码"
                      />
                </el-form-item>

                <el-form-item label="预览图地址" prop="previewUrl">
                      <el-input
                          v-model="formData.previewUrl"
                          placeholder="预览图地址"
                      />
                </el-form-item>

                <el-form-item label="原始文件名" prop="fileName">
                      <el-input
                          v-model="formData.fileName"
                          placeholder="原始文件名"
                      />
                </el-form-item>

                <el-form-item label="文件大小（字节）" prop="fileSize">
                      <el-input
                          v-model="formData.fileSize"
                          placeholder="文件大小（字节）"
                      />
                </el-form-item>

                <el-form-item label="文件类型（pdf、doc、ppt等）" prop="fileType">
                      <el-input
                          v-model="formData.fileType"
                          placeholder="文件类型（pdf、doc、ppt等）"
                      />
                </el-form-item>

                <el-form-item label="所需积分（0表示免费）" prop="pointsRequired">
                      <el-input
                          v-model="formData.pointsRequired"
                          placeholder="所需积分（0表示免费）"
                      />
                </el-form-item>

                <el-form-item label="下载次数" prop="downloadCount">
                      <el-input
                          v-model="formData.downloadCount"
                          placeholder="下载次数"
                      />
                </el-form-item>

                <el-form-item label="点赞数" prop="likeCount">
                      <el-input
                          v-model="formData.likeCount"
                          placeholder="点赞数"
                      />
                </el-form-item>

                <el-form-item label="收藏数" prop="favoriteCount">
                      <el-input
                          v-model="formData.favoriteCount"
                          placeholder="收藏数"
                      />
                </el-form-item>

                <el-form-item label="状态：0-下架，1-上架，2-审核中" prop="status">
                      <el-input
                          v-model="formData.status"
                          placeholder="状态：0-下架，1-上架，2-审核中"
                      />
                </el-form-item>

                <el-form-item label="是否推荐：0-否，1-是" prop="isFeatured">
                      <el-input
                          v-model="formData.isFeatured"
                          placeholder="是否推荐：0-否，1-是"
                      />
                </el-form-item>

                <el-form-item label="创建时间" prop="createdAt">
                      <el-date-picker
                          v-model="formData.createdAt"
                          type="datetime"
                          placeholder="创建时间"
                          value-format="YYYY-MM-DD HH:mm:ss"
                      />
                </el-form-item>

                <el-form-item label="更新时间" prop="updatedAt">
                      <el-date-picker
                          v-model="formData.updatedAt"
                          type="datetime"
                          placeholder="更新时间"
                          value-format="YYYY-MM-DD HH:mm:ss"
                      />
                </el-form-item>

      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="handleSubmit()">确定</el-button>
          <el-button @click="handleCloseDialog()">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  defineOptions({
    name: "Resources",
    inheritAttrs: false,
  });

  import ResourcesAPI, { ResourcesPageVO, ResourcesForm, ResourcesPageQuery } from "@/api/study/resources-api";

  const queryFormRef = ref();
  const dataFormRef = ref();

  const loading = ref(false);
  const removeIds = ref<number[]>([]);
  const total = ref(0);

  const queryParams = reactive<ResourcesPageQuery>({
    pageNum: 1,
    pageSize: 10,
  });

  // 资源表格数据
  const pageData = ref<ResourcesPageVO[]>([]);

  // 弹窗
  const dialog = reactive({
    title: "",
    visible: false,
  });

  // 资源表单数据
  const formData = reactive<ResourcesForm>({});

  // 资源表单校验规则
  const rules = reactive({
                      id: [{ required: true, message: "请输入资源ID", trigger: "blur" }],
                      userId: [{ required: true, message: "请输入上传用户ID", trigger: "blur" }],
                      title: [{ required: true, message: "请输入资源标题", trigger: "blur" }],
                      grade: [{ required: true, message: "请输入适用年级", trigger: "blur" }],
                      subject: [{ required: true, message: "请输入科目", trigger: "blur" }],
                      version: [{ required: true, message: "请输入教材版本（人教版、北师大版等）", trigger: "blur" }],
                      type: [{ required: true, message: "请输入资源类型（试卷、课件、电子书、手抄报、笔记）", trigger: "blur" }],
                      storageType: [{ required: true, message: "请输入存储类型：1-直接下载，2-百度网盘", trigger: "blur" }],
                      pointsRequired: [{ required: true, message: "请输入所需积分（0表示免费）", trigger: "blur" }],
                      downloadCount: [{ required: true, message: "请输入下载次数", trigger: "blur" }],
                      likeCount: [{ required: true, message: "请输入点赞数", trigger: "blur" }],
                      favoriteCount: [{ required: true, message: "请输入收藏数", trigger: "blur" }],
                      status: [{ required: true, message: "请输入状态：0-下架，1-上架，2-审核中", trigger: "blur" }],
                      isFeatured: [{ required: true, message: "请输入是否推荐：0-否，1-是", trigger: "blur" }],
                      createdAt: [{ required: true, message: "请输入创建时间", trigger: "blur" }],
                      updatedAt: [{ required: true, message: "请输入更新时间", trigger: "blur" }],
  });

  /** 查询资源 */
  function handleQuery() {
    loading.value = true;
          ResourcesAPI.getPage(queryParams)
        .then((data) => {
          pageData.value = data.list;
          total.value = data.total;
        })
        .finally(() => {
          loading.value = false;
        });
  }

  /** 重置资源查询 */
  function handleResetQuery() {
    queryFormRef.value!.resetFields();
    queryParams.pageNum = 1;
    handleQuery();
  }

  /** 行复选框选中记录选中ID集合 */
  function handleSelectionChange(selection: any) {
    removeIds.value = selection.map((item: any) => item.id);
  }

  /** 打开资源弹窗 */
  function handleOpenDialog(id?: number) {
    dialog.visible = true;
    if (id) {
      dialog.title = "修改资源";
            ResourcesAPI.getFormData(id).then((data) => {
        Object.assign(formData, data);
      });
    } else {
      dialog.title = "新增资源";
    }
  }

  /** 提交资源表单 */
  function handleSubmit() {
    dataFormRef.value.validate((valid: any) => {
      if (valid) {
        loading.value = true;
        const id = formData.id;
        if (id) {
                ResourcesAPI.update(id, formData)
              .then(() => {
                ElMessage.success("修改成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        } else {
                ResourcesAPI.create(formData)
              .then(() => {
                ElMessage.success("新增成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        }
      }
    });
  }

  /** 关闭资源弹窗 */
  function handleCloseDialog() {
    dialog.visible = false;
    dataFormRef.value.resetFields();
    dataFormRef.value.clearValidate();
    formData.id = undefined;
  }

  /** 删除资源 */
  function handleDelete(id?: number) {
    const ids = [id || removeIds.value].join(",");
    if (!ids) {
      ElMessage.warning("请勾选删除项");
      return;
    }

    ElMessageBox.confirm("确认删除已选中的数据项?", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }).then(
        () => {
          loading.value = true;
                ResourcesAPI.deleteByIds(ids)
              .then(() => {
                ElMessage.success("删除成功");
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        },
        () => {
          ElMessage.info("已取消删除");
        }
    );
  }

  onMounted(() => {
    handleQuery();
  });
</script>

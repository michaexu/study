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
            v-hasPerm="['study:wishes:add']"
            type="success"
            icon="plus"
            @click="handleOpenDialog()"
        >新增</el-button>
        <el-button
            v-hasPerm="['study:wishes:delete']"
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
                label="愿望ID"
                prop="id"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="userId"
                label="发布用户ID"
                prop="userId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="title"
                label="愿望标题"
                prop="title"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="description"
                label="愿望描述"
                prop="description"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="grade"
                label="年级"
                prop="grade"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="subject"
                label="科目"
                prop="subject"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="likes"
                label="点赞数"
                prop="likes"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="targetLikes"
                label="目标点赞数"
                prop="targetLikes"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="commentCount"
                label="评论数"
                prop="commentCount"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="status"
                label="状态：active-进行中，met-已达成，closed-已关闭"
                prop="status"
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
                v-hasPerm="['study:wishes:edit']"
                type="primary"
                size="small"
                link
                icon="edit"
                @click="handleOpenDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
                v-hasPerm="['study:wishes:delete']"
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

    <!-- 愿望表单弹窗 -->
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="500px"
        @close="handleCloseDialog"
    >
      <el-form ref="dataFormRef" :model="formData" :rules="rules" label-width="100px">
                <el-form-item label="愿望ID" prop="id">
                      <el-input
                          v-model="formData.id"
                          placeholder="愿望ID"
                      />
                </el-form-item>

                <el-form-item label="发布用户ID" prop="userId">
                      <el-input
                          v-model="formData.userId"
                          placeholder="发布用户ID"
                      />
                </el-form-item>

                <el-form-item label="愿望标题" prop="title">
                      <el-input
                          v-model="formData.title"
                          placeholder="愿望标题"
                      />
                </el-form-item>

                <el-form-item label="愿望描述" prop="description">
                      <el-input
                          v-model="formData.description"
                          placeholder="愿望描述"
                      />
                </el-form-item>

                <el-form-item label="年级" prop="grade">
                      <el-input
                          v-model="formData.grade"
                          placeholder="年级"
                      />
                </el-form-item>

                <el-form-item label="科目" prop="subject">
                      <el-input
                          v-model="formData.subject"
                          placeholder="科目"
                      />
                </el-form-item>

                <el-form-item label="点赞数" prop="likes">
                      <el-input
                          v-model="formData.likes"
                          placeholder="点赞数"
                      />
                </el-form-item>

                <el-form-item label="目标点赞数" prop="targetLikes">
                      <el-input
                          v-model="formData.targetLikes"
                          placeholder="目标点赞数"
                      />
                </el-form-item>

                <el-form-item label="评论数" prop="commentCount">
                      <el-input
                          v-model="formData.commentCount"
                          placeholder="评论数"
                      />
                </el-form-item>

                <el-form-item label="状态：active-进行中，met-已达成，closed-已关闭" prop="status">
                      <el-input
                          v-model="formData.status"
                          placeholder="状态：active-进行中，met-已达成，closed-已关闭"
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
    name: "Wishes",
    inheritAttrs: false,
  });

  import WishesAPI, { WishesPageVO, WishesForm, WishesPageQuery } from "@/api/study/wishes-api";

  const queryFormRef = ref();
  const dataFormRef = ref();

  const loading = ref(false);
  const removeIds = ref<number[]>([]);
  const total = ref(0);

  const queryParams = reactive<WishesPageQuery>({
    pageNum: 1,
    pageSize: 10,
  });

  // 愿望表格数据
  const pageData = ref<WishesPageVO[]>([]);

  // 弹窗
  const dialog = reactive({
    title: "",
    visible: false,
  });

  // 愿望表单数据
  const formData = reactive<WishesForm>({});

  // 愿望表单校验规则
  const rules = reactive({
                      id: [{ required: true, message: "请输入愿望ID", trigger: "blur" }],
                      userId: [{ required: true, message: "请输入发布用户ID", trigger: "blur" }],
                      title: [{ required: true, message: "请输入愿望标题", trigger: "blur" }],
                      grade: [{ required: true, message: "请输入年级", trigger: "blur" }],
                      subject: [{ required: true, message: "请输入科目", trigger: "blur" }],
                      likes: [{ required: true, message: "请输入点赞数", trigger: "blur" }],
                      targetLikes: [{ required: true, message: "请输入目标点赞数", trigger: "blur" }],
                      commentCount: [{ required: true, message: "请输入评论数", trigger: "blur" }],
                      status: [{ required: true, message: "请输入状态：active-进行中，met-已达成，closed-已关闭", trigger: "blur" }],
                      createdAt: [{ required: true, message: "请输入创建时间", trigger: "blur" }],
                      updatedAt: [{ required: true, message: "请输入更新时间", trigger: "blur" }],
  });

  /** 查询愿望 */
  function handleQuery() {
    loading.value = true;
          WishesAPI.getPage(queryParams)
        .then((data) => {
          pageData.value = data.list;
          total.value = data.total;
        })
        .finally(() => {
          loading.value = false;
        });
  }

  /** 重置愿望查询 */
  function handleResetQuery() {
    queryFormRef.value!.resetFields();
    queryParams.pageNum = 1;
    handleQuery();
  }

  /** 行复选框选中记录选中ID集合 */
  function handleSelectionChange(selection: any) {
    removeIds.value = selection.map((item: any) => item.id);
  }

  /** 打开愿望弹窗 */
  function handleOpenDialog(id?: number) {
    dialog.visible = true;
    if (id) {
      dialog.title = "修改愿望";
            WishesAPI.getFormData(id).then((data) => {
        Object.assign(formData, data);
      });
    } else {
      dialog.title = "新增愿望";
    }
  }

  /** 提交愿望表单 */
  function handleSubmit() {
    dataFormRef.value.validate((valid: any) => {
      if (valid) {
        loading.value = true;
        const id = formData.id;
        if (id) {
                WishesAPI.update(id, formData)
              .then(() => {
                ElMessage.success("修改成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        } else {
                WishesAPI.create(formData)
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

  /** 关闭愿望弹窗 */
  function handleCloseDialog() {
    dialog.visible = false;
    dataFormRef.value.resetFields();
    dataFormRef.value.clearValidate();
    formData.id = undefined;
  }

  /** 删除愿望 */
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
                WishesAPI.deleteByIds(ids)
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

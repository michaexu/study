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
            v-hasPerm="['study:wish-comments:add']"
            type="success"
            icon="plus"
            @click="handleOpenDialog()"
        >新增</el-button>
        <el-button
            v-hasPerm="['study:wish-comments:delete']"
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
                label="评论ID"
                prop="id"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="wishId"
                label="愿望ID"
                prop="wishId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="userId"
                label="评论用户ID"
                prop="userId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="parentId"
                label="父评论ID（用于回复）"
                prop="parentId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="content"
                label="评论内容"
                prop="content"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="status"
                label="状态：0-删除，1-正常"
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
                v-hasPerm="['study:wish-comments:edit']"
                type="primary"
                size="small"
                link
                icon="edit"
                @click="handleOpenDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
                v-hasPerm="['study:wish-comments:delete']"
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

    <!-- 愿望评论表单弹窗 -->
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="500px"
        @close="handleCloseDialog"
    >
      <el-form ref="dataFormRef" :model="formData" :rules="rules" label-width="100px">
                <el-form-item label="评论ID" prop="id">
                      <el-input
                          v-model="formData.id"
                          placeholder="评论ID"
                      />
                </el-form-item>

                <el-form-item label="愿望ID" prop="wishId">
                      <el-input
                          v-model="formData.wishId"
                          placeholder="愿望ID"
                      />
                </el-form-item>

                <el-form-item label="评论用户ID" prop="userId">
                      <el-input
                          v-model="formData.userId"
                          placeholder="评论用户ID"
                      />
                </el-form-item>

                <el-form-item label="父评论ID（用于回复）" prop="parentId">
                      <el-input
                          v-model="formData.parentId"
                          placeholder="父评论ID（用于回复）"
                      />
                </el-form-item>

                <el-form-item label="评论内容" prop="content">
                      <el-input
                          v-model="formData.content"
                          placeholder="评论内容"
                      />
                </el-form-item>

                <el-form-item label="状态：0-删除，1-正常" prop="status">
                      <el-input
                          v-model="formData.status"
                          placeholder="状态：0-删除，1-正常"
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
    name: "WishComments",
    inheritAttrs: false,
  });

  import WishCommentsAPI, { WishCommentsPageVO, WishCommentsForm, WishCommentsPageQuery } from "@/api/study/wish-comments-api";

  const queryFormRef = ref();
  const dataFormRef = ref();

  const loading = ref(false);
  const removeIds = ref<number[]>([]);
  const total = ref(0);

  const queryParams = reactive<WishCommentsPageQuery>({
    pageNum: 1,
    pageSize: 10,
  });

  // 愿望评论表格数据
  const pageData = ref<WishCommentsPageVO[]>([]);

  // 弹窗
  const dialog = reactive({
    title: "",
    visible: false,
  });

  // 愿望评论表单数据
  const formData = reactive<WishCommentsForm>({});

  // 愿望评论表单校验规则
  const rules = reactive({
                      id: [{ required: true, message: "请输入评论ID", trigger: "blur" }],
                      wishId: [{ required: true, message: "请输入愿望ID", trigger: "blur" }],
                      userId: [{ required: true, message: "请输入评论用户ID", trigger: "blur" }],
                      content: [{ required: true, message: "请输入评论内容", trigger: "blur" }],
                      status: [{ required: true, message: "请输入状态：0-删除，1-正常", trigger: "blur" }],
                      createdAt: [{ required: true, message: "请输入创建时间", trigger: "blur" }],
                      updatedAt: [{ required: true, message: "请输入更新时间", trigger: "blur" }],
  });

  /** 查询愿望评论 */
  function handleQuery() {
    loading.value = true;
          WishCommentsAPI.getPage(queryParams)
        .then((data) => {
          pageData.value = data.list;
          total.value = data.total;
        })
        .finally(() => {
          loading.value = false;
        });
  }

  /** 重置愿望评论查询 */
  function handleResetQuery() {
    queryFormRef.value!.resetFields();
    queryParams.pageNum = 1;
    handleQuery();
  }

  /** 行复选框选中记录选中ID集合 */
  function handleSelectionChange(selection: any) {
    removeIds.value = selection.map((item: any) => item.id);
  }

  /** 打开愿望评论弹窗 */
  function handleOpenDialog(id?: number) {
    dialog.visible = true;
    if (id) {
      dialog.title = "修改愿望评论";
            WishCommentsAPI.getFormData(id).then((data) => {
        Object.assign(formData, data);
      });
    } else {
      dialog.title = "新增愿望评论";
    }
  }

  /** 提交愿望评论表单 */
  function handleSubmit() {
    dataFormRef.value.validate((valid: any) => {
      if (valid) {
        loading.value = true;
        const id = formData.id;
        if (id) {
                WishCommentsAPI.update(id, formData)
              .then(() => {
                ElMessage.success("修改成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        } else {
                WishCommentsAPI.create(formData)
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

  /** 关闭愿望评论弹窗 */
  function handleCloseDialog() {
    dialog.visible = false;
    dataFormRef.value.resetFields();
    dataFormRef.value.clearValidate();
    formData.id = undefined;
  }

  /** 删除愿望评论 */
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
                WishCommentsAPI.deleteByIds(ids)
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

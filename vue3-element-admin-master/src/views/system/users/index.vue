<template>
  <div class="app-container">
    <div class="search-container">
      <el-form ref="queryFormRef" :model="queryParams" :inline="true">
            <el-form-item label="用户ID" prop="id">
                      <el-input
                          v-model="queryParams.id"
                          placeholder="用户ID"
                          clearable
                          @keyup.enter="handleQuery()"
                      />
            </el-form-item>
            <el-form-item label="微信OpenID" prop="openid">
                      <el-input
                          v-model="queryParams.openid"
                          placeholder="微信OpenID"
                          clearable
                          @keyup.enter="handleQuery()"
                      />
            </el-form-item>
            <el-form-item label="微信UnionID" prop="unionid">
                      <el-input
                          v-model="queryParams.unionid"
                          placeholder="微信UnionID"
                          clearable
                          @keyup.enter="handleQuery()"
                      />
            </el-form-item>
            <el-form-item label="用户名/昵称" prop="username">
                      <el-input
                          v-model="queryParams.username"
                          placeholder="用户名/昵称"
                          clearable
                          @keyup.enter="handleQuery()"
                      />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
                      <el-input
                          v-model="queryParams.phone"
                          placeholder="手机号"
                          clearable
                          @keyup.enter="handleQuery()"
                      />
            </el-form-item>
        <el-form-item class="search-buttons">
          <el-button type="primary" icon="search" @click="handleQuery">搜索</el-button>
          <el-button icon="refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-card shadow="never">
      <div class="mb-10px">
        <el-button
            v-hasPerm="['system:users:add']"
            type="success"
            icon="plus"
            @click="handleOpenDialog()"
        >新增</el-button>
        <el-button
            v-hasPerm="['system:users:delete']"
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
                label="用户ID"
                prop="id"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="openid"
                label="微信OpenID"
                prop="openid"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="unionid"
                label="微信UnionID"
                prop="unionid"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="username"
                label="用户名/昵称"
                prop="username"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="avatar"
                label="头像URL"
                prop="avatar"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="grade"
                label="年级（一年级-六年级）"
                prop="grade"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="phone"
                label="手机号"
                prop="phone"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="email"
                label="邮箱"
                prop="email"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="role"
                label="角色：1-普通用户，2-管理员"
                prop="role"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="points"
                label="学习能量点（积分）"
                prop="points"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="totalContributions"
                label="总贡献量（上传资源数）"
                prop="totalContributions"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="status"
                label="状态：0-禁用，1-正常"
                prop="status"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="lastLoginAt"
                label="最后登录时间"
                prop="lastLoginAt"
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
                v-hasPerm="['system:users:edit']"
                type="primary"
                size="small"
                link
                icon="edit"
                @click="handleOpenDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
                v-hasPerm="['system:users:delete']"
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

    <!-- 小程序用户表表单弹窗 -->
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="500px"
        @close="handleCloseDialog"
    >
      <el-form ref="dataFormRef" :model="formData" :rules="rules" label-width="100px">
                <el-form-item label="年级（一年级-六年级）" prop="grade">
                      <el-input
                          v-model="formData.grade"
                          placeholder="年级（一年级-六年级）"
                      />
                </el-form-item>

                <el-form-item label="手机号" prop="phone">
                      <el-input
                          v-model="formData.phone"
                          placeholder="手机号"
                      />
                </el-form-item>

                <el-form-item label="角色：1-普通用户，2-管理员" prop="role">
                      <el-input
                          v-model="formData.role"
                          placeholder="角色：1-普通用户，2-管理员"
                      />
                </el-form-item>

                <el-form-item label="学习能量点（积分）" prop="points">
                      <el-input
                          v-model="formData.points"
                          placeholder="学习能量点（积分）"
                      />
                </el-form-item>

                <el-form-item label="总贡献量（上传资源数）" prop="totalContributions">
                      <el-input
                          v-model="formData.totalContributions"
                          placeholder="总贡献量（上传资源数）"
                      />
                </el-form-item>

                <el-form-item label="状态：0-禁用，1-正常" prop="status">
                      <el-input
                          v-model="formData.status"
                          placeholder="状态：0-禁用，1-正常"
                      />
                </el-form-item>

                <el-form-item label="最后登录时间" prop="lastLoginAt">
                      <el-date-picker
                          v-model="formData.lastLoginAt"
                          type="datetime"
                          placeholder="最后登录时间"
                          value-format="YYYY-MM-DD HH:mm:ss"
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
    name: "Users",
    inheritAttrs: false,
  });

  import UsersAPI, { UsersPageVO, UsersForm, UsersPageQuery } from "@/api/system/users-api";

  const queryFormRef = ref();
  const dataFormRef = ref();

  const loading = ref(false);
  const removeIds = ref<number[]>([]);
  const total = ref(0);

  const queryParams = reactive<UsersPageQuery>({
    pageNum: 1,
    pageSize: 10,
  });

  // 小程序用户表表格数据
  const pageData = ref<UsersPageVO[]>([]);

  // 弹窗
  const dialog = reactive({
    title: "",
    visible: false,
  });

  // 小程序用户表表单数据
  const formData = reactive<UsersForm>({});

  // 小程序用户表表单校验规则
  const rules = reactive({
                      role: [{ required: true, message: "请输入角色：1-普通用户，2-管理员", trigger: "blur" }],
                      points: [{ required: true, message: "请输入学习能量点（积分）", trigger: "blur" }],
                      totalContributions: [{ required: true, message: "请输入总贡献量（上传资源数）", trigger: "blur" }],
                      status: [{ required: true, message: "请输入状态：0-禁用，1-正常", trigger: "blur" }],
                      createdAt: [{ required: true, message: "请输入创建时间", trigger: "blur" }],
                      updatedAt: [{ required: true, message: "请输入更新时间", trigger: "blur" }],
  });

  /** 查询小程序用户表 */
  function handleQuery() {
    loading.value = true;
          UsersAPI.getPage(queryParams)
        .then((data) => {
          pageData.value = data.list;
          total.value = data.total;
        })
        .finally(() => {
          loading.value = false;
        });
  }

  /** 重置小程序用户表查询 */
  function handleResetQuery() {
    queryFormRef.value!.resetFields();
    queryParams.pageNum = 1;
    handleQuery();
  }

  /** 行复选框选中记录选中ID集合 */
  function handleSelectionChange(selection: any) {
    removeIds.value = selection.map((item: any) => item.id);
  }

  /** 打开小程序用户表弹窗 */
  function handleOpenDialog(id?: number) {
    dialog.visible = true;
    if (id) {
      dialog.title = "修改小程序用户表";
            UsersAPI.getFormData(id).then((data) => {
        Object.assign(formData, data);
      });
    } else {
      dialog.title = "新增小程序用户表";
    }
  }

  /** 提交小程序用户表表单 */
  function handleSubmit() {
    dataFormRef.value.validate((valid: any) => {
      if (valid) {
        loading.value = true;
        const id = formData.id;
        if (id) {
                UsersAPI.update(id, formData)
              .then(() => {
                ElMessage.success("修改成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        } else {
                UsersAPI.create(formData)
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

  /** 关闭小程序用户表弹窗 */
  function handleCloseDialog() {
    dialog.visible = false;
    dataFormRef.value.resetFields();
    dataFormRef.value.clearValidate();
    formData.id = undefined;
  }

  /** 删除小程序用户表 */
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
                UsersAPI.deleteByIds(ids)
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

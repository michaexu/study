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
            v-hasPerm="['study:user-sign-ins:add']"
            type="success"
            icon="plus"
            @click="handleOpenDialog()"
        >新增</el-button>
        <el-button
            v-hasPerm="['study:user-sign-ins:delete']"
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
                label="签到ID"
                prop="id"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="userId"
                label="用户ID"
                prop="userId"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="signDate"
                label="签到日期"
                prop="signDate"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="continuousDays"
                label="连续签到天数"
                prop="continuousDays"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="pointsReward"
                label="获得的积分奖励"
                prop="pointsReward"
                min-width="150"
                align="center"
              />
              <el-table-column
                key="createTime"
                label="签到时间"
                prop="createTime"
                min-width="150"
                align="center"
              />
        <el-table-column fixed="right" label="操作" width="220">
          <template #default="scope">
            <el-button
                v-hasPerm="['study:user-sign-ins:edit']"
                type="primary"
                size="small"
                link
                icon="edit"
                @click="handleOpenDialog(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
                v-hasPerm="['study:user-sign-ins:delete']"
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

    <!-- 用户签到记录表单弹窗 -->
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="500px"
        @close="handleCloseDialog"
    >
      <el-form ref="dataFormRef" :model="formData" :rules="rules" label-width="100px">
                <el-form-item label="签到ID" prop="id">
                      <el-input
                          v-model="formData.id"
                          placeholder="签到ID"
                      />
                </el-form-item>

                <el-form-item label="用户ID" prop="userId">
                      <el-input
                          v-model="formData.userId"
                          placeholder="用户ID"
                      />
                </el-form-item>

                <el-form-item label="签到日期" prop="signDate">
                      <el-date-picker
                          class="!w-[240px]"
                          v-model="formData.signDate"
                          type="date"
                          placeholder="签到日期"
                          value-format="YYYY-MM-DD"
                      />
                </el-form-item>

                <el-form-item label="连续签到天数" prop="continuousDays">
                      <el-input
                          v-model="formData.continuousDays"
                          placeholder="连续签到天数"
                      />
                </el-form-item>

                <el-form-item label="获得的积分奖励" prop="pointsReward">
                      <el-input
                          v-model="formData.pointsReward"
                          placeholder="获得的积分奖励"
                      />
                </el-form-item>

                <el-form-item label="签到时间" prop="createTime">
                      <el-date-picker
                          v-model="formData.createTime"
                          type="datetime"
                          placeholder="签到时间"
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
    name: "UserSignIns",
    inheritAttrs: false,
  });

  import UserSignInsAPI, { UserSignInsPageVO, UserSignInsForm, UserSignInsPageQuery } from "@/api/study/user-sign-ins-api";

  const queryFormRef = ref();
  const dataFormRef = ref();

  const loading = ref(false);
  const removeIds = ref<number[]>([]);
  const total = ref(0);

  const queryParams = reactive<UserSignInsPageQuery>({
    pageNum: 1,
    pageSize: 10,
  });

  // 用户签到记录表格数据
  const pageData = ref<UserSignInsPageVO[]>([]);

  // 弹窗
  const dialog = reactive({
    title: "",
    visible: false,
  });

  // 用户签到记录表单数据
  const formData = reactive<UserSignInsForm>({});

  // 用户签到记录表单校验规则
  const rules = reactive({
                      userId: [{ required: true, message: "请输入用户ID", trigger: "blur" }],
                      signDate: [{ required: true, message: "请输入签到日期", trigger: "blur" }],
                      continuousDays: [{ required: true, message: "请输入连续签到天数", trigger: "blur" }],
                      pointsReward: [{ required: true, message: "请输入获得的积分奖励", trigger: "blur" }],
                      createTime: [{ required: true, message: "请输入签到时间", trigger: "blur" }],
  });

  /** 查询用户签到记录 */
  function handleQuery() {
    loading.value = true;
          UserSignInsAPI.getPage(queryParams)
        .then((data) => {
          pageData.value = data.list;
          total.value = data.total;
        })
        .finally(() => {
          loading.value = false;
        });
  }

  /** 重置用户签到记录查询 */
  function handleResetQuery() {
    queryFormRef.value!.resetFields();
    queryParams.pageNum = 1;
    handleQuery();
  }

  /** 行复选框选中记录选中ID集合 */
  function handleSelectionChange(selection: any) {
    removeIds.value = selection.map((item: any) => item.id);
  }

  /** 打开用户签到记录弹窗 */
  function handleOpenDialog(id?: number) {
    dialog.visible = true;
    if (id) {
      dialog.title = "修改用户签到记录";
            UserSignInsAPI.getFormData(id).then((data) => {
        Object.assign(formData, data);
      });
    } else {
      dialog.title = "新增用户签到记录";
    }
  }

  /** 提交用户签到记录表单 */
  function handleSubmit() {
    dataFormRef.value.validate((valid: any) => {
      if (valid) {
        loading.value = true;
        const id = formData.id;
        if (id) {
                UserSignInsAPI.update(id, formData)
              .then(() => {
                ElMessage.success("修改成功");
                handleCloseDialog();
                handleResetQuery();
              })
              .finally(() => (loading.value = false));
        } else {
                UserSignInsAPI.create(formData)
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

  /** 关闭用户签到记录弹窗 */
  function handleCloseDialog() {
    dialog.visible = false;
    dataFormRef.value.resetFields();
    dataFormRef.value.clearValidate();
    formData.id = undefined;
  }

  /** 删除用户签到记录 */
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
                UserSignInsAPI.deleteByIds(ids)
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

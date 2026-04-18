<template>
  <div class="role-manage">
    <h1 class="page-title">角色管理</h1>

    <!-- 角色列表 -->
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>角色列表</span>
          <el-button type="primary" @click="handleAdd">新增角色</el-button>
        </div>
      </template>

      <el-table :data="roleList" stripe style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="80"></el-table-column>
        <el-table-column prop="id" label="角色ID" width="100"></el-table-column>
        <el-table-column prop="name" label="角色名称" width="150"></el-table-column>
        <el-table-column prop="description" label="角色描述"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef">
        <el-form-item prop="name" label="角色名称">
          <el-input v-model="form.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item prop="description" label="角色描述">
          <el-input v-model="form.description" type="textarea" placeholder="请输入角色描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)

const roleList = ref<any[]>([
  {
    id: 1,
    name: '管理员',
    description: '系统管理员，拥有所有权限',
    createTime: '2026-04-01 00:00:00'
  },
  {
    id: 2,
    name: '商家',
    description: '商家用户，拥有商家端权限',
    createTime: '2026-04-01 00:00:00'
  },
  {
    id: 3,
    name: '普通用户',
    description: '普通用户，拥有用户端基础权限',
    createTime: '2026-04-01 00:00:00'
  }
])

const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref()

const form = reactive({
  id: '',
  name: '',
  description: ''
})

const rules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入角色描述', trigger: 'blur' }
  ]
}

const handleAdd = () => {
  dialogTitle.value = '新增角色'
  Object.assign(form, {
    id: '',
    name: '',
    description: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  dialogTitle.value = '编辑角色'
  Object.assign(form, {
    id: row.id,
    name: row.name,
    description: row.description
  })
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这个角色吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // 这里应该调用后端API删除角色
    // await roleApi.deleteRole(id)
    roleList.value = roleList.value.filter(item => item.id !== id)
    ElMessage.success('删除成功')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (valid) {
      try {
        if (form.id) {
          // 编辑角色
          // await roleApi.updateRole({
          //   id: form.id,
          //   name: form.name,
          //   description: form.description
          // })
          const index = roleList.value.findIndex(item => item.id === form.id)
          if (index !== -1) {
            roleList.value[index] = {
              ...roleList.value[index],
              name: form.name,
              description: form.description
            }
          }
          ElMessage.success('编辑成功')
        } else {
          // 新增角色
          // await roleApi.addRole({
          //   name: form.name,
          //   description: form.description
          // })
          const newRole = {
            id: Date.now(),
            name: form.name,
            description: form.description,
            createTime: new Date().toLocaleString()
          }
          roleList.value.push(newRole)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

onMounted(() => {
  // 这里应该调用后端API获取角色列表
  // loadRoles()
})
</script>

<style scoped>
.role-manage {
  padding: 0;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 24px;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

@media (max-width: 768px) {
  .page-title {
    font-size: 20px;
  }
}
</style>
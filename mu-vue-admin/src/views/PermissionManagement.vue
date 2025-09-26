<template>
  <div class="permission-management">
    <div class="page-header">
      <h2>权限管理</h2>
      <p>管理系统权限和资源访问控制</p>
    </div>

    <!-- 搜索和操作栏 -->
    <div class="search-bar">
      <el-form :model="searchForm" inline>
        <el-form-item label="权限名称">
          <el-input
            v-model="searchForm.permissionName"
            placeholder="请输入权限名称"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="权限编码">
          <el-input
            v-model="searchForm.permissionCode"
            placeholder="请输入权限编码"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select
            v-model="searchForm.resourceType"
            placeholder="请选择资源类型"
            clearable
            style="width: 150px"
          >
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
            <el-option label="接口" value="api" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchPermissions">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            新增权限
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 权限树形表格 -->
    <div class="table-container">
      <el-table
        :data="permissionTree"
        v-loading="loading"
        border
        stripe
        row-key="permissionId"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        style="width: 100%"
      >
        <el-table-column prop="permissionName" label="权限名称" width="200" />
        <el-table-column prop="permissionCode" label="权限编码" width="200" />
        <el-table-column prop="resourceType" label="资源类型" width="120">
          <template #default="{ row }">
            <el-tag
              :type="getResourceTypeColor(row.resourceType)"
              size="small"
            >
              {{ getResourceTypeText(row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="actionType" label="操作类型" width="120">
          <template #default="{ row }">
            <el-tag
              :type="getActionTypeColor(row.actionType)"
              size="small"
            >
              {{ getActionTypeText(row.actionType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="权限描述" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '1' ? 'success' : 'danger'" size="small">
              {{ row.status === '1' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="showEditDialog(row)"
            >
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deletePermission(row)"
              :disabled="row.children && row.children.length > 0"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新增/编辑权限对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="permissionFormRef"
        :model="permissionForm"
        :rules="permissionRules"
        label-width="120px"
      >
        <el-form-item label="父权限" prop="parentId">
          <el-tree-select
            v-model="permissionForm.parentId"
            :data="parentPermissionOptions"
            :props="treeSelectProps"
            placeholder="请选择父权限（可选）"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="权限名称" prop="permissionName">
          <el-input
            v-model="permissionForm.permissionName"
            placeholder="请输入权限名称"
          />
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input
            v-model="permissionForm.permissionCode"
            placeholder="请输入权限编码，如：user:view"
            :disabled="isEdit"
          />
        </el-form-item>
        <el-form-item label="资源类型" prop="resourceType">
          <el-select
            v-model="permissionForm.resourceType"
            placeholder="请选择资源类型"
            style="width: 100%"
          >
            <el-option label="菜单" value="menu" />
            <el-option label="按钮" value="button" />
            <el-option label="接口" value="api" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型" prop="actionType">
          <el-select
            v-model="permissionForm.actionType"
            placeholder="请选择操作类型"
            style="width: 100%"
          >
            <el-option label="查看" value="view" />
            <el-option label="创建" value="create" />
            <el-option label="更新" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="导出" value="export" />
            <el-option label="导入" value="import" />
          </el-select>
        </el-form-item>
        <el-form-item label="权限描述" prop="description">
          <el-input
            v-model="permissionForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入权限描述"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="permissionForm.sortOrder"
            :min="0"
            :max="9999"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="permissionForm.status">
            <el-radio label="1">启用</el-radio>
            <el-radio label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPermission" :loading="submitLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getPermissions } from '../api/permission'

// 响应式数据
const loading = ref(false)
const permissionList = ref([])
const permissionTree = ref([])
const dialogVisible = ref(false)
const submitLoading = ref(false)
const isEdit = ref(false)
const dialogTitle = ref('新增权限')

// 表单引用
const permissionFormRef = ref<FormInstance>()

// 搜索表单
const searchForm = reactive({
  permissionName: '',
  permissionCode: '',
  resourceType: ''
})

// 权限表单
const permissionForm = reactive({
  permissionId: null,
  parentId: 0,
  permissionName: '',
  permissionCode: '',
  resourceType: '',
  actionType: '',
  description: '',
  sortOrder: 0,
  status: '1'
})

// 表单验证规则
const permissionRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限编码', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z][a-zA-Z0-9_:]*$/, message: '权限编码格式不正确', trigger: 'blur' }
  ],
  resourceType: [
    { required: true, message: '请选择资源类型', trigger: 'change' }
  ],
  actionType: [
    { required: true, message: '请选择操作类型', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 树形选择器配置
const treeSelectProps = {
  children: 'children',
  label: 'permissionName',
  value: 'permissionId'
}

// 父权限选项（计算属性）
const parentPermissionOptions = computed(() => {
  const options = [
    {
      permissionId: 0,
      permissionName: '根权限',
      children: []
    }
  ]
  
  // 只显示菜单类型的权限作为父权限选项
  const menuPermissions = permissionList.value.filter(p => p.resourceType === 'menu')
  options[0].children = buildPermissionTree(menuPermissions)
  
  return options
})

// 获取权限列表
const fetchPermissions = async () => {
  loading.value = true
  try {
    const response = await getPermissions()
    if (response.code === 200) {
      permissionList.value = response.data
      permissionTree.value = buildPermissionTree(response.data)
    } else {
      ElMessage.error('获取权限列表失败')
    }
  } catch (error) {
    ElMessage.error('获取权限列表失败')
  } finally {
    loading.value = false
  }
}

// 构建权限树
const buildPermissionTree = (permissions: any[]) => {
  const tree = []
  const map = {}
  
  // 创建映射
  permissions.forEach(item => {
    map[item.permissionId] = { ...item, children: [] }
  })
  
  // 构建树结构
  permissions.forEach(item => {
    if (item.parentId === 0) {
      tree.push(map[item.permissionId])
    } else {
      if (map[item.parentId]) {
        map[item.parentId].children.push(map[item.permissionId])
      }
    }
  })
  
  return tree
}

// 获取资源类型颜色
const getResourceTypeColor = (type: string) => {
  const colorMap = {
    menu: 'primary',
    button: 'success',
    api: 'warning'
  }
  return colorMap[type] || 'info'
}

// 获取资源类型文本
const getResourceTypeText = (type: string) => {
  const textMap = {
    menu: '菜单',
    button: '按钮',
    api: '接口'
  }
  return textMap[type] || type
}

// 获取操作类型颜色
const getActionTypeColor = (type: string) => {
  const colorMap = {
    view: 'info',
    create: 'success',
    update: 'warning',
    delete: 'danger',
    export: 'primary',
    import: 'primary'
  }
  return colorMap[type] || 'info'
}

// 获取操作类型文本
const getActionTypeText = (type: string) => {
  const textMap = {
    view: '查看',
    create: '创建',
    update: '更新',
    delete: '删除',
    export: '导出',
    import: '导入'
  }
  return textMap[type] || type
}

// 搜索权限
const searchPermissions = () => {
  // 根据搜索条件过滤权限
  let filteredPermissions = permissionList.value
  
  if (searchForm.permissionName) {
    filteredPermissions = filteredPermissions.filter(p => 
      p.permissionName.includes(searchForm.permissionName)
    )
  }
  
  if (searchForm.permissionCode) {
    filteredPermissions = filteredPermissions.filter(p => 
      p.permissionCode.includes(searchForm.permissionCode)
    )
  }
  
  if (searchForm.resourceType) {
    filteredPermissions = filteredPermissions.filter(p => 
      p.resourceType === searchForm.resourceType
    )
  }
  
  permissionTree.value = buildPermissionTree(filteredPermissions)
}

// 重置搜索
const resetSearch = () => {
  searchForm.permissionName = ''
  searchForm.permissionCode = ''
  searchForm.resourceType = ''
  permissionTree.value = buildPermissionTree(permissionList.value)
}

// 显示新增对话框
const showCreateDialog = () => {
  isEdit.value = false
  dialogTitle.value = '新增权限'
  resetForm()
  dialogVisible.value = true
}

// 显示编辑对话框
const showEditDialog = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '编辑权限'
  Object.assign(permissionForm, row)
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  if (permissionFormRef.value) {
    permissionFormRef.value.resetFields()
  }
  Object.assign(permissionForm, {
    permissionId: null,
    parentId: 0,
    permissionName: '',
    permissionCode: '',
    resourceType: '',
    actionType: '',
    description: '',
    sortOrder: 0,
    status: '1'
  })
}

// 提交权限
const submitPermission = async () => {
  if (!permissionFormRef.value) return
  
  await permissionFormRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        // TODO: 调用创建或更新权限API
        ElMessage.success(isEdit.value ? '权限更新成功' : '权限创建成功')
        dialogVisible.value = false
        fetchPermissions()
      } catch (error) {
        ElMessage.error(isEdit.value ? '权限更新失败' : '权限创建失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

// 删除权限
const deletePermission = async (row: any) => {
  if (row.children && row.children.length > 0) {
    ElMessage.warning('该权限下还有子权限，无法删除')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      `确定要删除权限"${row.permissionName}"吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // TODO: 调用删除权限API
    ElMessage.success('删除成功')
    fetchPermissions()
  } catch (error) {
    // 用户取消删除
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchPermissions()
})
</script>

<style scoped>
.permission-management {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.search-bar {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.table-container {
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>

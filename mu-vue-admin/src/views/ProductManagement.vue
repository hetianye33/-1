<template>
  <div class="product-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品管理</span>
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            添加商品
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="商品名称">
            <el-input v-model="searchForm.productName" placeholder="请输入商品名称" clearable />
          </el-form-item>
          <el-form-item label="商品编码">
            <el-input v-model="searchForm.productCode" placeholder="请输入商品编码" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 商品表格 -->
      <el-table :data="productList" style="width: 100%" v-loading="loading">
        <el-table-column prop="productId" label="ID" width="80" />
        <el-table-column prop="productCode" label="商品编码" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="brand" label="品牌" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column prop="costPrice" label="成本价">
          <template #default="scope">
            ¥{{ scope.row.costPrice || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="salePrice" label="销售价">
          <template #default="scope">
            ¥{{ scope.row.salePrice || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' ? 'success' : 'danger'">
              {{ scope.row.status === '1' ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑商品对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="resetForm"
    >
      <el-form
        ref="productFormRef"
        :model="productForm"
        :rules="productRules"
        label-width="100px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="productCode">
              <el-input v-model="productForm.productCode" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="productForm.productName" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="productForm.brand" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="productForm.model" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="计量单位" prop="unit">
              <el-select v-model="productForm.unit" placeholder="请选择单位">
                <el-option label="个" value="个" />
                <el-option label="件" value="件" />
                <el-option label="箱" value="箱" />
                <el-option label="包" value="包" />
                <el-option label="kg" value="kg" />
                <el-option label="g" value="g" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格" prop="spec">
              <el-input v-model="productForm.spec" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="成本价" prop="costPrice">
              <el-input-number v-model="productForm.costPrice" :precision="2" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售价" prop="salePrice">
              <el-input-number v-model="productForm.salePrice" :precision="2" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="最低库存" prop="minStock">
              <el-input-number v-model="productForm.minStock" :min="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高库存" prop="maxStock">
              <el-input-number v-model="productForm.maxStock" :min="0" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品描述" prop="productDesc">
          <el-input v-model="productForm.productDesc" type="textarea" :rows="3" />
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'

const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const productFormRef = ref<FormInstance>()

const searchForm = reactive({
  productName: '',
  productCode: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const productList = ref([])

const productForm = reactive({
  productId: null,
  productCode: '',
  productName: '',
  brand: '',
  model: '',
  unit: '个',
  spec: '',
  costPrice: 0,
  salePrice: 0,
  minStock: 0,
  maxStock: 0,
  productDesc: ''
})

const productRules = {
  productCode: [
    { required: true, message: '请输入商品编码', trigger: 'blur' }
  ],
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  unit: [
    { required: true, message: '请选择计量单位', trigger: 'change' }
  ]
}

const dialogTitle = computed(() => isEdit.value ? '编辑商品' : '添加商品')

const fetchProductList = async () => {
  loading.value = true
  try {
    // 模拟API调用
    setTimeout(() => {
      productList.value = [
        {
          productId: 1,
          productCode: 'P001',
          productName: '测试商品1',
          brand: '测试品牌',
          unit: '个',
          costPrice: 10.00,
          salePrice: 15.00,
          status: '1'
        }
      ]
      pagination.total = 1
      loading.value = false
    }, 1000)
  } catch (error) {
    ElMessage.error('获取商品列表失败')
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchProductList()
}

const resetSearch = () => {
  searchForm.productName = ''
  searchForm.productCode = ''
  handleSearch()
}

const showAddDialog = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  Object.assign(productForm, row)
  dialogVisible.value = true
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    ElMessage.success('删除成功')
    fetchProductList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!productFormRef.value) return
  
  await productFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          ElMessage.success('更新成功')
        } else {
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        fetchProductList()
      } catch (error) {
        ElMessage.error('操作失败')
      }
    }
  })
}

const resetForm = () => {
  Object.assign(productForm, {
    productId: null,
    productCode: '',
    productName: '',
    brand: '',
    model: '',
    unit: '个',
    spec: '',
    costPrice: 0,
    salePrice: 0,
    minStock: 0,
    maxStock: 0,
    productDesc: ''
  })
  productFormRef.value?.resetFields()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchProductList()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchProductList()
}

onMounted(() => {
  fetchProductList()
})
</script>

<style scoped>
.product-management {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-area {
  margin-bottom: 20px;
}

.search-form {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>

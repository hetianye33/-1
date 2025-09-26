<template>
  <div class="inventory-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>库存管理</span>
          <el-button type="primary" @click="showInboundDialog">
            <el-icon><Plus /></el-icon>
            入库
          </el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <div class="search-area">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="商品名称">
            <el-input v-model="searchForm.productName" placeholder="请输入商品名称" clearable />
          </el-form-item>
          <el-form-item label="批次号">
            <el-input v-model="searchForm.batchNo" placeholder="请输入批次号" clearable />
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

      <!-- 库存表格 -->
      <el-table :data="inventoryList" style="width: 100%" v-loading="loading">
        <el-table-column prop="inventoryId" label="ID" width="80" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="batchNo" label="批次号" />
        <el-table-column prop="quantity" label="库存数量">
          <template #default="scope">
            <span :class="getQuantityClass(scope.row.quantity)">
              {{ scope.row.quantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="availableQuantity" label="可用数量" />
        <el-table-column prop="lockedQuantity" label="锁定数量" />
        <el-table-column prop="costPrice" label="成本价">
          <template #default="scope">
            ¥{{ scope.row.costPrice || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="productionDate" label="生产日期" />
        <el-table-column prop="expireDate" label="过期日期">
          <template #default="scope">
            <span :class="getExpireDateClass(scope.row.expireDate)">
              {{ scope.row.expireDate }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" type="primary" @click="showOutboundDialog(scope.row)">出库</el-button>
            <el-button size="small" type="warning" @click="showStocktakeDialog(scope.row)">盘点</el-button>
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

    <!-- 入库对话框 -->
    <el-dialog
      v-model="inboundDialogVisible"
      title="商品入库"
      width="600px"
      @close="resetInboundForm"
    >
      <el-form
        ref="inboundFormRef"
        :model="inboundForm"
        :rules="inboundRules"
        label-width="100px"
      >
        <el-form-item label="商品" prop="productId">
          <el-select v-model="inboundForm.productId" placeholder="请选择商品" style="width: 100%">
            <el-option label="测试商品1" value="1" />
            <el-option label="测试商品2" value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="inboundForm.batchNo" />
        </el-form-item>
        <el-form-item label="入库数量" prop="quantity">
          <el-input-number v-model="inboundForm.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="成本价" prop="costPrice">
          <el-input-number v-model="inboundForm.costPrice" :precision="2" :min="0" />
        </el-form-item>
        <el-form-item label="生产日期" prop="productionDate">
          <el-date-picker
            v-model="inboundForm.productionDate"
            type="date"
            placeholder="选择生产日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="过期日期" prop="expireDate">
          <el-date-picker
            v-model="inboundForm.expireDate"
            type="date"
            placeholder="选择过期日期"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="inboundDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleInbound">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 出库对话框 -->
    <el-dialog
      v-model="outboundDialogVisible"
      title="商品出库"
      width="500px"
      @close="resetOutboundForm"
    >
      <el-form
        ref="outboundFormRef"
        :model="outboundForm"
        :rules="outboundRules"
        label-width="100px"
      >
        <el-form-item label="商品名称">
          <el-input v-model="currentInventory.productName" disabled />
        </el-form-item>
        <el-form-item label="批次号">
          <el-input v-model="currentInventory.batchNo" disabled />
        </el-form-item>
        <el-form-item label="可用数量">
          <el-input v-model="currentInventory.availableQuantity" disabled />
        </el-form-item>
        <el-form-item label="出库数量" prop="quantity">
          <el-input-number 
            v-model="outboundForm.quantity" 
            :min="1" 
            :max="currentInventory.availableQuantity" 
          />
        </el-form-item>
        <el-form-item label="出库原因" prop="reason">
          <el-select v-model="outboundForm.reason" placeholder="请选择出库原因">
            <el-option label="销售出库" value="1" />
            <el-option label="调拨出库" value="2" />
            <el-option label="报损出库" value="3" />
            <el-option label="其他出库" value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="outboundDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleOutbound">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, type FormInstance } from 'element-plus'

const loading = ref(false)
const inboundDialogVisible = ref(false)
const outboundDialogVisible = ref(false)
const inboundFormRef = ref<FormInstance>()
const outboundFormRef = ref<FormInstance>()

const searchForm = reactive({
  productName: '',
  batchNo: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const inventoryList = ref([])
const currentInventory = ref({})

const inboundForm = reactive({
  productId: '',
  batchNo: '',
  quantity: 1,
  costPrice: 0,
  productionDate: '',
  expireDate: ''
})

const outboundForm = reactive({
  quantity: 1,
  reason: ''
})

const inboundRules = {
  productId: [
    { required: true, message: '请选择商品', trigger: 'change' }
  ],
  batchNo: [
    { required: true, message: '请输入批次号', trigger: 'blur' }
  ],
  quantity: [
    { required: true, message: '请输入入库数量', trigger: 'blur' }
  ]
}

const outboundRules = {
  quantity: [
    { required: true, message: '请输入出库数量', trigger: 'blur' }
  ],
  reason: [
    { required: true, message: '请选择出库原因', trigger: 'change' }
  ]
}

const getQuantityClass = (quantity: number) => {
  if (quantity <= 10) return 'low-stock'
  if (quantity <= 50) return 'medium-stock'
  return 'high-stock'
}

const getExpireDateClass = (expireDate: string) => {
  if (!expireDate) return ''
  const expire = new Date(expireDate)
  const now = new Date()
  const diffDays = Math.ceil((expire.getTime() - now.getTime()) / (1000 * 60 * 60 * 24))
  
  if (diffDays <= 0) return 'expired'
  if (diffDays <= 30) return 'expiring-soon'
  return ''
}

const fetchInventoryList = async () => {
  loading.value = true
  try {
    // 模拟API调用
    setTimeout(() => {
      inventoryList.value = [
        {
          inventoryId: 1,
          productName: '测试商品1',
          batchNo: 'BATCH001',
          quantity: 100,
          availableQuantity: 95,
          lockedQuantity: 5,
          costPrice: 10.00,
          productionDate: '2025-09-01',
          expireDate: '2025-12-01'
        },
        {
          inventoryId: 2,
          productName: '测试商品2',
          batchNo: 'BATCH002',
          quantity: 5,
          availableQuantity: 5,
          lockedQuantity: 0,
          costPrice: 20.00,
          productionDate: '2025-08-01',
          expireDate: '2025-10-15'
        }
      ]
      pagination.total = 2
      loading.value = false
    }, 1000)
  } catch (error) {
    ElMessage.error('获取库存列表失败')
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchInventoryList()
}

const resetSearch = () => {
  searchForm.productName = ''
  searchForm.batchNo = ''
  handleSearch()
}

const showInboundDialog = () => {
  inboundDialogVisible.value = true
}

const showOutboundDialog = (row: any) => {
  currentInventory.value = row
  outboundDialogVisible.value = true
}

const showStocktakeDialog = (row: any) => {
  ElMessage.info('盘点功能开发中...')
}

const handleInbound = async () => {
  if (!inboundFormRef.value) return
  
  await inboundFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        ElMessage.success('入库成功')
        inboundDialogVisible.value = false
        fetchInventoryList()
      } catch (error) {
        ElMessage.error('入库失败')
      }
    }
  })
}

const handleOutbound = async () => {
  if (!outboundFormRef.value) return
  
  await outboundFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        ElMessage.success('出库成功')
        outboundDialogVisible.value = false
        fetchInventoryList()
      } catch (error) {
        ElMessage.error('出库失败')
      }
    }
  })
}

const resetInboundForm = () => {
  Object.assign(inboundForm, {
    productId: '',
    batchNo: '',
    quantity: 1,
    costPrice: 0,
    productionDate: '',
    expireDate: ''
  })
  inboundFormRef.value?.resetFields()
}

const resetOutboundForm = () => {
  Object.assign(outboundForm, {
    quantity: 1,
    reason: ''
  })
  outboundFormRef.value?.resetFields()
}

const handleSizeChange = (size: number) => {
  pagination.pageSize = size
  fetchInventoryList()
}

const handleCurrentChange = (page: number) => {
  pagination.pageNum = page
  fetchInventoryList()
}

onMounted(() => {
  fetchInventoryList()
})
</script>

<style scoped>
.inventory-management {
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

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}

.medium-stock {
  color: #e6a23c;
}

.high-stock {
  color: #67c23a;
}

.expired {
  color: #f56c6c;
  font-weight: bold;
}

.expiring-soon {
  color: #e6a23c;
  font-weight: bold;
}
</style>

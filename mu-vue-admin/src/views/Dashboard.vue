<template>
  <div class="dashboard">
    <h1>仪表盘</h1>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.userCount }}</div>
              <div class="stats-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon product-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.productCount }}</div>
              <div class="stats-label">商品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon inventory-icon">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.inventoryCount }}</div>
              <div class="stats-label">库存总量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stats-card">
          <div class="stats-content">
            <div class="stats-icon order-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-number">{{ stats.orderCount }}</div>
              <div class="stats-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" style="margin-top: 20px;">
      <template #header>
        <span>快捷操作</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-button type="primary" size="large" @click="goToPage('/user')">
            <el-icon><User /></el-icon>
            用户管理
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="success" size="large" @click="goToPage('/product')">
            <el-icon><Goods /></el-icon>
            商品管理
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="warning" size="large" @click="goToPage('/inventory')">
            <el-icon><Box /></el-icon>
            库存管理
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="info" size="large" @click="addProduct">
            <el-icon><Plus /></el-icon>
            添加商品
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 最近活动 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <span>最近活动</span>
      </template>
      <el-timeline>
        <el-timeline-item timestamp="2025-09-25 09:00" placement="top">
          <el-card>
            <h4>系统启动</h4>
            <p>仓库管理系统成功启动</p>
          </el-card>
        </el-timeline-item>
        <el-timeline-item timestamp="2025-09-25 08:30" placement="top">
          <el-card>
            <h4>数据库初始化</h4>
            <p>数据库表结构创建完成</p>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

const stats = ref({
  userCount: 0,
  productCount: 0,
  inventoryCount: 0,
  orderCount: 0
})

const goToPage = (path: string) => {
  router.push(path)
}

const addProduct = () => {
  ElMessage.info('添加商品功能开发中...')
}

onMounted(() => {
  // 模拟加载统计数据
  stats.value = {
    userCount: 1,
    productCount: 0,
    inventoryCount: 0,
    orderCount: 0
  }
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  height: 120px;
}

.stats-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 24px;
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.product-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.inventory-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.order-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.quick-actions .el-button {
  width: 100%;
  height: 60px;
  font-size: 16px;
}
</style>

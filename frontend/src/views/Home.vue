<template>
  <div class="home-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon size="32"><Coffee /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ tableStats.total }}</div>
              <div class="stat-label">餐桌总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon size="32"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ tableStats.available }}</div>
              <div class="stat-label">可用餐桌</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon size="32"><Food /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ dishStats.total }}</div>
              <div class="stat-label">菜品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C;">
              <el-icon size="32"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ orderStats.active }}</div>
              <div class="stat-label">进行中订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="featured-card">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon color="#E6A23C"><Star /></el-icon>
            首页特色菜推荐
          </span>
        </div>
      </template>
      <el-row :gutter="20" v-if="featuredDishes.length > 0">
        <el-col :span="6" v-for="dish in featuredDishes" :key="dish.id">
          <el-card shadow="hover" class="dish-card">
            <div class="dish-image">
              <el-image
                :src="dish.image"
                :preview-src-list="[dish.image]"
                fit="cover"
                class="dish-img"
              >
                <template #error>
                  <div class="image-slot">
                    <el-icon size="48"><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <el-tag type="warning" class="featured-tag">特色菜</el-tag>
            </div>
            <div class="dish-info">
              <div class="dish-name">{{ dish.dishName }}</div>
              <div class="dish-desc">{{ dish.description || '暂无描述' }}</div>
              <div class="dish-price">
                <span class="price">¥{{ dish.price }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-else description="暂无特色菜" />
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>餐桌状态</span>
          </template>
          <el-table :data="tableList" style="width: 100%">
            <el-table-column prop="tableName" label="桌号" width="100" />
            <el-table-column prop="capacity" label="容纳人数" width="100" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近订单</span>
          </template>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单号" width="200" />
            <el-table-column prop="customerName" label="顾客" width="100" />
            <el-table-column prop="totalAmount" label="金额" width="100">
              <template #default="{ row }">
                ¥{{ row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.status)">
                  {{ getOrderStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTableList, getFeaturedDishes, getOrderPage } from '@/api'

const tableStats = ref({ total: 0, available: 0 })
const dishStats = ref({ total: 0 })
const orderStats = ref({ active: 0 })
const featuredDishes = ref([])
const tableList = ref([])
const recentOrders = ref([])

const getStatusType = (status) => {
  const map = {
    available: 'success',
    reserved: 'warning',
    occupied: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    available: '可用',
    reserved: '已预订',
    occupied: '使用中'
  }
  return map[status] || status
}

const getOrderStatusType = (status) => {
  const map = {
    pending: 'warning',
    confirmed: 'primary',
    completed: 'success',
    cancelled: 'info',
    refunded: 'danger'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status) => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    completed: '已完成',
    cancelled: '已取消',
    refunded: '已退订'
  }
  return map[status] || status
}

const loadData = async () => {
  try {
    const [tableRes, dishRes, orderRes] = await Promise.all([
      getTableList(),
      getFeaturedDishes(),
      getOrderPage({ pageNum: 1, pageSize: 10 })
    ])

    tableList.value = tableRes.data || []
    tableStats.value.total = tableList.value.length
    tableStats.value.available = tableList.value.filter(t => t.status === 'available').length

    featuredDishes.value = dishRes.data || []
    dishStats.value.total = featuredDishes.value.length

    recentOrders.value = orderRes.data?.records || []
    orderStats.value.active = recentOrders.value.filter(o => 
      ['pending', 'confirmed'].includes(o.status)
    ).length
  } catch (e) {
    console.error('加载数据失败', e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-container {
  min-height: calc(100vh - 100px);
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
  gap: 8px;
}

.dish-card {
  margin-bottom: 20px;
}

.dish-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  border-radius: 4px;
}

.dish-img {
  width: 100%;
  height: 100%;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
}

.featured-tag {
  position: absolute;
  top: 10px;
  right: 10px;
}

.dish-info {
  padding-top: 12px;
}

.dish-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.dish-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-price .price {
  font-size: 20px;
  font-weight: bold;
  color: #F56C6C;
}
</style>

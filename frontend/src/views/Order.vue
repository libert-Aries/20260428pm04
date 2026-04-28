<template>
  <div class="order-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div style="display: flex; gap: 10px;">
            <el-button type="primary" @click="handleCreateOrder">
              <el-icon><Plus /></el-icon>
              开单
            </el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="待确认" value="pending" />
            <el-option label="已确认" value="confirmed" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="已退订" value="refunded" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.orderType" placeholder="全部类型" clearable @change="handleSearch">
            <el-option label="堂食" value="dine_in" />
            <el-option label="预订" value="reservation" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="orderData" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="customerName" label="顾客" width="100" />
        <el-table-column prop="customerPhone" label="电话" width="120" />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">
            <span style="color: #F56C6C; font-weight: bold;">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.orderType === 'reservation' ? 'warning' : 'primary'">
              {{ row.orderType === 'reservation' ? '预订' : '堂食' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reservationTime" label="预订时间" width="180">
          <template #default="{ row }">
            {{ row.reservationTime ? formatTime(row.reservationTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button 
              type="success" 
              link 
              @click="handleAddDish(row)"
              :disabled="!['pending', 'confirmed'].includes(row.status)"
            >
              加菜
            </el-button>
            <el-button 
              type="warning" 
              link 
              @click="handleComplete(row)"
              :disabled="!['confirmed'].includes(row.status)"
            >
              完成
            </el-button>
            <el-button 
              type="danger" 
              link 
              @click="handleCancel(row)"
              :disabled="['completed', 'cancelled', 'refunded'].includes(row.status)"
            >
              取消/退订
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadOrderData"
        @current-change="loadOrderData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="createOrderVisible" title="开单" width="500px">
      <el-form
        ref="createOrderFormRef"
        :model="createOrderForm"
        :rules="createOrderRules"
        label-width="100px"
      >
        <el-form-item label="餐桌" prop="tableId">
          <el-select v-model="createOrderForm.tableId" placeholder="请选择餐桌" style="width: 100%;">
            <el-option 
              v-for="table in availableTables" 
              :key="table.id" 
              :label="`${table.tableName} (${table.capacity}人座)`" 
              :value="table.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="顾客姓名">
          <el-input v-model="createOrderForm.customerName" placeholder="请输入顾客姓名" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="createOrderForm.customerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createOrderForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createOrderVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateOrderSubmit" :loading="createOrderLoading">确定开单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="顾客姓名">{{ currentOrder.customerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.customerPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单类型">
          {{ currentOrder.orderType === 'reservation' ? '预订' : '堂食' }}
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span style="color: #F56C6C; font-weight: bold;">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="预订时间">
          {{ currentOrder.reservationTime ? formatTime(currentOrder.reservationTime) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单菜品</el-divider>
      <el-table :data="orderItems" style="width: 100%">
        <el-table-column prop="dishName" label="菜品名称" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="subtotal" label="小计" width="100">
          <template #default="{ row }">
            ¥{{ row.subtotal }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'normal' ? 'success' : 'info'">
              {{ row.status === 'normal' ? '正常' : '已取消' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="orderItems.length === 0" description="暂无菜品" />
    </el-dialog>

    <el-dialog v-model="addDishVisible" title="添加菜品" width="800px">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-menu
            :default-active="selectedCategoryId ? String(selectedCategoryId) : 'all'"
            @select="handleCategorySelect"
            style="border-right: none;"
          >
            <el-menu-item index="all">全部菜品</el-menu-item>
            <el-menu-item 
              v-for="cat in categoryList" 
              :key="cat.id" 
              :index="String(cat.id)"
            >
              {{ cat.categoryName }}
            </el-menu-item>
          </el-menu>
        </el-col>
        <el-col :span="18">
          <el-row :gutter="10">
            <el-col :span="8" v-for="dish in filteredDishes" :key="dish.id">
              <el-card shadow="hover" class="dish-card" @click="handleSelectDish(dish)">
                <el-image 
                  :src="dish.image" 
                  fit="cover" 
                  style="width: 100%; height: 100px;"
                >
                  <template #error>
                    <div class="image-slot">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div class="dish-info">
                  <div class="dish-name">{{ dish.dishName }}</div>
                  <div class="dish-price">¥{{ dish.price }}</div>
                </div>
                <div class="dish-count" v-if="selectedDishesMap[dish.id]">
                  <el-tag type="primary">{{ selectedDishesMap[dish.id] }}份</el-tag>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-col>
      </el-row>

      <el-divider>已选菜品</el-divider>
      <el-table :data="selectedDishesList" style="width: 100%">
        <el-table-column prop="dishName" label="菜品名称" />
        <el-table-column prop="price" label="单价" width="100">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column label="数量" width="150">
          <template #default="{ row }">
            <el-input-number 
              v-model="selectedDishesMap[row.id]" 
              :min="1" 
              :max="99"
              size="small"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="100">
          <template #default="{ row }">
            ¥{{ (row.price * selectedDishesMap[row.id]).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleRemoveDish(row)">
              移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="selectedDishesList.length === 0" description="请选择菜品" />

      <template #footer>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div>
            共计：<span style="color: #F56C6C; font-size: 18px; font-weight: bold;">¥{{ totalAmount }}</span>
          </div>
          <div>
            <el-button @click="addDishVisible = false">取消</el-button>
            <el-button type="primary" @click="handleAddDishSubmit" :loading="addDishLoading" :disabled="selectedDishesList.length === 0">
              确认添加
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="cancelVisible" title="取消/退订订单" width="400px">
      <el-form label-width="80px">
        <el-form-item label="原因">
          <el-input 
            v-model="cancelReason" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入取消/退订原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cancelVisible = false">取消</el-button>
        <el-button type="danger" @click="handleCancelSubmit" :loading="cancelLoading">确认取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getOrderPage, getOrderDetail, createOrder, addOrderItems,
  cancelOrder, completeOrder, getTableList,
  getDishList, getCategoryList
} from '@/api'

const loading = ref(false)
const createOrderLoading = ref(false)
const addDishLoading = ref(false)
const cancelLoading = ref(false)
const createOrderVisible = ref(false)
const detailVisible = ref(false)
const addDishVisible = ref(false)
const cancelVisible = ref(false)
const createOrderFormRef = ref(null)
const selectedCategoryId = ref(null)
const currentOrder = ref(null)
const orderItems = ref([])
const availableTables = ref([])
const categoryList = ref([])
const dishList = ref([])
const cancelReason = ref('')
const selectedDishesMap = reactive({})

const searchForm = reactive({
  status: null,
  orderType: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const orderData = ref([])

const createOrderForm = reactive({
  tableId: null,
  customerName: '',
  customerPhone: '',
  remark: ''
})

const createOrderRules = {
  tableId: [{ required: true, message: '请选择餐桌', trigger: 'change' }]
}

const getStatusType = (status) => {
  const map = {
    pending: 'warning',
    confirmed: 'primary',
    completed: 'success',
    cancelled: 'info',
    refunded: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    completed: '已完成',
    cancelled: '已取消',
    refunded: '已退订'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const filteredDishes = computed(() => {
  if (!selectedCategoryId.value) {
    return dishList.value
  }
  return dishList.value.filter(d => d.categoryId === selectedCategoryId.value)
})

const selectedDishesList = computed(() => {
  return dishList.value.filter(d => selectedDishesMap[d.id] > 0)
})

const totalAmount = computed(() => {
  return selectedDishesList.value.reduce((sum, dish) => {
    return sum + dish.price * selectedDishesMap[dish.id]
  }, 0).toFixed(2)
})

const loadOrderData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      status: searchForm.status,
      orderType: searchForm.orderType
    }
    const res = await getOrderPage(params)
    orderData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadOrderData()
}

const handleReset = () => {
  searchForm.status = null
  searchForm.orderType = null
  handleSearch()
}

const handleCreateOrder = async () => {
  createOrderForm.tableId = null
  createOrderForm.customerName = ''
  createOrderForm.customerPhone = ''
  createOrderForm.remark = ''
  createOrderVisible.value = true

  try {
    const res = await getTableList({ status: 'available' })
    availableTables.value = res.data || []
  } catch (e) {
    console.error('加载餐桌列表失败', e)
  }
}

const handleCreateOrderSubmit = async () => {
  const valid = await createOrderFormRef.value.validate().catch(() => false)
  if (!valid) return

  createOrderLoading.value = true
  try {
    const params = {
      tableId: createOrderForm.tableId,
      customerName: createOrderForm.customerName || undefined,
      customerPhone: createOrderForm.customerPhone || undefined,
      remark: createOrderForm.remark || undefined
    }
    await createOrder(params)
    ElMessage.success('开单成功')
    createOrderVisible.value = false
    loadOrderData()
  } finally {
    createOrderLoading.value = false
  }
}

const handleViewDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data.order
    orderItems.value = res.data.items || []
    detailVisible.value = true
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要完成该订单吗？完成后不可撤销', '提示', {
      type: 'warning'
    })
    await completeOrder(row.id)
    ElMessage.success('订单已完成')
    loadOrderData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败')
    }
  }
}

const handleCancel = (row) => {
  currentOrder.value = row
  cancelReason.value = ''
  cancelVisible.value = true
}

const handleCancelSubmit = async () => {
  cancelLoading.value = true
  try {
    const userInfo = localStorage.getItem('userInfo')
    const operatorId = userInfo ? JSON.parse(userInfo).id : null

    await cancelOrder(currentOrder.value.id, {
      cancelReason: cancelReason.value,
      operatorId
    })
    ElMessage.success('订单已取消/退订')
    cancelVisible.value = false
    loadOrderData()
  } finally {
    cancelLoading.value = false
  }
}

const handleAddDish = async (row) => {
  currentOrder.value = row
  Object.keys(selectedDishesMap).forEach(key => {
    delete selectedDishesMap[key]
  })
  selectedCategoryId.value = null

  addDishVisible.value = true

  try {
    const [catRes, dishRes] = await Promise.all([
      getCategoryList(),
      getDishList()
    ])
    categoryList.value = catRes.data || []
    dishList.value = dishRes.data || []
  } catch (e) {
    console.error('加载菜品数据失败', e)
  }
}

const handleCategorySelect = (index) => {
  if (index === 'all') {
    selectedCategoryId.value = null
  } else {
    selectedCategoryId.value = Number(index)
  }
}

const handleSelectDish = (dish) => {
  if (selectedDishesMap[dish.id]) {
    selectedDishesMap[dish.id]++
  } else {
    selectedDishesMap[dish.id] = 1
  }
}

const handleRemoveDish = (dish) => {
  delete selectedDishesMap[dish.id]
}

const handleAddDishSubmit = async () => {
  if (selectedDishesList.value.length === 0) {
    ElMessage.warning('请选择菜品')
    return
  }

  addDishLoading.value = true
  try {
    const items = selectedDishesList.value.map(dish => ({
      dishId: dish.id,
      quantity: selectedDishesMap[dish.id]
    }))

    await addOrderItems(currentOrder.value.id, { items })
    ElMessage.success('添加菜品成功')
    addDishVisible.value = false
    loadOrderData()
  } finally {
    addDishLoading.value = false
  }
}

onMounted(() => {
  loadOrderData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}

.dish-card {
  cursor: pointer;
  margin-bottom: 15px;
  position: relative;
}

.dish-card:hover {
  transform: translateY(-2px);
}

.dish-info {
  margin-top: 8px;
}

.dish-name {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dish-price {
  font-size: 16px;
  color: #F56C6C;
  font-weight: bold;
  margin-top: 4px;
}

.dish-count {
  position: absolute;
  top: 10px;
  right: 10px;
}

.image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100px;
  background: #f5f7fa;
  color: #909399;
}
</style>

<template>
  <div class="table-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>餐桌管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增餐桌
          </el-button>
        </div>
      </template>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
            <el-option label="可用" value="available" />
            <el-option label="已预订" value="reserved" />
            <el-option label="使用中" value="occupied" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="tableName" label="桌号" width="120" />
        <el-table-column prop="capacity" label="容纳人数" width="120" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleReserve(row)" :disabled="row.status !== 'available'">
              预订
            </el-button>
            <el-button type="warning" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)" :disabled="row.status !== 'available'">
              删除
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
        @size-change="loadTableData"
        @current-change="loadTableData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="桌号" prop="tableName">
          <el-input v-model="form.tableName" placeholder="请输入桌号" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reserveDialogVisible" title="预订餐桌" width="500px">
      <el-form
        ref="reserveFormRef"
        :model="reserveForm"
        :rules="reserveRules"
        label-width="100px"
      >
        <el-form-item label="桌号">
          <el-input :value="currentTable?.tableName" disabled />
        </el-form-item>
        <el-form-item label="顾客姓名" prop="customerName">
          <el-input v-model="reserveForm.customerName" placeholder="请输入顾客姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="customerPhone">
          <el-input v-model="reserveForm.customerPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="预订时间" prop="reservationTime">
          <el-date-picker
            v-model="reserveForm.reservationTime"
            type="datetime"
            placeholder="请选择预订时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="reserveForm.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reserveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReserveSubmit" :loading="reserveLoading">确定预订</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTablePage, addTable, updateTable, deleteTable, reserveTable } from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const reserveLoading = ref(false)
const dialogVisible = ref(false)
const reserveDialogVisible = ref(false)
const formRef = ref(null)
const reserveFormRef = ref(null)
const currentTable = ref(null)

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const tableData = ref([])

const isEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑餐桌' : '新增餐桌')

const form = reactive({
  id: null,
  tableName: '',
  capacity: 4,
  description: ''
})

const reserveForm = reactive({
  customerName: '',
  customerPhone: '',
  reservationTime: null,
  remark: ''
})

const rules = {
  tableName: [{ required: true, message: '请输入桌号', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const reserveRules = {
  customerName: [{ required: true, message: '请输入顾客姓名', trigger: 'blur' }],
  customerPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  reservationTime: [{ required: true, message: '请选择预订时间', trigger: 'change' }]
}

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

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

const loadTableData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      status: searchForm.status
    }
    const res = await getTablePage(params)
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadTableData()
}

const handleReset = () => {
  searchForm.status = null
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.tableName = ''
  form.capacity = 4
  form.description = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.id = row.id
  form.tableName = row.tableName
  form.capacity = row.capacity
  form.description = row.description || ''
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该餐桌吗？', '提示', {
      type: 'warning'
    })
    await deleteTable(row.id)
    ElMessage.success('删除成功')
    loadTableData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateTable(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await addTable(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadTableData()
  } finally {
    submitLoading.value = false
  }
}

const handleReserve = (row) => {
  currentTable.value = row
  reserveForm.customerName = ''
  reserveForm.customerPhone = ''
  reserveForm.reservationTime = null
  reserveForm.remark = ''
  reserveDialogVisible.value = true
}

const handleReserveSubmit = async () => {
  const valid = await reserveFormRef.value.validate().catch(() => false)
  if (!valid) return

  reserveLoading.value = true
  try {
    const params = {
      tableId: currentTable.value.id,
      customerName: reserveForm.customerName,
      customerPhone: reserveForm.customerPhone,
      reservationTime: reserveForm.reservationTime ? 
        new Date(reserveForm.reservationTime).toISOString().replace('T', ' ').substring(0, 19) : null,
      remark: reserveForm.remark
    }
    await reserveTable(params)
    ElMessage.success('预订成功')
    reserveDialogVisible.value = false
    loadTableData()
  } finally {
    reserveLoading.value = false
  }
}

onMounted(() => {
  loadTableData()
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
</style>

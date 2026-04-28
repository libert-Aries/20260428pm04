<template>
  <div class="dish-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>菜品管理</span>
          <div style="display: flex; gap: 10px;">
            <el-button type="warning" @click="handleNonPopular">
              <el-icon><Warning /></el-icon>
              非大众口味菜品
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增菜品
            </el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="菜品列表" name="list">
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="分类">
              <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable @change="handleSearch">
                <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="菜品名称">
              <el-input v-model="searchForm.dishName" placeholder="请输入菜品名称" clearable @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="searchForm.status" placeholder="全部状态" clearable @change="handleSearch">
                <el-option label="上架" :value="1" />
                <el-option label="下架" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="dishData" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="dishName" label="菜品名称" width="150" />
            <el-table-column prop="image" label="图片" width="100">
              <template #default="{ row }">
                <el-image :src="row.image" fit="cover" style="width: 60px; height: 60px; border-radius: 4px;">
                  <template #error>
                    <div class="image-slot-small">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">
                <span style="color: #F56C6C; font-weight: bold;">¥{{ row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="isFeatured" label="特色菜" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isFeatured === 1" type="warning">是</el-tag>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="isPopular" label="大众口味" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.isPopular === 1" type="success">是</el-tag>
                <el-tag v-else type="danger">否</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '上架' : '下架' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sort" label="排序" width="80" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditPrice(row)">
                  改价
                </el-button>
                <el-button type="warning" link @click="handleToggleFeatured(row)">
                  {{ row.isFeatured === 1 ? '取消特色' : '设为特色' }}
                </el-button>
                <el-button type="primary" link @click="handleEdit(row)">
                  编辑
                </el-button>
                <el-button type="danger" link @click="handleDelete(row)">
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
            @size-change="loadDishData"
            @current-change="loadDishData"
            style="margin-top: 20px; justify-content: flex-end"
          />
        </el-tab-pane>

        <el-tab-pane label="分类管理" name="category">
          <el-button type="primary" @click="handleAddCategory" style="margin-bottom: 20px;">
            <el-icon><Plus /></el-icon>
            新增分类
          </el-button>
          <el-table :data="categoryList" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="categoryName" label="分类名称" width="200" />
            <el-table-column prop="sort" label="排序" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditCategory(row)">编辑</el-button>
                <el-button type="danger" link @click="handleDeleteCategory(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="菜品名称" prop="dishName">
          <el-input v-model="form.dishName" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.categoryName" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :min="0" :max="9999" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="图片">
          <el-input v-model="form.image" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入菜品描述" />
        </el-form-item>
        <el-form-item label="特色菜">
          <el-switch v-model="form.isFeatured" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="大众口味">
          <el-switch v-model="form.isPopular" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="categoryDialogVisible" :title="categoryDialogTitle" width="400px">
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="categoryForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCategorySubmit" :loading="categorySubmitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="priceDialogVisible" title="修改价格" width="400px">
      <el-form label-width="80px">
        <el-form-item label="菜品">
          <el-input :value="currentDish?.dishName" disabled />
        </el-form-item>
        <el-form-item label="原价">
          <el-input :value="'¥' + currentDish?.price" disabled />
        </el-form-item>
        <el-form-item label="新价格">
          <el-input-number v-model="priceForm.price" :precision="2" :min="0" :max="9999" style="width: 100%;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="priceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePriceSubmit" :loading="priceLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="nonPopularDialogVisible" title="非大众口味菜品管理" width="800px">
      <el-alert title="以下菜品标记为非大众口味，可直接删除" type="warning" show-icon style="margin-bottom: 20px;" />
      <el-table :data="nonPopularList" style="width: 100%" v-loading="nonPopularLoading">
        <el-table-column prop="dishName" label="菜品名称" />
        <el-table-column prop="price" label="价格">
          <template #default="{ row }">
            <span style="color: #F56C6C;">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleDeleteNonPopular(row)">
              删除菜品
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="nonPopularList.length === 0 && !nonPopularLoading" description="暂无非大众口味菜品" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCategoryList, addCategory, updateCategory, deleteCategory,
  getDishPage, addDish, updateDish, updateDishPrice, toggleFeatured, deleteDish,
  getNonPopularDishes, deleteNonPopularDish
} from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const categorySubmitLoading = ref(false)
const priceLoading = ref(false)
const nonPopularLoading = ref(false)
const dialogVisible = ref(false)
const categoryDialogVisible = ref(false)
const priceDialogVisible = ref(false)
const nonPopularDialogVisible = ref(false)
const formRef = ref(null)
const categoryFormRef = ref(null)
const activeTab = ref('list')
const currentDish = ref(null)

const searchForm = reactive({
  categoryId: null,
  dishName: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dishData = ref([])
const categoryList = ref([])
const nonPopularList = ref([])

const isEdit = ref(false)
const isCategoryEdit = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑菜品' : '新增菜品')
const categoryDialogTitle = computed(() => isCategoryEdit.value ? '编辑分类' : '新增分类')

const form = reactive({
  id: null,
  categoryId: null,
  dishName: '',
  price: 0,
  image: '',
  description: '',
  isFeatured: 0,
  isPopular: 1,
  status: 1,
  sort: 0
})

const categoryForm = reactive({
  id: null,
  categoryName: '',
  sort: 0,
  status: 1
})

const priceForm = reactive({
  price: 0
})

const rules = {
  dishName: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const categoryRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const loadCategoryList = async () => {
  const res = await getCategoryList()
  categoryList.value = res.data || []
}

const loadDishData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      categoryId: searchForm.categoryId,
      dishName: searchForm.dishName || undefined,
      status: searchForm.status
    }
    const res = await getDishPage(params)
    dishData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadDishData()
}

const handleReset = () => {
  searchForm.categoryId = null
  searchForm.dishName = ''
  searchForm.status = null
  handleSearch()
}

const handleTabChange = (name) => {
  if (name === 'category') {
    loadCategoryList()
  }
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    categoryId: categoryList.value?.[0]?.id || null,
    dishName: '',
    price: 0,
    image: '',
    description: '',
    isFeatured: 0,
    isPopular: 1,
    status: 1,
    sort: 0
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    categoryId: row.categoryId,
    dishName: row.dishName,
    price: row.price,
    image: row.image || '',
    description: row.description || '',
    isFeatured: row.isFeatured,
    isPopular: row.isPopular,
    status: row.status,
    sort: row.sort
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    if (row.isPopular === 1) {
      ElMessage.warning('该菜品为大众口味，无法直接删除，请先标记为非大众口味')
      return
    }
    await ElMessageBox.confirm('确定要删除该菜品吗？', '提示', {
      type: 'warning'
    })
    await deleteDish(row.id)
    ElMessage.success('删除成功')
    loadDishData()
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
      await updateDish(form.id, form)
      ElMessage.success('更新成功')
    } else {
      await addDish(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadDishData()
  } finally {
    submitLoading.value = false
  }
}

const handleAddCategory = () => {
  isCategoryEdit.value = false
  Object.assign(categoryForm, {
    id: null,
    categoryName: '',
    sort: 0,
    status: 1
  })
  categoryDialogVisible.value = true
}

const handleEditCategory = (row) => {
  isCategoryEdit.value = true
  Object.assign(categoryForm, {
    id: row.id,
    categoryName: row.categoryName,
    sort: row.sort,
    status: row.status
  })
  categoryDialogVisible.value = true
}

const handleDeleteCategory = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？分类下有菜品时无法删除', '提示', {
      type: 'warning'
    })
    await deleteCategory(row.id)
    ElMessage.success('删除成功')
    loadCategoryList()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

const handleCategorySubmit = async () => {
  const valid = await categoryFormRef.value.validate().catch(() => false)
  if (!valid) return

  categorySubmitLoading.value = true
  try {
    if (isCategoryEdit.value) {
      await updateCategory(categoryForm.id, categoryForm)
      ElMessage.success('更新成功')
    } else {
      await addCategory(categoryForm)
      ElMessage.success('添加成功')
    }
    categoryDialogVisible.value = false
    loadCategoryList()
    if (activeTab.value === 'list') {
      loadDishData()
    }
  } finally {
    categorySubmitLoading.value = false
  }
}

const handleEditPrice = (row) => {
  currentDish.value = row
  priceForm.price = row.price
  priceDialogVisible.value = true
}

const handlePriceSubmit = async () => {
  priceLoading.value = true
  try {
    await updateDishPrice(currentDish.value.id, { price: priceForm.price })
    ElMessage.success('价格修改成功')
    priceDialogVisible.value = false
    loadDishData()
  } finally {
    priceLoading.value = false
  }
}

const handleToggleFeatured = async (row) => {
  try {
    await toggleFeatured(row.id)
    ElMessage.success(row.isFeatured === 1 ? '已取消特色菜' : '已设为特色菜')
    loadDishData()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

const handleNonPopular = async () => {
  nonPopularDialogVisible.value = true
  nonPopularLoading.value = true
  try {
    const res = await getNonPopularDishes()
    nonPopularList.value = res.data || []
  } finally {
    nonPopularLoading.value = false
  }
}

const handleDeleteNonPopular = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该非大众口味菜品吗？', '提示', {
      type: 'warning'
    })
    await deleteNonPopularDish(row.id)
    ElMessage.success('删除成功')
    nonPopularList.value = nonPopularList.value.filter(d => d.id !== row.id)
    loadDishData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadCategoryList()
  loadDishData()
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

.image-slot-small {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 60px;
  height: 60px;
  background: #f5f7fa;
  color: #909399;
}
</style>

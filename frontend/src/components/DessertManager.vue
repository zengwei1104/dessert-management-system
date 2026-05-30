<template>
  <div class="dessert-manager">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchName"
          placeholder="搜索名称..."
          clearable
          :prefix-icon="Search"
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <el-input
          v-model="searchDesc"
          placeholder="搜索描述..."
          clearable
          :prefix-icon="Search"
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <el-input-number
          v-model="searchPriceMin"
          placeholder="最低价"
          :min="0"
          :precision="2"
          controls-position="right"
          size="large"
          class="price-input"
          @keyup.enter="handleSearch"
        />
        <span class="price-separator">-</span>
        <el-input-number
          v-model="searchPriceMax"
          placeholder="最高价"
          :min="0"
          :precision="2"
          controls-position="right"
          size="large"
          class="price-input"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="searchCategoryId"
          placeholder="按分类筛选"
          clearable
          size="large"
          class="filter-select"
        >
          <el-option label="全部分类" :value="null" />
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
        <el-button type="primary" size="large" @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
        <el-button size="large" @click="handleReset">重置</el-button>
      </div>
      <div class="toolbar-right" v-if="isAdmin">
        <el-button type="danger" size="large" @click="handleBatchDelete" :disabled="selectedRows.length === 0">
          <el-icon><Delete /></el-icon> 批量删除
        </el-button>
        <el-button type="primary" @click="openDialog(null)" size="large">
          <el-icon><Plus /></el-icon> 新增甜品
        </el-button>
      </div>
    </div>

    <el-table
      ref="tableRef"
      :data="pagedDesserts"
      border stripe
      class="custom-table"
      :header-cell-style="{ background: '#f8fafc' }"
      v-loading="loading"
      @selection-change="onSelectionChange"
    >
      <template #empty>
        <div class="empty-state">
          <el-empty description="暂无甜品数据" />
        </div>
      </template>
      <el-table-column type="selection" width="50" align="center" v-if="isAdmin" />
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column label="图片" width="80" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.imageUrl"
            :src="row.imageUrl"
            class="thumb-img"
            fit="cover"
            :preview-src-list="[row.imageUrl]"
            preview-teleported
          />
          <span v-else class="no-img">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
      <el-table-column prop="price" label="价格" width="120" align="right">
        <template #default="{ row }">
          <span class="price-tag">¥{{ row.price }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发布时间" width="180" align="center">
        <template #default="{ row }">
          <span>{{ row.publishTime ? new Date(row.publishTime).toLocaleString('zh-CN') : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="分类" width="120" align="center">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ getCategoryName(row.categoryId) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" align="center" v-if="isAdmin">
        <template #default="{ row }">
          <div class="action-btns">
            <el-button size="small" @click="openDialog(row)" type="primary" plain round>编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)" plain round>删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="filteredDesserts.length"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" center>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入甜品名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入甜品描述" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :min="0" :step="0.5" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布时间">
          <el-date-picker
            v-model="form.publishTime"
            type="datetime"
            placeholder="选择发布时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            class="image-uploader"
            :http-request="handleUpload"
            :show-file-list="false"
            accept="image/*"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="upload-preview" />
            <el-icon v-else class="upload-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip" v-if="form.imageUrl">
            <el-button type="danger" link @click="form.imageUrl = ''">移除图片</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Delete } from '@element-plus/icons-vue'
import { getDesserts, createDessert, updateDessert, deleteDessert, uploadImage } from '../api/dessert'
import { getCategories } from '../api/category'

const desserts = ref([])
const categories = ref([])
const loading = ref(false)
const saving = ref(false)
const searchName = ref('')
const searchDesc = ref('')
const searchPriceMin = ref(null)
const searchPriceMax = ref(null)
const searchCategoryId = ref(null)
const activeSearchName = ref('')
const activeSearchDesc = ref('')
const activeSearchPriceMin = ref(null)
const activeSearchPriceMax = ref(null)
const activeSearchCategoryId = ref(null)
const dialogVisible = ref(false)
const formRef = ref(null)
const tableRef = ref(null)
const selectedRows = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const form = ref({ id: null, name: '', description: '', price: 0, categoryId: null, imageUrl: '', publishTime: null })
const dialogTitle = ref('新增甜品')

const isAdmin = computed(() => localStorage.getItem('role') === 'ROLE_ADMIN')

const filteredDesserts = computed(() => {
  let list = desserts.value
  if (activeSearchName.value) {
    const keyword = activeSearchName.value.toLowerCase()
    list = list.filter(d => d.name.toLowerCase().includes(keyword))
  }
  if (activeSearchDesc.value) {
    const keyword = activeSearchDesc.value.toLowerCase()
    list = list.filter(d => d.description && d.description.toLowerCase().includes(keyword))
  }
  if (activeSearchPriceMin.value != null) {
    list = list.filter(d => d.price >= activeSearchPriceMin.value)
  }
  if (activeSearchPriceMax.value != null) {
    list = list.filter(d => d.price <= activeSearchPriceMax.value)
  }
  if (activeSearchCategoryId.value != null) {
    list = list.filter(d => d.categoryId === activeSearchCategoryId.value)
  }
  return list
})

const pagedDesserts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredDesserts.value.slice(start, start + pageSize.value)
})

const rules = {
  name: [{ required: true, message: '请输入甜品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

const loadDesserts = async () => {
  loading.value = true
  try {
    const res = await getDesserts()
    desserts.value = res.data
  } catch {
    ElMessage.error('加载甜品列表失败')
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  const res = await getCategories()
  categories.value = res.data
}

const getCategoryName = (id) => {
  const cat = categories.value.find(c => c.id === id)
  return cat ? cat.name : '未知'
}

const handleSearch = () => {
  activeSearchName.value = searchName.value
  activeSearchDesc.value = searchDesc.value
  activeSearchPriceMin.value = searchPriceMin.value
  activeSearchPriceMax.value = searchPriceMax.value
  activeSearchCategoryId.value = searchCategoryId.value
  currentPage.value = 1
}

const handleReset = () => {
  searchName.value = ''
  searchDesc.value = ''
  searchPriceMin.value = null
  searchPriceMax.value = null
  searchCategoryId.value = null
  activeSearchName.value = ''
  activeSearchDesc.value = ''
  activeSearchPriceMin.value = null
  activeSearchPriceMax.value = null
  activeSearchCategoryId.value = null
  currentPage.value = 1
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑甜品'
    form.value = { ...row }
  } else {
    dialogTitle.value = '新增甜品'
    form.value = { id: null, name: '', description: '', price: 0, categoryId: null, imageUrl: '', publishTime: null }
  }
  dialogVisible.value = true
}

const handleUpload = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)
    const res = await uploadImage(formData)
    form.value.imageUrl = res.data.url
    ElMessage.success('图片上传成功')
  } catch (err) {
    ElMessage.error(err.response?.data?.error || '图片上传失败')
  }
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.value.id) {
      await updateDessert(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createDessert(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadDesserts()
  } catch (err) {
    ElMessage.error(err.response?.data?.error || err.response?.data?.message || '操作失败')
  } finally {
    saving.value = false
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该甜品吗？', '提示', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }).then(async () => {
    await deleteDessert(id)
    ElMessage.success('删除成功')
    loadDesserts()
  }).catch(() => {})
}

const onSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) return
  const names = selectedRows.value.map(r => r.name).join('、')
  ElMessageBox.confirm(`确认删除选中的 ${selectedRows.value.length} 个甜品吗？(${names})`, '批量删除', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }).then(async () => {
    loading.value = true
    try {
      await Promise.all(selectedRows.value.map(r => deleteDessert(r.id)))
      ElMessage.success('批量删除成功')
      loadDesserts()
    } catch {
      ElMessage.error('批量删除失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCategories()
  loadDesserts()
})
</script>

<style scoped>
.dessert-manager {
  background: white;
  border-radius: 24px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.03);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.toolbar-left {
  display: flex;
  gap: 12px;
  flex: 1;
  flex-wrap: wrap;
}

.search-input {
  width: 180px;
}

.price-input {
  width: 140px;
}

.price-separator {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 14px;
}

.filter-select {
  width: 160px;
}

.toolbar-right {
  display: flex;
  gap: 12px;
}

.custom-table {
  border-radius: 16px;
}

.thumb-img {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
}

.no-img {
  color: #c0c4cc;
}

.price-tag {
  font-weight: 600;
  color: #f5576c;
  font-size: 15px;
}

.action-btns {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.empty-state {
  padding: 40px 0;
}

.image-uploader {
  display: flex;
  align-items: center;
}

.image-uploader :deep(.el-upload) {
  width: 100px;
  height: 100px;
  border: 2px dashed #d9d9d9;
  border-radius: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.2s;
}

.image-uploader :deep(.el-upload:hover) {
  border-color: #667eea;
}

.upload-preview {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 12px;
  display: block;
}

.upload-icon {
  font-size: 28px;
  color: #c0c4cc;
}

.upload-tip {
  margin-top: 6px;
}
</style>

<template>
  <div class="category-manager">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-input
          v-model="searchName"
          placeholder="搜索分类名称..."
          clearable
          :prefix-icon="Search"
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        />
        <el-input
          v-model="searchDesc"
          placeholder="搜索分类描述..."
          clearable
          :prefix-icon="Search"
          size="large"
          class="search-input"
          @keyup.enter="handleSearch"
        />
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
          <el-icon><Plus /></el-icon> 新增分类
        </el-button>
      </div>
    </div>

    <el-table
      ref="tableRef"
      :data="pagedCategories"
      border stripe
      class="custom-table"
      :header-cell-style="{ background: '#f8fafc' }"
      v-loading="loading"
      @selection-change="onSelectionChange"
    >
      <template #empty>
        <div class="empty-state">
          <el-empty description="暂无分类数据" />
        </div>
      </template>
      <el-table-column type="selection" width="50" align="center" v-if="isAdmin" />
      <el-table-column prop="id" label="ID" width="80" align="center" />
      <el-table-column prop="name" label="名称" min-width="150" />
      <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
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
        :total="filteredCategories.length"
        layout="total, sizes, prev, pager, next, jumper"
        background
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" center>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入分类描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确认保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Delete } from '@element-plus/icons-vue'
import { getCategories, createCategory, updateCategory, deleteCategory } from '../api/category'

const categories = ref([])
const loading = ref(false)
const searchName = ref('')
const searchDesc = ref('')
const activeSearchName = ref('')
const activeSearchDesc = ref('')
const dialogVisible = ref(false)
const formRef = ref(null)
const tableRef = ref(null)
const selectedRows = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const form = ref({ id: null, name: '', description: '' })
const dialogTitle = ref('新增分类')

const isAdmin = computed(() => localStorage.getItem('role') === 'ROLE_ADMIN')

const filteredCategories = computed(() => {
  if (!activeSearchName.value && !activeSearchDesc.value) return categories.value
  const keywordName = activeSearchName.value.toLowerCase()
  const keywordDesc = activeSearchDesc.value.toLowerCase()
  return categories.value.filter(c => {
    const matchName = !keywordName || c.name.toLowerCase().includes(keywordName)
    const matchDesc = !keywordDesc || (c.description && c.description.toLowerCase().includes(keywordDesc))
    return matchName && matchDesc
  })
})

const pagedCategories = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return filteredCategories.value.slice(start, start + pageSize.value)
})

const handleSearch = () => {
  activeSearchName.value = searchName.value
  activeSearchDesc.value = searchDesc.value
  currentPage.value = 1
}

const handleReset = () => {
  searchName.value = ''
  searchDesc.value = ''
  activeSearchName.value = ''
  activeSearchDesc.value = ''
  currentPage.value = 1
}

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const loadCategories = async () => {
  loading.value = true
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch {
    ElMessage.error('加载分类列表失败')
  } finally {
    loading.value = false
  }
}

const openDialog = (row) => {
  if (row) {
    dialogTitle.value = '编辑分类'
    form.value = { ...row }
  } else {
    dialogTitle.value = '新增分类'
    form.value = { id: null, name: '', description: '' }
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    if (form.value.id) {
      await updateCategory(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createCategory(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadCategories()
  } catch {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确认删除该分类吗？删除后相关甜品可能受影响。', '提示', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }).then(async () => {
    await deleteCategory(id)
    ElMessage.success('删除成功')
    loadCategories()
  }).catch(() => {})
}

const onSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleBatchDelete = () => {
  if (selectedRows.value.length === 0) return
  const names = selectedRows.value.map(r => r.name).join('、')
  ElMessageBox.confirm(`确认删除选中的 ${selectedRows.value.length} 个分类吗？(${names})`, '批量删除', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }).then(async () => {
    loading.value = true
    try {
      await Promise.all(selectedRows.value.map(r => deleteCategory(r.id)))
      ElMessage.success('批量删除成功')
      loadCategories()
    } catch {
      ElMessage.error('批量删除失败')
    } finally {
      loading.value = false
    }
  }).catch(() => {})
}

onMounted(() => {
  loadCategories()
})
</script>

<style scoped>
.category-manager {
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
}

.search-input {
  width: 240px;
}

.toolbar-right {
  display: flex;
  gap: 12px;
}

.custom-table {
  border-radius: 16px;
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
</style>

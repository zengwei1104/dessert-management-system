<template>
  <div>
    <el-container>
      <el-header>
        <div class="header-left">
          <span class="title">🍰 甜点管理系统</span>
        </div>
        <div class="header-right">
          <span class="user-info">
            <el-icon><User /></el-icon>
            {{ username }} ({{ role === 'ROLE_ADMIN' ? '管理员' : '普通用户' }})
          </span>
          <el-badge :value="totalCount" :hidden="totalCount === 0" v-if="!isAdmin">
            <el-button link class="cart-btn" @click="cartVisible = true">
              <el-icon><ShoppingCart /></el-icon>
              购物车
            </el-button>
          </el-badge>
          <el-button link class="profile-btn" @click="$router.push('/profile')">
            <el-icon><Setting /></el-icon>
            个人中心
          </el-button>
          <el-button type="danger" class="logout-btn" @click="logout" round>
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>

      <!-- 管理员视图 -->
      <el-main v-if="isAdmin">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="📁 分类管理" name="category">
            <CategoryManager />
          </el-tab-pane>
          <el-tab-pane label="🍩 甜品管理" name="dessert">
            <DessertManager />
          </el-tab-pane>
        </el-tabs>
      </el-main>

      <!-- 普通用户视图 -->
      <el-main v-else>
        <div class="user-view">
          <div class="browse-header">
            <div class="search-bar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索甜品..."
                clearable
                :prefix-icon="Search"
                size="large"
                class="user-search"
              />
            </div>
            <div class="category-pills">
              <span
                class="pill"
                :class="{ active: activeCategory === null }"
                @click="activeCategory = null"
              >全部</span>
              <span
                v-for="cat in categories"
                :key="cat.id"
                class="pill"
                :class="{ active: activeCategory === cat.id }"
                @click="activeCategory = cat.id"
              >{{ cat.name }}</span>
            </div>
          </div>

          <div v-loading="loading" class="dessert-grid" v-if="filteredDesserts.length > 0">
            <div
              v-for="item in filteredDesserts"
              :key="item.id"
              class="dessert-card"
            >
              <div class="card-img">
                <img v-if="item.imageUrl" :src="item.imageUrl" alt="item.name" />
                <div v-else class="img-placeholder">🍩</div>
              </div>
              <div class="card-body">
                <h3 class="card-name">{{ item.name }}</h3>
                <p class="card-desc">{{ item.description || '暂无描述' }}</p>
                <div class="card-footer">
                  <span class="card-cat">{{ getCategoryName(item.categoryId) }}</span>
                  <span class="card-price">¥{{ item.price }}</span>
                </div>
                <el-button type="primary" size="small" class="add-cart-btn" @click.stop="addItem(item)">
                  <el-icon><Plus /></el-icon> 加入购物车
                </el-button>
              </div>
            </div>
          </div>

          <el-empty v-else-if="!loading" description="暂无甜品" />
        </div>
      </el-main>
    </el-container>

    <!-- 购物车抽屉 -->
    <el-drawer v-model="cartVisible" title="购物车" size="400px" direction="rtl">
      <div class="cart-content" v-if="items.length > 0">
        <div class="cart-item" v-for="item in items" :key="item.id">
          <img v-if="item.imageUrl" :src="item.imageUrl" class="cart-item-img" />
          <div v-else class="cart-item-placeholder">🍩</div>
          <div class="cart-item-info">
            <span class="cart-item-name">{{ item.name }}</span>
            <span class="cart-item-price">¥{{ item.price }}</span>
          </div>
          <div class="cart-item-qty">
            <el-button size="small" circle @click="decreaseQty(item.id)">-</el-button>
            <span class="qty-num">{{ item.quantity }}</span>
            <el-button size="small" circle @click="increaseQty(item.id)">+</el-button>
          </div>
          <el-button type="danger" link size="small" @click="removeItem(item.id)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>
      <el-empty v-else description="购物车是空的" />

      <template #footer>
        <div class="cart-footer" v-if="items.length > 0">
          <div class="cart-total">
            <span>合计</span>
            <span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <div class="cart-actions">
            <el-button @click="clearCart" size="large" round>清空</el-button>
            <el-button type="primary" size="large" round @click="handleCheckout">去结算</el-button>
          </div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Setting, SwitchButton, Search, ShoppingCart, Delete, Plus } from '@element-plus/icons-vue'
import CategoryManager from '../components/CategoryManager.vue'
import DessertManager from '../components/DessertManager.vue'
import { getDesserts } from '../api/dessert'
import { getCategories } from '../api/category'
import { useCart } from '../stores/cart'

const router = useRouter()
const activeTab = ref('category')
const username = localStorage.getItem('username') || '用户'
const role = localStorage.getItem('role')
const isAdmin = computed(() => role === 'ROLE_ADMIN')

// 购物车
const { items, totalCount, totalPrice, addItem, removeItem, increaseQty, decreaseQty, clearCart } = useCart()
const cartVisible = ref(false)

// 普通用户视图
const desserts = ref([])
const categories = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const activeCategory = ref(null)

const filteredDesserts = computed(() => {
  let list = desserts.value
  if (searchKeyword.value) {
    const key = searchKeyword.value.toLowerCase()
    list = list.filter(d => d.name.toLowerCase().includes(key))
  }
  if (activeCategory.value != null) {
    list = list.filter(d => d.categoryId === activeCategory.value)
  }
  return list
})

const getCategoryName = (id) => {
  const cat = categories.value.find(c => c.id === id)
  return cat ? cat.name : '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const [catRes, desRes] = await Promise.all([getCategories(), getDesserts()])
    categories.value = catRes.data
    desserts.value = desRes.data
  } catch {
    // ignore
  } finally {
    loading.value = false
  }
}

const handleCheckout = () => {
  ElMessage.info('结算功能开发中')
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  localStorage.removeItem('dessert_cart')
  router.push('/login')
}

onMounted(() => {
  if (!isAdmin.value) {
    loadData()
  }
})
</script>

<style scoped>
/* ====== 头部 ====== */
.el-header {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  backdrop-filter: blur(10px);
  color: #1e293b;
  line-height: 60px;
  font-size: 20px;
  padding: 0 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 0 0 #eef2f6, 0 2px 8px rgba(0, 0, 0, 0.02);
  position: sticky;
  top: 0;
  z-index: 100;
}

.title {
  font-weight: 700;
  background: linear-gradient(135deg, #667eea, #764ba2);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-size: 22px;
  letter-spacing: 0.5px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #475569;
  font-size: 14px;
  background: #f1f5f9;
  padding: 6px 14px;
  border-radius: 40px;
}

.profile-btn {
  color: #667eea !important;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.profile-btn:hover {
  background: #f1f5f9 !important;
  color: #764ba2 !important;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 20px;
  border-radius: 40px;
}

.el-main {
  padding: 32px;
  background: transparent;
  min-height: calc(100vh - 60px);
}

.custom-tabs :deep(.el-tabs__header) {
  background: white;
  padding: 0 20px;
  border-radius: 40px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.02);
  margin-bottom: 32px;
}

.custom-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 0;
}

/* ====== 普通用户甜点展示 ====== */
.user-view {
  max-width: 1200px;
  margin: 0 auto;
}

.browse-header {
  margin-bottom: 32px;
}

.search-bar {
  margin-bottom: 20px;
}

.user-search {
  max-width: 360px;
}

.category-pills {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.pill {
  display: inline-block;
  padding: 8px 22px;
  border-radius: 40px;
  font-size: 14px;
  font-weight: 500;
  color: #475569;
  background: white;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.pill:hover {
  color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.pill.active {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

/* ====== 卡片网格 ====== */
.dessert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.dessert-card {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.04);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  cursor: pointer;
}

.dessert-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.08);
}

.card-img {
  width: 100%;
  height: 180px;
  background: linear-gradient(135deg, #f8fafc 0%, #eef2f6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.img-placeholder {
  font-size: 56px;
  opacity: 0.4;
}

.card-body {
  padding: 16px 18px 20px;
}

.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.card-desc {
  font-size: 13px;
  color: #94a3b8;
  margin-bottom: 14px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 36px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-cat {
  font-size: 12px;
  color: #64748b;
  background: #f1f5f9;
  padding: 3px 10px;
  border-radius: 20px;
}

.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #f5576c;
}

.add-cart-btn {
  width: 100%;
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* ====== 购物车 ====== */
.cart-btn {
  color: #475569 !important;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.cart-btn:hover {
  background: #f1f5f9 !important;
  color: #667eea !important;
}

.cart-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 14px;
}

.cart-item-img {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  object-fit: cover;
}

.cart-item-placeholder {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  background: #eef2f6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.cart-item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.cart-item-name {
  font-weight: 600;
  font-size: 14px;
  color: #1e293b;
}

.cart-item-price {
  font-size: 13px;
  color: #f5576c;
  font-weight: 500;
}

.cart-item-qty {
  display: flex;
  align-items: center;
  gap: 8px;
}

.qty-num {
  font-weight: 600;
  min-width: 24px;
  text-align: center;
}

.cart-footer {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.cart-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}

.total-price {
  font-size: 22px;
  color: #f5576c;
}

.cart-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}
</style>

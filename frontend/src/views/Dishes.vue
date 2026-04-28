<template>
  <div class="dishes-page">
    <div class="page-header">
      <h1>菜品展示</h1>
      <p>精心挑选，美味佳肴</p>
    </div>

    <div class="filter-section">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索菜品名称"
        style="width: 300px"
        clearable
        @clear="searchDishes"
        @keyup.enter="searchDishes"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="selectedCategory" placeholder="选择分类" clearable style="width: 200px" @change="searchDishes">
        <el-option label="全部分类" :value="null"></el-option>
        <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
      </el-select>
      <el-button type="primary" @click="searchDishes">搜索</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="dish in dishes" :key="dish.id">
        <el-card class="dish-card" shadow="hover">
          <div class="dish-image" @click="goToDetail(dish.id)">
            <img :src="dish.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + dish.name + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'" :alt="dish.name" />
            <el-tag v-if="dish.isFeatured === 1" type="danger" effect="dark" class="featured-tag">特色</el-tag>
            <el-tag v-if="dish.status === 0" type="info" effect="dark" class="status-tag">已下架</el-tag>
          </div>
          <div class="dish-info">
            <h3 @click="goToDetail(dish.id)">{{ dish.name }}</h3>
            <div class="category" v-if="dish.categoryName">{{ dish.categoryName }}</div>
            <p class="description">{{ dish.description }}</p>
            <div class="price-row">
              <span class="price">¥{{ dish.price }}</span>
              <span class="original-price" v-if="dish.originalPrice > dish.price">¥{{ dish.originalPrice }}</span>
            </div>
            <div class="action-row">
              <span class="sales">销量: {{ dish.sales }}</span>
              <el-button-group>
                <el-button size="small" circle @click="decreaseQuantity(dish)">
                  <el-icon><Minus /></el-icon>
                </el-button>
                <span class="quantity">{{ getQuantity(dish.id) }}</span>
                <el-button size="small" type="primary" circle @click="increaseQuantity(dish)">
                  <el-icon><Plus /></el-icon>
                </el-button>
              </el-button-group>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[12, 24, 48]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchDishes"
        @current-change="fetchDishes"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { dishApi, categoryApi } from '@/api'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const searchKeyword = ref('')
const selectedCategory = ref<number | null>(null)
const categories = ref<any[]>([])
const dishes = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const getQuantity = (dishId: number) => {
  const item = cartStore.items.find(i => i.dishId === dishId)
  return item ? item.quantity : 0
}

const increaseQuantity = (dish: any) => {
  cartStore.addItem(dish, 1)
}

const decreaseQuantity = (dish: any) => {
  const currentQty = getQuantity(dish.id)
  if (currentQty > 0) {
    cartStore.updateQuantity(dish.id, currentQty - 1)
  }
}

const fetchCategories = async () => {
  try {
    const res = await categoryApi.list()
    if (res.code === 200) {
      categories.value = res.data
    }
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchDishes = async () => {
  try {
    const params: any = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    if (searchKeyword.value) {
      params.name = searchKeyword.value
    }
    if (selectedCategory.value) {
      params.categoryId = selectedCategory.value
    }

    const res = await dishApi.page(params)
    if (res.code === 200) {
      dishes.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取菜品失败:', error)
  }
}

const searchDishes = () => {
  currentPage.value = 1
  fetchDishes()
}

const goToDetail = (id: number) => {
  router.push(`/dishes/${id}`)
}

onMounted(() => {
  fetchCategories()
  fetchDishes()
})
</script>

<style lang="scss" scoped>
.dishes-page {
  .page-header {
    text-align: center;
    margin-bottom: 30px;

    h1 {
      font-size: 32px;
      margin-bottom: 10px;
      color: #303133;
    }

    p {
      color: #909399;
    }
  }

  .filter-section {
    display: flex;
    gap: 15px;
    margin-bottom: 30px;
    flex-wrap: wrap;
  }

  .dish-card {
    margin-bottom: 20px;

    .dish-image {
      height: 160px;
      overflow: hidden;
      position: relative;
      cursor: pointer;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform 0.3s ease;
      }

      &:hover img {
        transform: scale(1.05);
      }

      .featured-tag, .status-tag {
        position: absolute;
        top: 10px;
      }

      .featured-tag {
        left: 10px;
      }

      .status-tag {
        right: 10px;
      }
    }

    .dish-info {
      padding: 15px;

      h3 {
        font-size: 16px;
        margin: 0 0 5px 0;
        color: #303133;
        cursor: pointer;

        &:hover {
          color: #409eff;
        }
      }

      .category {
        font-size: 12px;
        color: #409eff;
        margin-bottom: 8px;
      }

      .description {
        font-size: 12px;
        color: #909399;
        margin: 0 0 10px 0;
        height: 32px;
        overflow: hidden;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }

      .price-row {
        margin-bottom: 10px;

        .price {
          font-size: 18px;
          color: #f56c6c;
          font-weight: bold;
        }

        .original-price {
          font-size: 12px;
          color: #c0c4cc;
          text-decoration: line-through;
          margin-left: 8px;
        }
      }

      .action-row {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .sales {
          font-size: 12px;
          color: #909399;
        }

        .quantity {
          padding: 0 10px;
          font-size: 14px;
        }
      }
    }
  }

  .pagination-wrapper {
    display: flex;
    justify-content: center;
    margin-top: 30px;
  }
}
</style>
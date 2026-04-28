<template>
  <div class="dish-detail-page">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/dishes' }">菜品展示</el-breadcrumb-item>
      <el-breadcrumb-item>{{ dish?.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card v-loading="loading" class="detail-card">
      <el-row :gutter="40">
        <el-col :span="12">
          <div class="dish-image">
            <img
              :src="dish?.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + dish?.name + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'"
              :alt="dish?.name"
            />
            <el-tag v-if="dish?.isFeatured === 1" type="danger" effect="dark" class="featured-tag">特色菜</el-tag>
            <el-tag v-if="dish?.status === 0" type="info" effect="dark" class="status-tag">已下架</el-tag>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="dish-info">
            <h1 class="dish-name">{{ dish?.name }}</h1>
            <div class="dish-meta">
              <span v-if="dish?.categoryName" class="category">
                <el-tag>{{ dish.categoryName }}</el-tag>
              </span>
              <span class="sales">销量: {{ dish?.sales }}</span>
              <span class="popularity">
                <el-rate
                  v-model="popularityValue"
                  disabled
                  show-score
                  text-color="#ff9900"
                  score-template="{value}分"
                ></el-rate>
              </span>
            </div>
            <div class="price-section">
              <span class="current-price">¥{{ dish?.price }}</span>
              <span v-if="dish?.originalPrice && dish.originalPrice > dish.price" class="original-price">
                原价 ¥{{ dish.originalPrice }}
              </span>
            </div>
            <el-divider />
            <div class="description-section">
              <h3>菜品介绍</h3>
              <p>{{ dish?.description || '暂无介绍' }}</p>
            </div>
            <el-divider />
            <div class="action-section">
              <div class="quantity-control">
                <span>数量:</span>
                <el-button-group>
                  <el-button @click="decreaseQuantity">
                    <el-icon><Minus /></el-icon>
                  </el-button>
                  <span class="quantity">{{ quantity }}</span>
                  <el-button type="primary" @click="increaseQuantity">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                </el-button-group>
              </div>
              <el-button
                type="primary"
                size="large"
                :disabled="dish?.status === 0"
                @click="addToCart"
              >
                <el-icon><ShoppingCart /></el-icon>
                加入购物车
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { dishApi } from '@/api'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const loading = ref(false)
const dish = ref<any>(null)
const quantity = ref(1)

const popularityValue = computed(() => {
  return dish.value?.popularityScore ? dish.value.popularityScore / 2 : 0
})

const fetchDishDetail = async () => {
  const id = route.params.id
  if (!id) return

  loading.value = true
  try {
    const res = await dishApi.getById(Number(id))
    if (res.code === 200) {
      dish.value = res.data
    }
  } catch (error) {
    console.error('获取菜品详情失败:', error)
  } finally {
    loading.value = false
  }
}

const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--
  }
}

const increaseQuantity = () => {
  quantity.value++
}

const addToCart = () => {
  if (!dish.value) return

  cartStore.addItem(dish.value, quantity.value)
  ElMessage.success(`已添加 ${quantity.value} 份 ${dish.value.name} 到购物车`)
}

onMounted(() => {
  fetchDishDetail()
})
</script>

<style lang="scss" scoped>
.dish-detail-page {
  .breadcrumb {
    margin-bottom: 20px;
  }

  .detail-card {
    .dish-image {
      position: relative;
      width: 100%;
      height: 400px;
      overflow: hidden;
      border-radius: 8px;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .featured-tag, .status-tag {
        position: absolute;
        top: 15px;
      }

      .featured-tag {
        left: 15px;
      }

      .status-tag {
        right: 15px;
      }
    }

    .dish-info {
      .dish-name {
        font-size: 28px;
        margin: 0 0 15px 0;
        color: #303133;
      }

      .dish-meta {
        display: flex;
        align-items: center;
        gap: 20px;
        margin-bottom: 20px;

        .sales {
          color: #909399;
          font-size: 14px;
        }
      }

      .price-section {
        margin-bottom: 20px;

        .current-price {
          font-size: 32px;
          color: #f56c6c;
          font-weight: bold;
        }

        .original-price {
          font-size: 16px;
          color: #c0c4cc;
          text-decoration: line-through;
          margin-left: 10px;
        }
      }

      .description-section {
        h3 {
          font-size: 16px;
          margin: 0 0 10px 0;
          color: #303133;
        }

        p {
          color: #606266;
          line-height: 1.8;
        }
      }

      .action-section {
        display: flex;
        align-items: center;
        gap: 20px;

        .quantity-control {
          display: flex;
          align-items: center;
          gap: 10px;

          .quantity {
            padding: 0 15px;
            font-size: 16px;
            font-weight: bold;
          }
        }
      }
    }
  }
}
</style>
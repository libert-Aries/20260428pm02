<template>
  <div class="home">
    <div class="hero-section">
      <div class="hero-content">
        <h1>欢迎来到酒店点餐系统</h1>
        <p>品尝美味佳肴，享受舒适用餐体验</p>
        <el-button type="primary" size="large" @click="goToDishes">
          浏览菜品
          <el-icon class="ml-2"><Right /></el-icon>
        </el-button>
        <el-button size="large" @click="goToTables">
          预订桌位
          <el-icon class="ml-2"><Calendar /></el-icon>
        </el-button>
      </div>
    </div>

    <div class="featured-section">
      <div class="section-header">
        <h2>
          <el-icon><Star /></el-icon>
          特色推荐
        </h2>
        <p>精选人气菜品，让您垂涎欲滴</p>
      </div>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="dish in featuredDishes" :key="dish.id">
          <el-card class="dish-card" shadow="hover" @click="goToDishDetail(dish.id)">
            <div class="dish-image">
              <img :src="dish.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + dish.name + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'" :alt="dish.name" />
              <el-tag v-if="dish.isFeatured === 1" type="danger" effect="dark" class="featured-tag">特色菜</el-tag>
            </div>
            <div class="dish-info">
              <h3>{{ dish.name }}</h3>
              <p class="description">{{ dish.description }}</p>
              <div class="price-row">
                <span class="price">¥{{ dish.price }}</span>
                <span class="original-price" v-if="dish.originalPrice > dish.price">¥{{ dish.originalPrice }}</span>
              </div>
              <div class="dish-meta">
                <span><el-icon><TrendCharts /></el-icon> 销量: {{ dish.sales }}</span>
                <span><el-icon><Star /></el-icon> {{ dish.popularityScore }}分</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="categories-section">
      <div class="section-header">
        <h2>
          <el-icon><Menu /></el-icon>
          菜品分类
        </h2>
      </div>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" v-for="category in categories" :key="category.id">
          <div class="category-card" @click="goToCategoryDishes(category.id)">
            <el-icon size="48"><Food /></el-icon>
            <h3>{{ category.name }}</h3>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { dishApi, categoryApi } from '@/api'

const router = useRouter()
const featuredDishes = ref<any[]>([])
const categories = ref<any[]>([])

const fetchFeaturedDishes = async () => {
  try {
    const res = await dishApi.getFeatured()
    if (res.code === 200) {
      featuredDishes.value = res.data
    }
  } catch (error) {
    console.error('获取特色菜品失败:', error)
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

const goToDishes = () => {
  router.push('/dishes')
}

const goToTables = () => {
  router.push('/tables')
}

const goToDishDetail = (id: number) => {
  router.push(`/dishes/${id}`)
}

const goToCategoryDishes = (_categoryId: number) => {
  router.push('/dishes')
}

onMounted(() => {
  fetchFeaturedDishes()
  fetchCategories()
})
</script>

<style lang="scss" scoped>
.home {
  .hero-section {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    padding: 80px 20px;
    text-align: center;
    border-radius: 12px;
    margin-bottom: 40px;

    .hero-content {
      max-width: 800px;
      margin: 0 auto;

      h1 {
        font-size: 42px;
        margin-bottom: 20px;
        font-weight: 600;
      }

      p {
        font-size: 18px;
        margin-bottom: 30px;
        opacity: 0.9;
      }

      .el-button {
        margin: 0 10px;
      }
    }
  }

  .featured-section {
    margin-bottom: 40px;

    .section-header {
      text-align: center;
      margin-bottom: 30px;

      h2 {
        font-size: 28px;
        margin-bottom: 10px;
        color: #303133;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
      }

      p {
        color: #909399;
        font-size: 14px;
      }
    }

    .dish-card {
      cursor: pointer;
      margin-bottom: 20px;
      transition: transform 0.3s ease;

      &:hover {
        transform: translateY(-5px);
      }

      .dish-image {
        height: 180px;
        overflow: hidden;
        position: relative;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .featured-tag {
          position: absolute;
          top: 10px;
          left: 10px;
        }
      }

      .dish-info {
        padding: 15px;

        h3 {
          font-size: 16px;
          margin: 0 0 8px 0;
          color: #303133;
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
          margin-bottom: 8px;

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

        .dish-meta {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: #909399;
        }
      }
    }
  }

  .categories-section {
    .section-header {
      text-align: center;
      margin-bottom: 30px;

      h2 {
        font-size: 28px;
        color: #303133;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 10px;
      }
    }

    .category-card {
      background: white;
      border-radius: 12px;
      padding: 40px 20px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s ease;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

      &:hover {
        background: #409eff;
        color: white;
        transform: translateY(-5px);

        .el-icon {
          color: white;
        }
      }

      .el-icon {
        color: #409eff;
        margin-bottom: 15px;
      }

      h3 {
        margin: 0;
        font-size: 16px;
        color: inherit;
      }
    }
  }
}
</style>
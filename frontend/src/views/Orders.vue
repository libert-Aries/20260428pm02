<template>
  <div class="orders-page">
    <div class="page-header">
      <h1>我的订单</h1>
    </div>

    <div class="order-list" v-loading="loading">
      <el-empty v-if="orders.length === 0" description="暂无订单">
        <el-button type="primary" @click="goToDishes">去点餐</el-button>
      </el-empty>

      <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-time">{{ order.createTime }}</span>
          </div>
          <el-tag :type="getStatusTagType(order.status)" effect="dark">
            {{ getStatusText(order.status) }}
          </el-tag>
        </div>

        <el-divider />

        <div class="order-items">
          <div v-for="item in order.orderItems" :key="item.id" class="order-item">
            <img
              :src="item.dishImage || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + item.dishName + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'"
              :alt="item.dishName"
              class="item-image"
            />
            <div class="item-info">
              <h4>{{ item.dishName }}</h4>
              <p class="item-price">¥{{ item.price }} × {{ item.quantity }}</p>
            </div>
            <span class="item-total">¥{{ item.amount.toFixed(2) }}</span>
          </div>
        </div>

        <el-divider />

        <div class="order-footer">
          <div class="order-details">
            <span v-if="order.tableNumber">桌位: {{ order.tableNumber }}</span>
            <span v-if="order.peopleCount">用餐人数: {{ order.peopleCount }}人</span>
            <span v-if="order.contactName">联系人: {{ order.contactName }}</span>
          </div>
          <div class="order-actions">
            <span class="total-amount">
              合计: <span class="amount">¥{{ order.totalAmount.toFixed(2) }}</span>
            </span>
            <el-button
              v-if="order.status === 0 || order.status === 1"
              type="danger"
              size="small"
              @click="cancelOrder(order)"
            >
              取消订单
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrapper" v-if="orders.length > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchOrders"
        @current-change="fetchOrders"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status: number) => {
  const map: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getStatusTagType = (status: number) => {
  const map: Record<number, string> = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const fetchOrders = async () => {
  if (!userStore.user?.id) return

  loading.value = true
  try {
    const res = await orderApi.getByUserId(userStore.user.id)
    if (res.code === 200) {
      orders.value = res.data
      total.value = res.data.length
    }
  } catch (error) {
    console.error('获取订单失败:', error)
  } finally {
    loading.value = false
  }
}

const cancelOrder = async (order: any) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await orderApi.cancel(order.id)
    if (res.code === 200) {
      ElMessage.success('订单已取消')
      fetchOrders()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
    }
  }
}

const goToDishes = () => {
  router.push('/dishes')
}

onMounted(() => {
  fetchOrders()
})
</script>

<style lang="scss" scoped>
.orders-page {
  .page-header {
    margin-bottom: 20px;

    h1 {
      font-size: 28px;
      color: #303133;
    }
  }

  .order-list {
    .order-card {
      margin-bottom: 20px;

      .order-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .order-info {
          display: flex;
          gap: 20px;

          .order-no {
            font-weight: bold;
            color: #303133;
          }

          .order-time {
            color: #909399;
            font-size: 14px;
          }
        }
      }

      .order-items {
        max-height: 300px;
        overflow-y: auto;

        .order-item {
          display: flex;
          align-items: center;
          padding: 10px 0;

          .item-image {
            width: 60px;
            height: 60px;
            object-fit: cover;
            border-radius: 4px;
            margin-right: 15px;
          }

          .item-info {
            flex: 1;

            h4 {
              margin: 0 0 5px 0;
              font-size: 14px;
              color: #303133;
            }

            .item-price {
              margin: 0;
              font-size: 12px;
              color: #909399;
            }
          }

          .item-total {
            font-weight: bold;
            color: #f56c6c;
          }
        }
      }

      .order-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .order-details {
          display: flex;
          gap: 20px;
          font-size: 14px;
          color: #606266;
        }

        .order-actions {
          display: flex;
          align-items: center;
          gap: 15px;

          .total-amount {
            font-size: 14px;

            .amount {
              font-size: 20px;
              color: #f56c6c;
              font-weight: bold;
            }
          }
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
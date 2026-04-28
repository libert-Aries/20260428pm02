<template>
  <div class="reservations-page">
    <div class="page-header">
      <h1>我的预订</h1>
    </div>

    <div class="reservation-list" v-loading="loading">
      <el-empty v-if="reservations.length === 0" description="暂无预订">
        <el-button type="primary" @click="goToTables">去预订桌位</el-button>
      </el-empty>

      <el-card v-for="reservation in reservations" :key="reservation.id" class="reservation-card" shadow="hover">
        <div class="reservation-header">
          <div class="reservation-info">
            <span class="reservation-no">预订号: {{ reservation.reservationNo }}</span>
            <span class="reservation-time">创建时间: {{ reservation.createTime }}</span>
          </div>
          <el-tag :type="getStatusTagType(reservation.status)" effect="dark">
            {{ getStatusText(reservation.status) }}
          </el-tag>
        </div>

        <el-divider />

        <el-descriptions :column="2" border>
          <el-descriptions-item label="桌号">{{ reservation.tableNumber }}</el-descriptions-item>
          <el-descriptions-item label="预订时间">{{ reservation.reservationTime }}</el-descriptions-item>
          <el-descriptions-item label="用餐人数">{{ reservation.peopleCount }}人</el-descriptions-item>
          <el-descriptions-item label="联系人">{{ reservation.contactName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ reservation.contactPhone }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ reservation.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ reservation.remark || '无' }}</el-descriptions-item>
        </el-descriptions>

        <div class="reservation-actions">
          <el-button
            v-if="reservation.status === 0 || reservation.status === 1"
            type="danger"
            @click="cancelReservation(reservation)"
          >
            取消预订
          </el-button>
        </div>
      </el-card>
    </div>

    <div class="pagination-wrapper" v-if="reservations.length > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchReservations"
        @current-change="fetchReservations"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reservationApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const reservations = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status: number) => {
  const map: Record<number, string> = { 0: '待确认', 1: '已确认', 2: '已使用', 3: '已取消' }
  return map[status] || '未知'
}

const getStatusTagType = (status: number) => {
  const map: Record<number, string> = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const fetchReservations = async () => {
  if (!userStore.user?.id) return

  loading.value = true
  try {
    const res = await reservationApi.getByUserId(userStore.user.id)
    if (res.code === 200) {
      reservations.value = res.data
      total.value = res.data.length
    }
  } catch (error) {
    console.error('获取预订失败:', error)
  } finally {
    loading.value = false
  }
}

const cancelReservation = async (reservation: any) => {
  try {
    await ElMessageBox.confirm('确定要取消该预订吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await reservationApi.cancel(reservation.id)
    if (res.code === 200) {
      ElMessage.success('预订已取消')
      fetchReservations()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消预订失败:', error)
    }
  }
}

const goToTables = () => {
  router.push('/tables')
}

onMounted(() => {
  fetchReservations()
})
</script>

<style lang="scss" scoped>
.reservations-page {
  .page-header {
    margin-bottom: 20px;

    h1 {
      font-size: 28px;
      color: #303133;
    }
  }

  .reservation-list {
    .reservation-card {
      margin-bottom: 20px;

      .reservation-header {
        display: flex;
        justify-content: space-between;
        align-items: center;

        .reservation-info {
          display: flex;
          gap: 20px;

          .reservation-no {
            font-weight: bold;
            color: #303133;
          }

          .reservation-time {
            color: #909399;
            font-size: 14px;
          }
        }
      }

      .reservation-actions {
        margin-top: 20px;
        text-align: right;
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
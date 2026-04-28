<template>
  <div class="tables-page">
    <div class="page-header">
      <h1>桌位预订</h1>
      <p>选择合适的桌位，享受舒适的用餐体验</p>
    </div>

    <div class="filter-section">
      <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 200px" @change="filterTables">
        <el-option label="全部状态" :value="null"></el-option>
        <el-option label="空闲" :value="0"></el-option>
        <el-option label="已预订" :value="1"></el-option>
        <el-option label="使用中" :value="2"></el-option>
      </el-select>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="table in tables" :key="table.id">
        <el-card class="table-card" shadow="hover" :class="{ 'table-unavailable': table.status !== 0 }">
          <div class="table-icon">
            <el-icon :size="60" :class="getStatusIconClass(table.status)"><OfficeBuilding /></el-icon>
            <el-tag :type="getStatusTagType(table.status)" effect="dark" class="status-tag">
              {{ getStatusText(table.status) }}
            </el-tag>
          </div>
          <div class="table-info">
            <h3>桌号: {{ table.tableNumber }}</h3>
            <p class="capacity">
              <el-icon><User /></el-icon>
              容纳: {{ table.capacity }}人
            </p>
            <p class="description">{{ table.description }}</p>
            <el-button
              type="primary"
              :disabled="table.status !== 0"
              @click="openReservationDialog(table)"
              style="width: 100%"
            >
              {{ table.status === 0 ? '立即预订' : '不可预订' }}
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="dialogVisible"
      title="预订桌位"
      width="500px"
    >
      <el-form :model="reservationForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="桌号">
          <el-input :value="selectedTable?.tableNumber" disabled />
        </el-form-item>
        <el-form-item label="容纳人数">
          <el-input :value="selectedTable?.capacity + '人'" disabled />
        </el-form-item>
        <el-form-item label="用餐人数" prop="peopleCount">
          <el-input-number v-model="reservationForm.peopleCount" :min="1" :max="selectedTable?.capacity || 10" />
        </el-form-item>
        <el-form-item label="预订时间" prop="reservationTime">
          <el-date-picker
            v-model="reservationForm.reservationTime"
            type="datetime"
            placeholder="选择预订时间"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="reservationForm.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="reservationForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="reservationForm.remark"
            type="textarea"
            :rows="3"
            placeholder="特殊需求备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReservation">确认预订</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { tableApi, reservationApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const filterStatus = ref<number | null>(null)
const tables = ref<any[]>([])
const allTables = ref<any[]>([])
const dialogVisible = ref(false)
const selectedTable = ref<any>(null)
const submitting = ref(false)
const formRef = ref<FormInstance>()

const reservationForm = reactive({
  peopleCount: 1,
  reservationTime: null as Date | null,
  contactName: '',
  contactPhone: '',
  remark: ''
})

const rules: FormRules = {
  peopleCount: [{ required: true, message: '请输入用餐人数', trigger: 'blur' }],
  reservationTime: [{ required: true, message: '请选择预订时间', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = { 0: '空闲', 1: '已预订', 2: '使用中' }
  return map[status] || '未知'
}

const getStatusTagType = (status: number) => {
  const map: Record<number, string> = { 0: 'success', 1: 'warning', 2: 'danger' }
  return map[status] || 'info'
}

const getStatusIconClass = (status: number) => {
  const map: Record<number, string> = { 0: 'icon-available', 1: 'icon-reserved', 2: 'icon-occupied' }
  return map[status] || ''
}

const disabledDate = (time: Date) => {
  return time.getTime() < Date.now() - 8.64e7
}

const fetchTables = async () => {
  try {
    const res = await tableApi.list()
    if (res.code === 200) {
      allTables.value = res.data
      tables.value = res.data
    }
  } catch (error) {
    console.error('获取桌位失败:', error)
  }
}

const filterTables = () => {
  if (filterStatus.value === null) {
    tables.value = allTables.value
  } else {
    tables.value = allTables.value.filter(t => t.status === filterStatus.value)
  }
}

const openReservationDialog = (table: any) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  selectedTable.value = table
  reservationForm.peopleCount = 1
  reservationForm.reservationTime = null
  reservationForm.contactName = userStore.user?.realName || ''
  reservationForm.contactPhone = userStore.user?.phone || ''
  reservationForm.remark = ''
  dialogVisible.value = true
}

const submitReservation = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const data = {
          userId: userStore.user?.id,
          tableId: selectedTable.value.id,
          peopleCount: reservationForm.peopleCount,
          reservationTime: reservationForm.reservationTime,
          contactName: reservationForm.contactName,
          contactPhone: reservationForm.contactPhone,
          remark: reservationForm.remark
        }

        const res = await reservationApi.create(data)
        if (res.code === 200) {
          ElMessage.success('预订成功！')
          dialogVisible.value = false
          fetchTables()
        }
      } catch (error) {
        console.error('预订失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchTables()
})
</script>

<style lang="scss" scoped>
.tables-page {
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
    margin-bottom: 30px;
  }

  .table-card {
    margin-bottom: 20px;
    transition: transform 0.3s ease;

    &:hover {
      transform: translateY(-5px);
    }

    &.table-unavailable {
      opacity: 0.7;
    }

    .table-icon {
      text-align: center;
      padding: 30px 20px;
      position: relative;

      .el-icon {
        .icon-available {
          color: #67c23a;
        }

        .icon-reserved {
          color: #e6a23c;
        }

        .icon-occupied {
          color: #f56c6c;
        }
      }

      .status-tag {
        position: absolute;
        top: 15px;
        right: 15px;
      }
    }

    .table-info {
      padding: 0 15px 15px;

      h3 {
        font-size: 18px;
        margin: 0 0 10px 0;
        color: #303133;
      }

      .capacity {
        display: flex;
        align-items: center;
        gap: 5px;
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }

      .description {
        font-size: 12px;
        color: #909399;
        margin-bottom: 15px;
      }
    }
  }
}
</style>
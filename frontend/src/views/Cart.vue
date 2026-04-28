<template>
  <div class="cart-page">
    <div class="page-header">
      <h1>购物车</h1>
    </div>

    <el-card v-if="cartStore.items.length > 0" class="cart-card">
      <el-table :data="cartStore.items" style="width: 100%">
        <el-table-column label="菜品" min-width="200">
          <template #default="scope">
            <div class="dish-item">
              <img
                :src="scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + scope.row.name + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'"
                :alt="scope.row.name"
                class="dish-image"
              />
              <div class="dish-info">
                <h4>{{ scope.row.name }}</h4>
                <span class="price">¥{{ scope.row.price }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="180" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button size="small" circle @click="decreaseQuantity(scope.row.dishId)">
                <el-icon><Minus /></el-icon>
              </el-button>
              <span class="quantity">{{ scope.row.quantity }}</span>
              <el-button size="small" type="primary" circle @click="increaseQuantity(scope.row)">
                <el-icon><Plus /></el-icon>
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template #default="scope">
            <span class="subtotal">¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="scope">
            <el-button type="danger" link @click="removeItem(scope.row.dishId)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-empty v-else description="购物车是空的">
      <el-button type="primary" @click="goToDishes">去逛逛</el-button>
    </el-empty>

    <div v-if="cartStore.items.length > 0" class="cart-footer">
      <div class="footer-left">
        <el-button type="danger" plain @click="clearCart">清空购物车</el-button>
      </div>
      <div class="footer-right">
        <span class="total-text">
          共 <span class="total-count">{{ cartStore.totalCount }}</span> 件商品
        </span>
        <span class="total-price">
          合计: <span class="price">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
        </span>
        <el-button type="primary" size="large" :loading="submitting" @click="submitOrder">
          提交订单
        </el-button>
      </div>
    </div>

    <el-dialog v-model="orderDialogVisible" title="确认订单" width="600px">
      <el-form :model="orderForm" :rules="orderRules" ref="orderFormRef" label-width="100px">
        <el-form-item label="选择桌位" prop="tableId">
          <el-select v-model="orderForm.tableId" placeholder="请选择桌位（可选）" style="width: 100%" clearable>
            <el-option v-for="table in availableTables" :key="table.id" :label="`桌号 ${table.tableNumber} (容纳${table.capacity}人)`" :value="table.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="用餐人数" prop="peopleCount">
          <el-input-number v-model="orderForm.peopleCount" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="orderForm.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="orderForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" :rows="3" placeholder="特殊需求备注（可选）" />
        </el-form-item>
      </el-form>
      <el-divider>订单明细</el-divider>
      <div class="order-items">
        <div v-for="item in cartStore.items" :key="item.id" class="order-item">
          <span>{{ item.name }}</span>
          <span>¥{{ item.price }} × {{ item.quantity }}</span>
          <span class="item-total">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
        </div>
      </div>
      <div class="order-total">
        <span>总计: </span>
        <span class="total-amount">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
      </div>
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="confirmOrder">确认下单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'
import { tableApi, orderApi } from '@/api'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const submitting = ref(false)
const orderDialogVisible = ref(false)
const availableTables = ref<any[]>([])
const orderFormRef = ref<FormInstance>()

const orderForm = reactive({
  tableId: null as number | null,
  peopleCount: 1,
  contactName: '',
  contactPhone: '',
  remark: ''
})

const orderRules: FormRules = {
  peopleCount: [{ required: true, message: '请输入用餐人数', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const decreaseQuantity = (dishId: number) => {
  const item = cartStore.items.find(i => i.dishId === dishId)
  if (item && item.quantity > 1) {
    cartStore.updateQuantity(dishId, item.quantity - 1)
  }
}

const increaseQuantity = (item: any) => {
  cartStore.addItem({ id: item.dishId, name: item.name, price: item.price, image: item.image }, 1)
}

const removeItem = (dishId: number) => {
  cartStore.removeItem(dishId)
}

const clearCart = () => {
  cartStore.clearCart()
}

const goToDishes = () => {
  router.push('/dishes')
}

const fetchAvailableTables = async () => {
  try {
    const res = await tableApi.getAvailable()
    if (res.code === 200) {
      availableTables.value = res.data
    }
  } catch (error) {
    console.error('获取可用桌位失败:', error)
  }
}

const submitOrder = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  orderForm.contactName = userStore.user?.realName || ''
  orderForm.contactPhone = userStore.user?.phone || ''
  orderDialogVisible = true
}

const confirmOrder = async () => {
  if (!orderFormRef.value) return

  await orderFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const orderItems = cartStore.items.map(item => ({
          dishId: item.dishId,
          quantity: item.quantity,
          price: item.price,
          amount: item.price * item.quantity
        }))

        const data = {
          userId: userStore.user?.id,
          tableId: orderForm.tableId,
          totalAmount: cartStore.totalPrice,
          peopleCount: orderForm.peopleCount,
          contactName: orderForm.contactName,
          contactPhone: orderForm.contactPhone,
          remark: orderForm.remark,
          orderItems
        }

        const res = await orderApi.create(data)
        if (res.code === 200) {
          ElMessage.success('下单成功！')
          cartStore.clearCart()
          orderDialogVisible = false
          router.push('/orders')
        }
      } catch (error) {
        console.error('下单失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

onMounted(() => {
  fetchAvailableTables()
})
</script>

<style lang="scss" scoped>
.cart-page {
  .page-header {
    margin-bottom: 20px;

    h1 {
      font-size: 28px;
      color: #303133;
    }
  }

  .cart-card {
    margin-bottom: 20px;
  }

  .dish-item {
    display: flex;
    align-items: center;

    .dish-image {
      width: 60px;
      height: 60px;
      object-fit: cover;
      border-radius: 4px;
      margin-right: 15px;
    }

    .dish-info {
      h4 {
        margin: 0 0 5px 0;
        font-size: 14px;
        color: #303133;
      }

      .price {
        color: #f56c6c;
        font-weight: bold;
      }
    }
  }

  .quantity {
    padding: 0 10px;
  }

  .subtotal {
    color: #f56c6c;
    font-weight: bold;
  }

  .cart-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: white;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    position: sticky;
    bottom: 20px;
    z-index: 100;

    .footer-right {
      display: flex;
      align-items: center;
      gap: 20px;

      .total-text {
        font-size: 14px;
        color: #606266;

        .total-count {
          color: #f56c6c;
          font-weight: bold;
        }
      }

      .total-price {
        font-size: 16px;

        .price {
          font-size: 24px;
          color: #f56c6c;
          font-weight: bold;
        }
      }
    }
  }

  .order-items {
    max-height: 200px;
    overflow-y: auto;
    margin-bottom: 15px;

    .order-item {
      display: flex;
      justify-content: space-between;
      padding: 10px 0;
      border-bottom: 1px solid #ebeef5;

      .item-total {
        font-weight: bold;
        color: #f56c6c;
      }
    }
  }

  .order-total {
    text-align: right;
    font-size: 16px;

    .total-amount {
      font-size: 24px;
      color: #f56c6c;
      font-weight: bold;
    }
  }
}
</style>
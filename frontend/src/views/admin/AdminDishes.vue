<template>
  <div class="admin-dishes-page">
    <div class="page-header">
      <h1>菜品管理</h1>
      <el-button type="primary" @click="openCreateDialog">
        <el-icon><Plus /></el-icon>
        新增菜品
      </el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="菜品名称">
          <el-input v-model="filterForm.name" placeholder="请输入菜品名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.categoryId" placeholder="请选择分类" clearable style="width: 150px">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchDishes">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="dishes" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column label="图片" width="100">
          <template #default="scope">
            <el-image
              :src="scope.row.image || 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' + encodeURIComponent('美味诱人的' + scope.row.name + '，中餐摆盘，精美餐具，餐厅环境') + '&image_size=square'"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px"
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" min-width="150"></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="100"></el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            <span style="color: #f56c6c; font-weight: bold">¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="originalPrice" label="原价" width="100">
          <template #default="scope">
            <span v-if="scope.row.originalPrice">¥{{ scope.row.originalPrice }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="80"></el-table-column>
        <el-table-column prop="popularityScore" label="受欢迎度" width="100">
          <template #default="scope">
            <el-rate
              :model-value="scope.row.popularityScore / 2"
              disabled
              show-score
              text-color="#ff9900"
              score-template="{value}分"
            ></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="isFeatured" label="特色菜" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.isFeatured === 1 ? 'danger' : 'info'" effect="dark">
              {{ scope.row.isFeatured === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="dark">
              {{ scope.row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="toggleFeatured(scope.row)">
              {{ scope.row.isFeatured === 1 ? '取消特色' : '设为特色' }}
            </el-button>
            <el-button type="primary" link @click="openEditDialog(scope.row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchDishes"
          @current-change="fetchDishes"
        />
      </div>
    </el-card>

    <el-button type="warning" style="margin-top: 20px" @click="cleanUnpopularDishes">
      <el-icon><Delete /></el-icon>
      清理不受欢迎的菜品（评分低于4.0或销量为0）
    </el-button>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜品' : '新增菜品'"
      width="600px"
    >
      <el-form :model="dishForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="dishForm.name" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="dishForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="dishForm.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="dishForm.originalPrice" :min="0" :precision="2" placeholder="不填则与价格相同" />
        </el-form-item>
        <el-form-item label="图片">
          <el-input v-model="dishForm.image" placeholder="请输入图片URL（可选）" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dishForm.description" type="textarea" :rows="3" placeholder="请输入菜品描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dishForm.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="特色菜">
          <el-switch v-model="dishForm.isFeatured" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { dishApi, categoryApi } from '@/api'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const dishes = ref<any[]>([])
const categories = ref<any[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const formRef = ref<FormInstance>()

const filterForm = reactive({
  name: '',
  categoryId: null as number | null
})

const dishForm = reactive({
  id: null as number | null,
  name: '',
  categoryId: null as number | null,
  price: 0,
  originalPrice: null as number | null,
  image: '',
  description: '',
  status: 1,
  isFeatured: 0
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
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
  loading.value = true
  try {
    const params: any = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    if (filterForm.name) {
      params.name = filterForm.name
    }
    if (filterForm.categoryId) {
      params.categoryId = filterForm.categoryId
    }

    const res = await dishApi.page(params)
    if (res.code === 200) {
      dishes.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('获取菜品失败:', error)
  } finally {
    loading.value = false
  }
}

const resetFilter = () => {
  filterForm.name = ''
  filterForm.categoryId = null
  fetchDishes()
}

const openCreateDialog = () => {
  isEdit.value = false
  dishForm.id = null
  dishForm.name = ''
  dishForm.categoryId = null
  dishForm.price = 0
  dishForm.originalPrice = null
  dishForm.image = ''
  dishForm.description = ''
  dishForm.status = 1
  dishForm.isFeatured = 0
  dialogVisible.value = true
}

const openEditDialog = (row: any) => {
  isEdit.value = true
  dishForm.id = row.id
  dishForm.name = row.name
  dishForm.categoryId = row.categoryId
  dishForm.price = row.price
  dishForm.originalPrice = row.originalPrice
  dishForm.image = row.image || ''
  dishForm.description = row.description || ''
  dishForm.status = row.status
  dishForm.isFeatured = row.isFeatured
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value && dishForm.id) {
          const res = await dishApi.update(dishForm.id, dishForm)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchDishes()
          }
        } else {
          const res = await dishApi.create(dishForm)
          if (res.code === 200) {
            ElMessage.success('添加成功')
            dialogVisible.value = false
            fetchDishes()
          }
        }
      } catch (error) {
        console.error('操作失败:', error)
      } finally {
        submitting.value = false
      }
    }
  })
}

const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm('确定要删除该菜品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await dishApi.delete(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchDishes()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const toggleFeatured = async (row: any) => {
  try {
    const res = await dishApi.toggleFeatured(row.id)
    if (res.code === 200) {
      ElMessage.success(res.message)
      fetchDishes()
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const cleanUnpopularDishes = async () => {
  try {
    await ElMessageBox.confirm('确定要清理所有评分低于4.0或销量为0的菜品吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定清理',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await dishApi.cleanUnpopular()
    if (res.code === 200) {
      ElMessage.success('清理成功')
      fetchDishes()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清理失败:', error)
    }
  }
}

onMounted(() => {
  fetchCategories()
  fetchDishes()
})
</script>

<style lang="scss" scoped>
.admin-dishes-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;

    h1 {
      font-size: 24px;
      color: #303133;
      margin: 0;
    }
  }

  .filter-card {
    margin-bottom: 20px;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
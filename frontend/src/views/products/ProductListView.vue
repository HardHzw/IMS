<template>
  <div class="page-container" ref="containerRef">
    <div class="page-header">
      <h2>商品列表</h2>
      <el-button type="primary" @click="handleCreate" v-ripple>
        <el-icon><Plus /></el-icon> 新增商品
      </el-button>
    </div>

    <!-- Search -->
    <el-card>
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键字">
          <el-input v-model="searchForm.keyword" placeholder="商品编码/名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData" v-ripple>搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Table -->
    <el-card class="page-card">
      <el-table v-liquid-row :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="productCode" label="商品编码" width="140" />
        <el-table-column prop="name" label="商品名称" min-width="160" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="brandName" label="品牌" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="minStock" label="库存下限" width="100" />
        <el-table-column prop="maxStock" label="库存上限" width="100" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="$router.push(`/products/${row.id}`)">详情</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @change="fetchData"
        class="table-pagination"
      />
    </el-card>

    <!-- Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="640px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="productCode">
              <el-input v-model="form.productCode" placeholder="请输入商品编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width: 100%">
                <el-option
                  v-for="cat in categoryOptions"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brandId">
              <el-select v-model="form.brandId" placeholder="请选择品牌" clearable style="width: 100%">
                <el-option
                  v-for="b in brandOptions"
                  :key="b.id"
                  :label="b.name"
                  :value="b.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="例如：个、箱、kg" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="库存下限" prop="minStock">
              <el-input-number v-model="form.minStock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="6">
            <el-form-item label="库存上限" prop="maxStock">
              <el-input-number v-model="form.maxStock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="规格">
          <el-input v-model="form.specs" type="textarea" :rows="2" placeholder="请输入规格描述" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitting" v-ripple>保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { productApi, categoryApi, brandApi, type Product, type Category, type Brand } from '@/api/products'
import { showConfirm } from '@/components/common/ConfirmDialog'
import gsap from 'gsap'

const containerRef = ref<HTMLElement>()
const tableData = ref<Product[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增商品')
const submitting = ref(false)
const isEdit = ref(false)
const editId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const categoryOptions = ref<Category[]>([])
const brandOptions = ref<Brand[]>([])

const searchForm = reactive({
  keyword: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const defaultForm = (): Product => ({
  productCode: '',
  name: '',
  categoryId: undefined as unknown as number,
  brandId: undefined as unknown as number,
  unit: '',
  specs: '',
  description: '',
  minStock: 0,
  maxStock: 0
})

const form = reactive<Product>(defaultForm())

const rules: FormRules = {
  productCode: [{ required: true, message: '请输入商品编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change', type: 'number' }],
  brandId: [{ required: true, message: '请选择品牌', trigger: 'change', type: 'number' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

async function fetchData() {
  loading.value = true
  try {
    const res = await productApi.list({
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword || undefined
    })
    const innerData = res.data.data as { records?: Product[]; total?: number }
    if (innerData) {
      tableData.value = innerData.records ?? (innerData as unknown as Product[])
      pagination.total = innerData.total ?? 0
    }
  } catch (e) {
    console.error('Failed to fetch products:', e)
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.keyword = ''
  pagination.page = 1
  fetchData()
}

async function fetchOptions() {
  try {
    const [catRes, brandRes] = await Promise.all([
      categoryApi.list(),
      brandApi.list({})
    ])
    const catInner = catRes.data.data as { records?: Category[] } | Category[]
    categoryOptions.value = (catInner as { records?: Category[] })?.records ?? (catInner as Category[]) ?? []
    const brandInner = brandRes.data.data as { records?: Brand[] } | Brand[]
    brandOptions.value = (brandInner as { records?: Brand[] })?.records ?? (brandInner as Brand[]) ?? []
  } catch (e) {
    console.error('Failed to fetch options:', e)
  }
}

function handleCreate() {
  isEdit.value = false
  editId.value = null
  dialogTitle.value = '新增商品'
  Object.assign(form, defaultForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row: Product) {
  isEdit.value = true
  editId.value = row.id ?? null
  dialogTitle.value = '编辑商品'
  formRef.value?.resetFields()
  Object.assign(form, {
    productCode: row.productCode,
    name: row.name,
    categoryId: row.categoryId,
    brandId: row.brandId,
    unit: row.unit,
    specs: row.specs ?? '',
    description: row.description ?? '',
    minStock: row.minStock,
    maxStock: row.maxStock
  })
  dialogVisible.value = true
}

async function submitForm() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    if (isEdit.value && editId.value) {
      await productApi.update(editId.value, { ...form })
      ElMessage.success('更新成功')
    } else {
      await productApi.create({ ...form })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error('Failed to submit product form:', e)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(row: Product) {
  try {
    await showConfirm(`确定要删除商品 "${row.name}" 吗？`, '删除确认')
  } catch {
    return
  }
  try {
    await productApi.delete(row.id!)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    console.error('Failed to delete product:', e)
  }
}

onMounted(() => {
  fetchData()
  fetchOptions()

  // GSAP staggered card entrance
  if (containerRef.value) {
    const cards = containerRef.value.querySelectorAll('.el-card')
    gsap.fromTo(cards,
      { opacity: 0, y: 20 },
      { opacity: 1, y: 0, duration: 0.4, stagger: 0.1, ease: 'power2.out', delay: 0.25 },
    )
  }
})
</script>

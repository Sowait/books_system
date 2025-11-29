<template>
  <div class="category-selector">
    <el-cascader
      v-model="selectedCategory"
      :options="categoryOptions"
      :props="cascaderProps"
      placeholder="请选择分类"
      clearable
      @change="handleCategoryChange"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getCategoryTree } from '@/api/category'

const props = defineProps({
  modelValue: {
    type: [Number, Array],
    default: null
  },
  placeholder: {
    type: String,
    default: '请选择分类'
  },
  clearable: {
    type: Boolean,
    default: true
  },
  multiple: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const categoryOptions = ref([])
const selectedCategory = ref(props.modelValue)

const cascaderProps = {
  value: 'id',
  label: 'name',
  children: 'children',
  checkStrictly: !props.multiple,
  multiple: props.multiple
}

// 获取分类数据
const fetchCategories = async () => {
  try {
    const response = await getCategoryTree()
    if (response.code === 200) {
      categoryOptions.value = response.data
    }
  } catch (error) {
    console.error('获取分类数据失败:', error)
  }
}

// 处理分类选择变化
const handleCategoryChange = (value) => {
  emit('update:modelValue', value)
  emit('change', value)
}

// 监听props变化
watch(() => props.modelValue, (newValue) => {
  selectedCategory.value = newValue
})

onMounted(() => {
  fetchCategories()
})
</script>

<style scoped>
.category-selector {
  width: 100%;
}
</style>
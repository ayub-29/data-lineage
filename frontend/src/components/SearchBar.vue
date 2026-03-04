<template>
  <div class="position-relative">
    <div class="input-group">
      <span class="input-group-text bg-white border-end-0">
        <!-- SVG Search Icon -->
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" class="bi bi-search text-muted" viewBox="0 0 16 16">
          <path d="M11.742 10.344a6.5 6.5 0 1 0-1.397 1.398h-.001c.03.04.062.078.098.115l3.85 3.85a1 1 0 0 0 1.415-1.414l-3.85-3.85a1.007 1.007 0 0 0-.115-.1zM12 6.5a5.5 5.5 0 1 1-11 0 5.5 5.5 0 0 1 11 0z"/>
        </svg>
      </span>
      <input 
        type="text" 
        class="form-control border-start-0 ps-0" 
        v-model="searchQuery" 
        @input="debouncedSearch"
        placeholder="Search for a column or table..."
      />
    </div>
    
    <div v-if="loading" class="position-absolute w-100 bg-white border rounded shadow-sm mt-1 p-2 text-center" style="z-index: 1000;">
      <div class="spinner-border spinner-border-sm text-primary" role="status">
        <span class="visually-hidden">Loading...</span>
      </div>
    </div>

    <ul v-else-if="results.length > 0 && searchQuery.length > 0" class="list-group position-absolute w-100 shadow-sm mt-1" style="z-index: 1000; max-height: 300px; overflow-y: auto;">
      <li 
        v-for="node in results" 
        :key="node.id" 
        class="list-group-item list-group-item-action cursor-pointer"
        @click="selectResult(node)"
      >
        <div class="d-flex justify-content-between align-items-center">
          <div>
            <div class="fw-bold text-primary">{{ node.fieldName }}</div>
            <div class="small text-muted">{{ node.resourceType }} &bull; {{ node.resourceName }}</div>
          </div>
          <span class="badge bg-info text-dark" v-if="node.malcode">{{ node.malcode }}</span>
        </div>
      </li>
    </ul>

    <div v-else-if="!loading && searchQuery.length > 2 && results.length === 0" class="position-absolute w-100 bg-white border rounded shadow-sm mt-1 p-2 text-center text-muted" style="z-index: 1000;">
      No columns found.
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const emit = defineProps(['onSelect'])
const actualEmit = defineEmits(['selectNode'])

const searchQuery = ref('')
const results = ref([])
const loading = ref(false)
const debounceTimeout = ref(null)

const searchColumns = async () => {
  if (searchQuery.value.length < 2) {
    results.value = []
    return
  }
  
  loading.value = true
  try {
    const response = await fetch(`http://localhost:8080/api/search?q=${encodeURIComponent(searchQuery.value)}`)
    if (response.ok) {
      results.value = await response.json()
    }
  } catch (error) {
    console.error("Search failed", error)
  } finally {
    loading.value = false
  }
}

const debouncedSearch = () => {
  clearTimeout(debounceTimeout.value)
  debounceTimeout.value = setTimeout(searchColumns, 300)
}

const selectResult = (node) => {
  actualEmit('selectNode', node)
  searchQuery.value = '' // Clear dropdown after selection
  results.value = []
}
</script>

<style scoped>
.cursor-pointer {
  cursor: pointer;
}
</style>

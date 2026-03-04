<template>
  <div class="container-fluid py-4 min-vh-100 bg-light">
    <!-- Header -->
    <header class="mb-4 d-flex justify-content-between align-items-center">
      <div>
        <h1 class="h3 mb-0 text-primary fw-bold">Data Lineage Explorer</h1>
        <p class="text-muted mb-0">Discover column relationships across your systems.</p>
      </div>
    </header>

    <!-- Main Content Grid -->
    <div class="card shadow-sm border-0 mb-4 flex-grow-1 d-flex flex-column">
      <div class="card-body d-flex flex-column h-100">
        <div class="row mb-4">
          <div class="col-md-6 mx-auto">
            <h5 class="card-title text-center mb-3">Search Root Source Column</h5>
            <SearchBar @selectNode="handleSelectedNode" />
          </div>
        </div>

        <div v-if="selectedNode" class="alert alert-info py-2 d-flex justify-content-between align-items-center mb-0 border-bottom-0 rounded-bottom-0">
          <div>
            <strong>Analyzing Lineage for:</strong> {{ selectedNode.fieldName }} ({{ selectedNode.resourceType }} - {{ selectedNode.resourceName }})
          </div>
          <div class="btn-group btn-group-sm" role="group" aria-label="Lineage Direction">
            <input type="radio" class="btn-check" name="btnradio" id="btn-upstream" autocomplete="off" value="upstream" v-model="lineageMode">
            <label class="btn btn-outline-primary" for="btn-upstream">Upstream</label>

            <input type="radio" class="btn-check" name="btnradio" id="btn-both" autocomplete="off" value="both" v-model="lineageMode">
            <label class="btn btn-outline-primary" for="btn-both">Both</label>

            <input type="radio" class="btn-check" name="btnradio" id="btn-downstream" autocomplete="off" value="downstream" v-model="lineageMode">
            <label class="btn btn-outline-primary" for="btn-downstream">Downstream</label>
          </div>
        </div>

        <div v-if="loadingGraph" class="text-center py-5">
          <div class="spinner-border text-primary text-center" style="width: 3rem; height: 3rem;" role="status"></div>
          <p class="mt-2 text-muted">Fetching lineage graph...</p>
        </div>

        <!-- Graph & Details Rendering Container -->
        <div v-else-if="graphNodes.length > 0" class="flex-grow-1 row m-0" style="min-height: 500px">
          
          <!-- Graph Area -->
          <div class="col-md-9 p-0 border-end">
            <LineageGraph 
              :nodes="graphNodes" 
              :edges="graphEdges" 
              @element-selected="handleElementSelected"
            />
          </div>

          <!-- Details Panel Side Menu -->
          <div class="col-md-3 bg-light p-3 border-start overflow-auto" style="height: 600px;">
            <h5 class="border-bottom pb-2 mb-3">Lineage Details</h5>
            
            <div v-if="!activeElement" class="text-muted text-center pt-5">
              Select a node or edge to view properties.
            </div>
            
            <div v-else>
              <div v-if="activeElement.type === 'node'">
                <h6 class="text-primary fw-bold mb-3">Lineage Node Overview</h6>
                <div class="mb-2"><strong>Field:</strong> <span class="fw-bold">{{ activeElement.data.fieldName }}</span></div>
                <div class="mb-2"><strong>Resource:</strong> {{ activeElement.data.resourceName }} <span class="badge bg-secondary ms-1">{{ activeElement.data.resourceType }}</span></div>
                <div class="mb-3" v-if="activeElement.data.malcode"><strong>Owner:</strong> <span class="badge bg-info text-dark">{{ activeElement.data.malcode }}</span></div>

                <hr/>

                <h6 class="text-secondary fw-bold mb-2">Sources (Incoming)</h6>
                <div v-if="incomingEdges.length === 0" class="text-muted small mb-3">No upstream sources found in current view.</div>
                <div v-else class="list-group list-group-flush mb-3">
                  <div v-for="edge in incomingEdges" :key="edge.id" class="list-group-item px-0 border-0 mb-1 pb-2 border-bottom">
                    <div class="fw-bold small text-dark"><span class="text-success">&darr;</span> From: {{ getNode(edge.source)?.data.fieldName }} <span class="text-muted fw-normal">({{ getNode(edge.source)?.data.resourceName }})</span></div>
                    <div class="p-2 border rounded bg-light border-secondary mt-2 shadow-sm"><pre style="white-space: pre-wrap; margin:0; font-size: 0.8em;" class="text-dark">{{ edge.label }}</pre></div>
                  </div>
                </div>

                <h6 class="text-secondary fw-bold mb-2">Targets (Outgoing)</h6>
                <div v-if="outgoingEdges.length === 0" class="text-muted small">No downstream targets found in current view.</div>
                <div v-else class="list-group list-group-flush">
                  <div v-for="edge in outgoingEdges" :key="edge.id" class="list-group-item px-0 border-0 mb-1 pb-2 border-bottom">
                    <div class="fw-bold small text-dark"><span class="text-primary">&rarr;</span> To: {{ getNode(edge.target)?.data.fieldName }} <span class="text-muted fw-normal">({{ getNode(edge.target)?.data.resourceName }})</span></div>
                    <div class="p-2 border rounded bg-light border-secondary mt-2 shadow-sm"><pre style="white-space: pre-wrap; margin:0; font-size: 0.8em;" class="text-dark">{{ edge.label }}</pre></div>
                  </div>
                </div>
              </div>
            </div>

          </div>
        </div>
        
        <!-- Empty State -->
        <div v-else class="text-center py-5 bg-white border rounded flex-grow-1 d-flex flex-column justify-content-center align-items-center" style="min-height: 500px">
          <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" fill="currentColor" class="bi bi-diagram-3 text-muted mb-3" viewBox="0 0 16 16">
            <path fill-rule="evenodd" d="M6 3.5A1.5 1.5 0 0 1 7.5 2h1A1.5 1.5 0 0 1 10 3.5v1A1.5 1.5 0 0 1 8.5 6v1H14a.5.5 0 0 1 .5.5v1a.5.5 0 0 1-1 0V8h-5v.5a.5.5 0 0 1-1 0V8h-5v.5a.5.5 0 0 1-1 0v-1A.5.5 0 0 1 2 7h5.5V6A1.5 1.5 0 0 1 6 4.5zM8.5 5a.5.5 0 0 0 .5-.5v-1a.5.5 0 0 0-.5-.5h-1a.5.5 0 0 0-.5.5v1a.5.5 0 0 0 .5.5zM0 11.5A1.5 1.5 0 0 1 1.5 10h1A1.5 1.5 0 0 1 4 11.5v1A1.5 1.5 0 0 1 2.5 14h-1A1.5 1.5 0 0 1 0 12.5zm1.5-.5a.5.5 0 0 0-.5.5v1a.5.5 0 0 0 .5.5h1a.5.5 0 0 0 .5-.5v-1a.5.5 0 0 0-.5-.5zm4.5.5A1.5 1.5 0 0 1 7.5 10h1a1.5 1.5 0 0 1 1.5 1.5v1A1.5 1.5 0 0 1 8.5 14h-1A1.5 1.5 0 0 1 6 12.5zm1.5-.5a.5.5 0 0 0-.5.5v1a.5.5 0 0 0 .5.5h1a.5.5 0 0 0 .5-.5v-1a.5.5 0 0 0-.5-.5zm4.5.5a1.5 1.5 0 0 1 1.5-1.5h1a1.5 1.5 0 0 1 1.5 1.5v1a1.5 1.5 0 0 1-1.5 1.5h-1a1.5 1.5 0 0 1-1.5-1.5z"/>
          </svg>
          <h5 class="text-muted">No Lineage Selected</h5>
          <p class="text-muted mb-0">Use the search bar above to select a root column and map its lineage forward.</p>
        </div>

      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import SearchBar from './components/SearchBar.vue'
import LineageGraph from './components/LineageGraph.vue'

const selectedNode = ref(null)
const lineageMode = ref('both')

const graphNodes = ref([])
const graphEdges = ref([])
const loadingGraph = ref(false)

const activeElement = ref(null)

const fetchGraphData = async () => {
  if (!selectedNode.value) return
  
  loadingGraph.value = true
  activeElement.value = null // reset selection
  
  try {
    const response = await fetch(`http://localhost:8080/api/lineage?columnId=${encodeURIComponent(selectedNode.value.id)}&direction=${lineageMode.value}`)
    if (response.ok) {
      const data = await response.json()
      graphNodes.value = data.nodes
      graphEdges.value = data.edges
    }
  } catch (error) {
    console.error("Failed to fetch graph lineage", error)
  } finally {
    loadingGraph.value = false
  }
}

const handleSelectedNode = (node) => {
  selectedNode.value = node
  fetchGraphData()
}

watch(lineageMode, () => {
  fetchGraphData()
})

const handleElementSelected = (payload) => {
  activeElement.value = payload
}

const incomingEdges = computed(() => {
  if (!activeElement.value || activeElement.value.type !== 'node') return []
  return graphEdges.value.filter(e => e.target === activeElement.value.id)
})

const outgoingEdges = computed(() => {
  if (!activeElement.value || activeElement.value.type !== 'node') return []
  return graphEdges.value.filter(e => e.source === activeElement.value.id)
})

const getNode = (id) => {
  return graphNodes.value.find(n => n.id === id)
}
</script>

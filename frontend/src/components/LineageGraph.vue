<template>
  <div class="lineage-graph-container border rounded shadow-sm bg-white overflow-hidden">
    <VueFlow
      :nodes="graphNodes"
      :edges="graphEdges"
      class="vue-flow-basic-example"
      style="width: 100%; height: 600px;"
      :default-zoom="1"
      :min-zoom="0.2"
      :max-zoom="4"
      fit-view-on-init
      @pane-ready="onPaneReady"
      @node-click="onNodeClick"
    >
      <Background pattern-color="#aaa" gap="16" />
      <Controls />
      
      <!-- Custom Node Template -->
      <template #node-custom="props">
        <div class="custom-node p-2 rounded border border-secondary bg-light text-center shadow-sm">
          <Handle type="target" :position="Position.Left" style="background: #555;" />
          <div class="fw-bold fs-6 text-primary">{{ props.data.fieldName }}</div>
          <div class="small text-muted border-top mt-1 pt-1">
            <div class="badge bg-info text-dark mb-1" v-if="props.data.malcode">{{ props.data.malcode }}</div><br/>
            <span class="badge bg-secondary mb-1">{{ props.data.resourceType }}</span><br/>
            {{ props.data.resourceName }}
          </div>
          <Handle type="source" :position="Position.Right" style="background: #555;" />
        </div>
      </template>

      <template #edge-custom="edgeProps">
        <BezierEdge v-bind="edgeProps" />
      </template>
    </VueFlow>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { VueFlow, useVueFlow, EdgeLabelRenderer, BezierEdge, Handle, Position } from '@vue-flow/core'
import { Background } from '@vue-flow/background'
import { Controls } from '@vue-flow/controls'
import dagre from 'dagre'

const emit = defineEmits(['element-selected'])

const props = defineProps({
  nodes: {
    type: Array,
    default: () => []
  },
  edges: {
    type: Array,
    default: () => []
  }
})

const graphNodes = ref([])
const graphEdges = ref([])

const { fitView } = useVueFlow()

const layoutGraph = (nodes, edges) => {
  if (!nodes || nodes.length === 0) return { layoutedNodes: [], layoutedEdges: [] }

  const dagreGraph = new dagre.graphlib.Graph()
  dagreGraph.setDefaultEdgeLabel(() => ({}))

  // Set sideways tree orientation (Left-to-Right layout)
  dagreGraph.setGraph({ rankdir: 'LR', align: 'UL', ranksep: 200, nodesep: 100 })

  // Define nodes size to allow proper spacing
  nodes.forEach((node) => {
    dagreGraph.setNode(node.id, { width: 150, height: 100 })
  })

  // Define edges
  edges.forEach((edge) => {
    dagreGraph.setEdge(edge.source, edge.target)
  })

  // Run layout
  dagre.layout(dagreGraph)

  // Assign calculated positions back to nodes
  const layoutedNodes = nodes.map((node) => {
    const nodeWithPosition = dagreGraph.node(node.id)
    return {
      ...node,
      type: 'custom',
      position: {
        x: nodeWithPosition.x - 75, // Adjust for center (width / 2)
        y: nodeWithPosition.y - 50, // Adjust for center (height / 2)
      },
    }
  })

  // Format edges
  const layoutedEdges = edges.map(edge => {
    const { label, ...restEdge } = edge // strictly remove label so VueFlow won't draw native text blobs
    return {
      ...restEdge,
      type: 'custom',
      animated: true,
      style: { stroke: '#10b981', strokeWidth: 2 }
    }
  })

  return { layoutedNodes, layoutedEdges }
}

watch(() => props.nodes, (newNodes) => {
  if (newNodes && newNodes.length > 0) {
    const { layoutedNodes, layoutedEdges } = layoutGraph(newNodes, props.edges)
    graphNodes.value = layoutedNodes
    graphEdges.value = layoutedEdges
    setTimeout(() => fitView({ padding: 0.2 }), 200)
  }
}, { deep: true, immediate: true })

const onPaneReady = (instance) => {
  instance.fitView({ padding: 0.2 })
}

const onNodeClick = (event) => {
  if (event.node) {
    emit('element-selected', { type: 'node', id: event.node.id, data: event.node.data || {} })
  }
}
</script>

<style>
.lineage-graph-container {
  height: 600px;
  min-height: 600px;
  width: 100%;
}

.custom-node {
  min-width: 150px;
  background-color: white;
  transition: all 0.2s ease-in-out;
}

.custom-node:hover {
  border-color: #0d6efd !important;
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important;
  cursor: pointer;
}
</style>

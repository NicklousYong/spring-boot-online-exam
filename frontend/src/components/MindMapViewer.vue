<template>
  <div class="mindmap-wrapper">
    <div class="mindmap-toolbar">
      <a-button-group>
        <a-button icon="zoom-in" @click="zoomIn">放大</a-button>
        <a-button icon="zoom-out" @click="zoomOut">缩小</a-button>
        <a-button icon="reload" @click="resetZoom">重置</a-button>
      </a-button-group>
      <a-button icon="export" @click="exportImage" style="margin-left: 8px">导出图片</a-button>
    </div>
    <div class="mindmap-container" ref="container">
      <svg
        :width="svgWidth"
        :height="svgHeight"
        :viewBox="`${viewBox.x} ${viewBox.y} ${viewBox.width} ${viewBox.height}`"
        class="mindmap-svg"
      >
        <g class="mindmap-links">
          <path
            v-for="(link, index) in links"
            :key="'link-' + index"
            :d="link.path"
            class="mindmap-link"
          />
        </g>
        <g class="mindmap-nodes">
          <g
            v-for="node in nodes"
            :key="node.id"
            :transform="`translate(${node.x}, ${node.y})`"
            class="mindmap-node"
            @click="toggleNode(node)"
          >
            <rect
              :width="node.width"
              :height="node.height"
              :x="-node.width / 2"
              :y="-node.height / 2"
              :rx="6"
              :ry="6"
              :class="['node-rect', node.type || 'default']"
            />
            <text
              class="node-text"
              :y="5"
              text-anchor="middle"
            >{{ node.label }}</text>
            <circle
              v-if="node.children && node.children.length > 0"
              :cx="node.width / 2"
              :cy="0"
              :r="8"
              class="toggle-btn"
            />
            <text
              v-if="node.children && node.children.length > 0"
              :x="node.width / 2"
              :y="4"
              class="toggle-text"
              text-anchor="middle"
            >{{ node.collapsed ? '+' : '-' }}</text>
          </g>
        </g>
      </svg>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MindMapViewer',
  props: {
    data: {
      type: Object,
      default: () => null
    }
  },
  data () {
    return {
      svgWidth: 1200,
      svgHeight: 800,
      viewBox: { x: 0, y: 0, width: 1200, height: 800 },
      scale: 1,
      nodes: [],
      links: [],
      nodeMap: new Map(),
      collapsedNodes: new Set()
    }
  },
  watch: {
    data: {
      immediate: true,
      handler (val) {
        if (val) {
          this.renderMindMap()
        }
      }
    }
  },
  methods: {
    renderMindMap () {
      if (!this.data) return
      this.nodeMap.clear()
      this.nodes = []
      this.links = []

      const root = this.buildTree(this.data)
      this.layoutTree(root, 0)
      this.drawLinks(root)
      this.centerView()
    },

    buildTree (data, parent = null, depth = 0) {
      const node = {
        id: data.id || Math.random().toString(36).substr(2, 9),
        label: data.label || data.name || '未命名',
        type: data.type || (depth === 0 ? 'root' : 'default'),
        x: 0,
        y: 0,
        width: this.getTextWidth(data.label || data.name || '未命名') + 40,
        height: 40,
        depth: depth,
        parent: parent,
        children: [],
        collapsed: this.collapsedNodes.has(data.id)
      }

      this.nodeMap.set(node.id, node)

      if (data.children && !node.collapsed) {
        node.children = data.children.map(child => this.buildTree(child, node, depth + 1))
      }

      return node
    },

    layoutTree (node, startY) {
      const levelWidth = 200
      const nodeHeight = 60

      node.x = 100 + node.depth * levelWidth

      if (!node.children || node.children.length === 0) {
        node.y = startY + nodeHeight / 2
        return node.y
      }

      let childY = startY
      node.children.forEach(child => {
        const childBottom = this.layoutTree(child, childY)
        childY = childBottom + nodeHeight
      })

      const firstChild = node.children[0]
      const lastChild = node.children[node.children.length - 1]
      node.y = (firstChild.y + lastChild.y) / 2

      return childY
    },

    drawLinks (node) {
      this.nodes.push(node)

      if (node.children) {
        node.children.forEach(child => {
          this.links.push({
            path: this.getLinkPath(node, child)
          })
          this.drawLinks(child)
        })
      }
    },

    getLinkPath (parent, child) {
      const startX = parent.x + parent.width / 2
      const startY = parent.y
      const endX = child.x - child.width / 2
      const endY = child.y
      const midX = (startX + endX) / 2

      return `M ${startX} ${startY} C ${midX} ${startY}, ${midX} ${endY}, ${endX} ${endY}`
    },

    getTextWidth (text) {
      const canvas = document.createElement('canvas')
      const context = canvas.getContext('2d')
      context.font = '14px sans-serif'
      return context.measureText(text).width
    },

    toggleNode (node) {
      if (node.children && node.children.length > 0) {
        if (this.collapsedNodes.has(node.id)) {
          this.collapsedNodes.delete(node.id)
        } else {
          this.collapsedNodes.add(node.id)
        }
        this.renderMindMap()
      }
    },

    centerView () {
      if (this.nodes.length === 0) return

      const minX = Math.min(...this.nodes.map(n => n.x - n.width / 2))
      const maxX = Math.max(...this.nodes.map(n => n.x + n.width / 2))
      const minY = Math.min(...this.nodes.map(n => n.y - n.height / 2))
      const maxY = Math.max(...this.nodes.map(n => n.y + n.height / 2))

      const padding = 100
      this.viewBox = {
        x: minX - padding,
        y: minY - padding,
        width: maxX - minX + padding * 2,
        height: maxY - minY + padding * 2
      }
    },

    zoomIn () {
      this.scale *= 1.2
      this.applyZoom()
    },

    zoomOut () {
      this.scale /= 1.2
      this.applyZoom()
    },

    resetZoom () {
      this.scale = 1
      this.centerView()
    },

    applyZoom () {
      const centerX = this.viewBox.x + this.viewBox.width / 2
      const centerY = this.viewBox.y + this.viewBox.height / 2
      const newWidth = this.svgWidth / this.scale
      const newHeight = this.svgHeight / this.scale

      this.viewBox = {
        x: centerX - newWidth / 2,
        y: centerY - newHeight / 2,
        width: newWidth,
        height: newHeight
      }
    },

    exportImage () {
      const svg = this.$refs.container.querySelector('svg')
      const svgData = new XMLSerializer().serializeToString(svg)
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      const img = new Image()

      canvas.width = this.svgWidth * 2
      canvas.height = this.svgHeight * 2

      img.onload = () => {
        ctx.fillStyle = 'white'
        ctx.fillRect(0, 0, canvas.width, canvas.height)
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height)

        const link = document.createElement('a')
        link.download = 'mindmap.png'
        link.href = canvas.toDataURL('image/png')
        link.click()
      }

      img.src = 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svgData)))
    }
  }
}
</script>

<style lang="less" scoped>
.mindmap-wrapper {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.mindmap-toolbar {
  padding: 12px 16px;
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
}

.mindmap-container {
  flex: 1;
  overflow: auto;
  background: #f5f5f5;
}

.mindmap-svg {
  display: block;
  margin: 0 auto;
}

.mindmap-link {
  fill: none;
  stroke: #999;
  stroke-width: 1.5;
}

.mindmap-node {
  cursor: pointer;

  .node-rect {
    fill: white;
    stroke: #1890ff;
    stroke-width: 2;
    transition: all 0.3s;

    &.root {
      fill: #1890ff;
      stroke: #096dd9;
    }

    &.branch {
      fill: #52c41a;
      stroke: #389e0d;
    }

    &.leaf {
      fill: #fff2f0;
      stroke: #ff4d4f;
    }
  }

  &:hover .node-rect {
    filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.15));
  }

  .node-text {
    font-size: 14px;
    fill: #333;
    pointer-events: none;

    .root & {
      fill: white;
      font-weight: 600;
    }
  }

  .toggle-btn {
    fill: white;
    stroke: #1890ff;
    stroke-width: 1.5;
  }

  .toggle-text {
    font-size: 12px;
    fill: #1890ff;
    pointer-events: none;
  }
}
</style>

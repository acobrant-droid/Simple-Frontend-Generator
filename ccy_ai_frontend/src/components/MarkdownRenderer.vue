<template>
  <div class="markdown-content" v-html="renderedMarkdown"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import MarkdownIt from 'markdown-it'

interface Props {
  content: string
}

const props = defineProps<Props>()

// 配置 markdown-it 实例
const md: MarkdownIt = new MarkdownIt({
  html: true,
  linkify: true,
  typographer: true,
})

// 计算渲染后的 Markdown
const renderedMarkdown = computed(() => {
  return md.render(props.content)
})
</script>

<style scoped>
.markdown-content {
  line-height: 1.6;
  color: var(--diroy-text);
  word-wrap: break-word;
  font-size: 13px;
}

.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3),
.markdown-content :deep(h4),
.markdown-content :deep(h5),
.markdown-content :deep(h6) {
  margin: 1.2em 0 0.5em 0;
  font-weight: 600;
  line-height: 1.25;
  color: var(--diroy-cyan);
}

.markdown-content :deep(h1) {
  font-size: 1.4em;
  border-bottom: 1px solid var(--diroy-border);
  padding-bottom: 0.3em;
}

.markdown-content :deep(h2) {
  font-size: 1.2em;
  border-bottom: 1px solid var(--diroy-border);
  padding-bottom: 0.3em;
}

.markdown-content :deep(h3) {
  font-size: 1.05em;
}

.markdown-content :deep(p) {
  margin: 0.8em 0;
}

.markdown-content :deep(ul),
.markdown-content :deep(ol) {
  margin: 0.8em 0;
  padding-left: 1.5em;
}

.markdown-content :deep(li) {
  margin: 0.3em 0;
}

.markdown-content :deep(blockquote) {
  margin: 1em 0;
  padding: 0.5em 1em;
  border-left: 3px solid rgba(0, 229, 255, 0.3);
  background: rgba(0, 229, 255, 0.05);
  color: var(--diroy-text-dim);
}

.markdown-content :deep(code) {
  background: rgba(0, 229, 255, 0.08);
  padding: 0.2em 0.4em;
  font-family: var(--diroy-font-mono);
  font-size: 0.88em;
  color: var(--diroy-cyan);
}

.markdown-content :deep(pre) {
  background: rgba(0, 0, 0, 0.4) !important;
  border: 1px solid var(--diroy-border);
  padding: 1em;
  overflow-x: auto;
  margin: 1em 0;
}

.markdown-content :deep(pre code) {
  background: transparent;
  padding: 0;
  font-size: 0.88em;
  line-height: 1.5;
}

.markdown-content :deep(table) {
  border-collapse: collapse;
  margin: 1em 0;
  width: 100%;
}

.markdown-content :deep(table th),
.markdown-content :deep(table td) {
  border: 1px solid var(--diroy-border);
  padding: 0.5em 0.8em;
  text-align: left;
}

.markdown-content :deep(table th) {
  background: rgba(0, 229, 255, 0.08);
  font-weight: 600;
  color: var(--diroy-cyan);
}

.markdown-content :deep(table tr:nth-child(even)) {
  background: rgba(0, 229, 255, 0.03);
}

.markdown-content :deep(a) {
  color: var(--diroy-cyan);
  text-decoration: none;
}

.markdown-content :deep(a:hover) {
  text-decoration: underline;
}

.markdown-content :deep(img) {
  max-width: 100%;
  height: auto;
  margin: 0.5em 0;
}

.markdown-content :deep(hr) {
  border: none;
  border-top: 1px solid var(--diroy-border);
  margin: 1.5em 0;
}
</style>

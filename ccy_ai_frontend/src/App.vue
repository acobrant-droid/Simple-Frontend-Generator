<script setup lang="ts">
import { theme as antTheme } from 'ant-design-vue'
import BasicLayout from '@/layouts/BasicLayout.vue'
import TerminalLoader from '@/components/TerminalLoader.vue'
import ParticleBackground from '@/components/ParticleBackground.vue'

const themeConfig = {
  algorithm: antTheme.darkAlgorithm,
  token: {
    colorPrimary: '#00e5ff',
    colorSuccess: '#00ff88',
    colorWarning: '#ffcc00',
    colorError: '#ff3377',
    colorInfo: '#b366ff',
    colorBgBase: '#0a1020',
    colorBgContainer: 'rgba(10, 20, 40, 0.7)',
    colorBgElevated: '#0e1a30',
    colorBgLayout: '#060b14',
    colorBorderSecondary: 'rgba(0, 229, 255, 0.1)',
    colorText: '#e0e6f0',
    colorTextSecondary: '#6b7b94',
    borderRadius: 2,
    borderRadiusLG: 4,
    fontFamily: "'Fira Sans', system-ui, sans-serif",
    fontSize: 14,
    controlHeight: 36,
    lineHeight: 1.6,
  },
}
</script>

<template>
  <ParticleBackground />
  <a-config-provider :theme="themeConfig">
    <TerminalLoader />
    <BasicLayout />
  </a-config-provider>
</template>

<style>
* {
  box-sizing: border-box;
}
</style>

<template>
  <canvas ref="canvasRef" class="particle-canvas"></canvas>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const canvasRef = ref<HTMLCanvasElement>()

const PARTICLE_COUNT = 100
const CONNECT_DIST = 120
const MOUSE_RADIUS = 150
const PARTICLE_SPEED = 0.3

interface Particle {
  x: number
  y: number
  vx: number
  vy: number
  r: number
}

let particles: Particle[] = []
let mouseX = -9999
let mouseY = -9999
let animId = 0
let prefersReduced = false

onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return

  prefersReduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  if (prefersReduced) return

  const ctx = canvas.getContext('2d')
  if (!ctx) return

  const resize = () => {
    canvas.width = window.innerWidth
    canvas.height = window.innerHeight
  }
  resize()
  window.addEventListener('resize', resize)

  const initParticles = () => {
    particles = []
    for (let i = 0; i < PARTICLE_COUNT; i++) {
      particles.push({
        x: Math.random() * canvas.width,
        y: Math.random() * canvas.height,
        vx: (Math.random() - 0.5) * PARTICLE_SPEED,
        vy: (Math.random() - 0.5) * PARTICLE_SPEED,
        r: Math.random() * 1.5 + 0.5,
      })
    }
  }
  initParticles()

  const onMouse = (e: MouseEvent) => {
    mouseX = e.clientX
    mouseY = e.clientY
  }
  const onMouseLeave = () => {
    mouseX = -9999
    mouseY = -9999
  }
  window.addEventListener('mousemove', onMouse)
  window.addEventListener('mouseleave', onMouseLeave)

  const draw = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    particles.forEach((p) => {
      p.x += p.vx
      p.y += p.vy

      if (p.x < 0) p.x = canvas.width
      if (p.x > canvas.width) p.x = 0
      if (p.y < 0) p.y = canvas.height
      if (p.y > canvas.height) p.y = 0

      const dxm = mouseX - p.x
      const dym = mouseY - p.y
      const distM = Math.sqrt(dxm * dxm + dym * dym)
      if (distM < MOUSE_RADIUS) {
        const force = (1 - distM / MOUSE_RADIUS) * 1.5
        p.vx += (dxm / distM) * force * 0.05
        p.vy += (dym / distM) * force * 0.05
        p.vx *= 0.98
        p.vy *= 0.98
      }

      ctx.beginPath()
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2)
      ctx.fillStyle = 'rgba(0,229,255,0.5)'
      ctx.fill()
    })

    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < CONNECT_DIST) {
          const alpha = 1 - dist / CONNECT_DIST
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = `rgba(0,229,255,${alpha * 0.12})`
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }

    animId = requestAnimationFrame(draw)
  }
  draw()

  onUnmounted(() => {
    cancelAnimationFrame(animId)
    window.removeEventListener('resize', resize)
    window.removeEventListener('mousemove', onMouse)
    window.removeEventListener('mouseleave', onMouseLeave)
  })
})
</script>

<style scoped>
.particle-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  z-index: 0;
  pointer-events: none;
}
</style>

<template>
  <div class="holo-guardian" :class="[side]">
    <img :src="side === 'left' ? mechaImgL : mechaImgR" class="holo-img" alt="guardian" />
  </div>
</template>

<script setup lang="ts">
import mechaImgL from '@/assets/ccc.png'
import mechaImgR from '@/assets/bbb.png'

interface Props {
  side: 'left' | 'right'
}

defineProps<Props>()
</script>

<style scoped>
.holo-guardian {
  position: fixed;
  top: 50%;
  transform: translateY(-50%);
  z-index: 49;
  width: 260px;
  height: 380px;
  pointer-events: none;
  animation: holoFloat 5s ease-in-out infinite;
}

.left { left: 12px; }
.right { right: 12px; }

.holo-img {
  width: 100%;
  height: 100%;
  display: block;
  object-fit: contain;
  filter: hue-rotate(190deg) saturate(0.4) contrast(1.4) brightness(1.1) opacity(0.7);
  box-shadow: 0 0 50px rgba(0, 229, 255, 0.2);
  animation: holoFlicker 3s ease-in-out infinite;
  position: relative;
}

.holo-guardian::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 229, 255, 0.04) 2px,
    rgba(0, 229, 255, 0.04) 4px
  );
  pointer-events: none;
  z-index: 2;
}

@keyframes holoFloat {
  0%, 100% { transform: translateY(calc(-50% + 0px)); }
  50% { transform: translateY(calc(-50% - 8px)); }
}

.right {
  animation: holoFloat 5s ease-in-out 0.6s infinite;
}

@keyframes holoFlicker {
  0%, 95%, 100% { opacity: 0.7; }
  96% { opacity: 0.55; }
  97% { opacity: 0.72; }
  98% { opacity: 0.6; }
}

@media (max-width: 1300px) {
  .holo-guardian { width: 170px; height: 250px; }
}

@media (max-width: 1000px) {
  .holo-guardian { display: none; }
}

@media (prefers-reduced-motion: reduce) {
  .holo-guardian { animation: none !important; }
  .holo-img { animation: none !important; }
}
</style>

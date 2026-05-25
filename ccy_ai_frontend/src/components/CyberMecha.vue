<template>
  <div
    class="mecha-guardian"
    :class="[side, { 'arm-hover': hovered }]"
    @mouseenter="hovered = true"
    @mouseleave="hovered = false"
  >
    <svg viewBox="0 0 260 320" class="mecha-svg" :class="{ flipped: side === 'right' }">
      <defs>
        <linearGradient id="armor-dark" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#1a2a45" />
          <stop offset="50%" stop-color="#0d1a30" />
          <stop offset="100%" stop-color="#060e1c" />
        </linearGradient>
        <linearGradient id="armor-mid" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#2a4070" />
          <stop offset="100%" stop-color="#111f38" />
        </linearGradient>
        <linearGradient id="armor-light" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#3a5090" />
          <stop offset="100%" stop-color="#162545" />
        </linearGradient>
        <linearGradient id="core-pulse" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#00ff88" />
          <stop offset="100%" stop-color="#00ccff" />
        </linearGradient>
        <linearGradient id="vfin-grad" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#ffdd44" />
          <stop offset="100%" stop-color="#ffaa00" />
        </linearGradient>
        <filter id="glow-eye">
          <feGaussianBlur stdDeviation="3" result="blur" />
          <feMerge><feMergeNode in="blur" /><feMergeNode in="SourceGraphic" /></feMerge>
        </filter>
        <filter id="glow-core">
          <feGaussianBlur stdDeviation="5" result="blur" />
          <feMerge><feMergeNode in="blur" /><feMergeNode in="SourceGraphic" /></feMerge>
        </filter>
        <filter id="glow-soft">
          <feDropShadow dx="0" dy="0" stdDeviation="3" flood-color="rgba(0,229,255,0.4)" />
        </filter>
        <filter id="shadow">
          <feDropShadow dx="0" dy="3" stdDeviation="3" flood-color="rgba(0,0,0,0.5)" />
        </filter>
      </defs>

      <!-- ========================================
           V 形天线
      ========================================= -->
      <!-- 左角 -->
      <polygon points="108,2 124,28 116,28 106,18" fill="url(#vfin-grad)" stroke="#ffdd44" stroke-width="0.5" />
      <!-- 右角 -->
      <polygon points="152,2 136,28 144,28 154,18" fill="url(#vfin-grad)" stroke="#ffdd44" stroke-width="0.5" />
      <!-- 中央 V 底座 -->
      <polygon points="120,18 140,18 134,28 126,28" fill="#ffaa00" opacity="0.6" />

      <!-- ========================================
           头部 — 头盔 & 脸部
      ========================================= -->
      <!-- 头盔主体 -->
      <polygon points="90,30 170,30 176,68 84,68"
        fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1.2" filter="url(#shadow)" />
      <!-- 头盔顶甲 -->
      <polygon points="100,20 160,20 170,30 90,30"
        fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="1" />
      <!-- 两侧耳甲 -->
      <polygon points="76,38 90,30 90,64 80,66"
        fill="url(#armor-dark)" stroke="#b366ff" stroke-width="1" />
      <polygon points="184,38 170,30 170,64 180,66"
        fill="url(#armor-dark)" stroke="#b366ff" stroke-width="1" />

      <!-- 脸 — 面罩区 -->
      <rect x="100" y="36" width="60" height="28" rx="2" fill="#0a1020" stroke="#00e5ff" stroke-width="0.6" />

      <!-- 双眼 -->
      <rect :x="107 + eyeOX" :y="40 + eyeOY" width="9" height="6" rx="1" fill="#00e5ff" filter="url(#glow-eye)">
        <animate attributeName="opacity" values="1;0.75;1" dur="0.6s" repeatCount="indefinite" />
      </rect>
      <rect :x="144 + eyeOX" :y="40 + eyeOY" width="9" height="6" rx="1" fill="#00e5ff" filter="url(#glow-eye)">
        <animate attributeName="opacity" values="1;0.75;1" dur="0.6s" repeatCount="indefinite" />
      </rect>

      <!-- 脸部纵向格栅/排气口 -->
      <line x1="118" y1="50" x2="118" y2="62" stroke="#00e5ff" stroke-width="1" opacity="0.25" />
      <line x1="126" y1="50" x2="126" y2="62" stroke="#00e5ff" stroke-width="1" opacity="0.2" />
      <line x1="134" y1="50" x2="134" y2="62" stroke="#00e5ff" stroke-width="1" opacity="0.2" />
      <line x1="142" y1="50" x2="142" y2="62" stroke="#00e5ff" stroke-width="1" opacity="0.25" />

      <!-- 红色下巴 -->
      <polygon points="114,64 146,64 150,72 110,72" fill="#ff3344" stroke="#ff3344" stroke-width="0.5" opacity="0.85" />
      <polygon points="116,64 144,64 138,68 122,68" fill="#ff6677" opacity="0.4" />

      <!-- ========================================
           颈部
      ========================================= -->
      <rect x="112" y="72" width="36" height="10" rx="1" fill="#060e1c" stroke="#00e5ff" stroke-width="0.8" />
      <line x1="118" y1="74" x2="118" y2="80" stroke="#00e5ff" stroke-width="0.5" opacity="0.4" />
      <line x1="124" y1="74" x2="124" y2="80" stroke="#00e5ff" stroke-width="0.5" opacity="0.3" />
      <line x1="130" y1="74" x2="130" y2="80" stroke="#00e5ff" stroke-width="0.5" opacity="0.3" />
      <line x1="136" y1="74" x2="136" y2="80" stroke="#00e5ff" stroke-width="0.5" opacity="0.4" />
      <line x1="142" y1="74" x2="142" y2="80" stroke="#00e5ff" stroke-width="0.5" opacity="0.3" />

      <!-- ========================================
           巨大肩甲
      ========================================= -->
      <!-- 左肩(外翘) -->
      <polygon points="10,82 86,78 104,132 95,170 50,172 20,140"
        fill="url(#armor-dark)" stroke="#b366ff" stroke-width="1.2" filter="url(#shadow)" />
      <polygon points="20,88 80,84 95,120 90,158 55,160 28,135"
        fill="url(#armor-mid)" stroke="#b366ff" stroke-width="0.8" opacity="0.7" />
      <!-- 肩甲上翘角 -->
      <polygon points="10,82 30,70 50,78 86,78"
        fill="url(#armor-mid)" stroke="#b366ff" stroke-width="1" />
      <polygon points="10,82 22,72 36,78"
        fill="url(#armor-light)" stroke="#b366ff" stroke-width="0.6" opacity="0.4" />
      <!-- 肩甲纹路 -->
      <line x1="40" y1="105" x2="72" y2="100" stroke="#b366ff" stroke-width="0.8" opacity="0.3" />
      <line x1="35" y1="125" x2="68" y2="120" stroke="#b366ff" stroke-width="0.6" opacity="0.2" />

      <!-- 右肩(外翘) -->
      <polygon points="250,82 174,78 156,132 165,170 210,172 240,140"
        fill="url(#armor-dark)" stroke="#b366ff" stroke-width="1.2" filter="url(#shadow)" />
      <polygon points="240,88 180,84 165,120 170,158 205,160 232,135"
        fill="url(#armor-mid)" stroke="#b366ff" stroke-width="0.8" opacity="0.7" />
      <polygon points="250,82 230,70 210,78 174,78"
        fill="url(#armor-mid)" stroke="#b366ff" stroke-width="1" />
      <polygon points="250,82 238,72 224,78"
        fill="url(#armor-light)" stroke="#b366ff" stroke-width="0.6" opacity="0.4" />
      <line x1="220" y1="105" x2="188" y2="100" stroke="#b366ff" stroke-width="0.8" opacity="0.3" />
      <line x1="225" y1="125" x2="192" y2="120" stroke="#b366ff" stroke-width="0.6" opacity="0.2" />

      <!-- ========================================
           肩炮
      ========================================= -->
      <!-- 左肩炮 -->
      <g ref="cannonLeft">
        <rect :x="24 + cA * 0.2" :y="58 + cA * 0.15" width="34" height="10" rx="2"
          fill="#0a1020" stroke="#00e5ff" stroke-width="0.8"
          :transform="'rotate(' + cA + ' 42 63)'" />
        <rect :x="10 + cA * 0.2" :y="56 + cA * 0.15" width="16" height="14" rx="2"
          fill="#00e5ff" opacity="0.4"
          :transform="'rotate(' + cA + ' 42 63)'" />
        <circle cx="42" cy="63" r="3.5" fill="#00e5ff" filter="url(#glow-eye)">
          <animate attributeName="opacity" values="1;0.4;1" dur="2s" repeatCount="indefinite" />
        </circle>
      </g>
      <!-- 右肩炮 -->
      <g ref="cannonRight">
        <rect :x="202 - cA * 0.2" :y="58 + cA * 0.15" width="34" height="10" rx="2"
          fill="#0a1020" stroke="#00e5ff" stroke-width="0.8"
          :transform="'rotate(' + (-cA) + ' 218 63)'" />
        <rect :x="234 - cA * 0.2" :y="56 + cA * 0.15" width="16" height="14" rx="2"
          fill="#00e5ff" opacity="0.4"
          :transform="'rotate(' + (-cA) + ' 218 63)'" />
        <circle cx="218" cy="63" r="3.5" fill="#00e5ff" filter="url(#glow-eye)">
          <animate attributeName="opacity" values="1;0.4;1" dur="2s" repeatCount="indefinite" />
        </circle>
      </g>

      <!-- ========================================
           胸甲
      ========================================= -->
      <!-- 外胸甲 -->
      <polygon points="70,84 190,84 200,130 196,210 64,210 60,130"
        fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1" filter="url(#shadow)" />
      <!-- 内胸甲 -->
      <polygon points="82,92 178,92 185,122 182,200 78,200 75,122"
        fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.6" opacity="0.8" />

      <!-- 胸口核心 -->
      <circle cx="130" cy="146" r="10" fill="url(#core-pulse)" filter="url(#glow-core)">
        <animate attributeName="r" values="10;12;10" dur="2.5s" repeatCount="indefinite" />
        <animate attributeName="opacity" values="0.9;0.5;0.9" dur="2.5s" repeatCount="indefinite" />
      </circle>
      <circle cx="130" cy="146" r="4" fill="#fff" opacity="0.3">
        <animate attributeName="opacity" values="0.3;0.6;0.3" dur="2.5s" repeatCount="indefinite" />
      </circle>
      <!-- 核心外环 -->
      <circle cx="130" cy="146" r="14" fill="none" stroke="#00e5ff" stroke-width="0.8" opacity="0.35">
        <animate attributeName="r" values="14;15.5;14" dur="2.5s" repeatCount="indefinite" />
      </circle>

      <!-- 胸排热孔 -->
      <line x1="102" y1="172" x2="102" y2="204" stroke="#00e5ff" stroke-width="1.2" opacity="0.25">
        <animate attributeName="opacity" values="0.25;0.5;0.25" dur="3s" repeatCount="indefinite" />
      </line>
      <line x1="114" y1="176" x2="114" y2="206" stroke="#00e5ff" stroke-width="0.8" opacity="0.2">
        <animate attributeName="opacity" values="0.2;0.45;0.2" dur="3.5s" repeatCount="indefinite" />
      </line>
      <line x1="146" y1="172" x2="146" y2="204" stroke="#00e5ff" stroke-width="1.2" opacity="0.25">
        <animate attributeName="opacity" values="0.25;0.5;0.25" dur="3s" repeatCount="indefinite" />
      </line>
      <line x1="158" y1="176" x2="158" y2="206" stroke="#00e5ff" stroke-width="0.8" opacity="0.2">
        <animate attributeName="opacity" values="0.2;0.45;0.2" dur="3.5s" repeatCount="indefinite" />
      </line>

      <!-- 腰部 V 字 -->
      <polygon points="100,208 130,218 160,208" fill="none" stroke="#00e5ff" stroke-width="1" opacity="0.4" />

      <!-- ========================================
           左臂
      ========================================= -->
      <g class="mecha-arm">
        <!-- 上臂 -->
        <polygon points="26,158 48,152 56,200 34,204"
          fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1" filter="url(#shadow)" />
        <polygon points="32,162 46,157 52,190 36,194"
          fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.5" opacity="0.5" />
        <!-- 肘关节 -->
        <circle cx="42" cy="204" r="9" fill="#0a1020" stroke="#00e5ff" stroke-width="1" />
        <circle cx="42" cy="204" r="4" fill="#00e5ff" opacity="0.35" />
        <circle cx="42" cy="204" r="2" fill="#fff" opacity="0.2" />
        <!-- 前臂 -->
        <polygon points="32,208 52,204 56,252 36,256"
          fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1" />
        <polygon points="36,212 48,210 50,244 40,248"
          fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.5" opacity="0.4" />
        <!-- 腕关节 -->
        <line x1="36" y1="254" x2="54" y2="252" stroke="#00e5ff" stroke-width="1.2" />
        <!-- 手 -->
        <rect x="32" y="256" width="20" height="18" rx="1" fill="#0a1020" stroke="#00e5ff" stroke-width="0.8" />
        <rect x="34" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
        <rect x="40" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
        <rect x="46" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
      </g>

      <!-- ========================================
           右臂
      ========================================= -->
      <g class="mecha-arm">
        <!-- 上臂 -->
        <polygon points="234,158 212,152 204,200 226,204"
          fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1" filter="url(#shadow)" />
        <polygon points="228,162 214,157 208,190 224,194"
          fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.5" opacity="0.5" />
        <!-- 肘关节 -->
        <circle cx="218" cy="204" r="9" fill="#0a1020" stroke="#00e5ff" stroke-width="1" />
        <circle cx="218" cy="204" r="4" fill="#00e5ff" opacity="0.35" />
        <circle cx="218" cy="204" r="2" fill="#fff" opacity="0.2" />
        <!-- 前臂 -->
        <polygon points="228,208 208,204 204,252 224,256"
          fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="1" />
        <polygon points="224,212 212,210 210,244 220,248"
          fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.5" opacity="0.4" />
        <!-- 腕关节 -->
        <line x1="224" y1="254" x2="206" y2="252" stroke="#00e5ff" stroke-width="1.2" />
        <!-- 手 -->
        <rect x="208" y="256" width="20" height="18" rx="1" fill="#0a1020" stroke="#00e5ff" stroke-width="0.8" />
        <rect x="210" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
        <rect x="216" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
        <rect x="222" y="258" width="4" height="14" rx="1" fill="#1a2a45" stroke="#00e5ff" stroke-width="0.4" />
      </g>

      <!-- ========================================
           裙甲
      ========================================= -->
      <polygon points="60,212 130,208 200,212 190,230 70,230" fill="url(#armor-dark)" stroke="#00e5ff" stroke-width="0.8" opacity="0.8" />
      <!-- 前裙甲 -->
      <polygon points="98,210 130,206 162,210 155,232 105,232" fill="url(#armor-mid)" stroke="#00e5ff" stroke-width="0.6" opacity="0.6" />
    </svg>

    <!-- HUD -->
    <Transition name="hud-pop">
      <div v-if="hovered" class="mecha-hud">
        <div class="hud-line"><span class="hud-label">GUARDIAN</span><span class="hud-online">ACTIVE</span></div>
        <div class="hud-line"><span class="hud-label">TARGET</span> ACQUIRED</div>
        <div class="hud-line"><span class="hud-label">WEAPONS</span> HOT</div>
        <div class="hud-line"><span class="hud-label">CORE</span> STABLE</div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

interface Props {
  side: 'left' | 'right'
}

defineProps<Props>()

const hovered = ref(false)
const eyeOX = ref(0)
const eyeOY = ref(0)
const cA = ref(0)

let prefersReduced = false

const onMouse = (e: MouseEvent) => {
  if (prefersReduced) return
  const cx = window.innerWidth / 2
  const cy = window.innerHeight / 2
  eyeOX.value = ((e.clientX - cx) / cx) * 5
  eyeOY.value = ((e.clientY - cy) / cy) * 4
  cA.value = ((e.clientX - cx) / cx) * 12
}

let scanTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  prefersReduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  window.addEventListener('mousemove', onMouse)

  if (!prefersReduced) {
    let dir = 1
    scanTimer = setInterval(() => {
      eyeOX.value += dir * 2.5
      if (Math.abs(eyeOX.value) > 4) dir *= -1
      cA.value += dir * 4
      if (Math.abs(cA.value) > 10) cA.value = 0
    }, 4500)
  }
})

onUnmounted(() => {
  window.removeEventListener('mousemove', onMouse)
  if (scanTimer) clearInterval(scanTimer)
})
</script>

<style scoped>
.mecha-guardian {
  position: fixed;
  top: 50%;
  transform: translateY(-50%);
  z-index: 50;
  width: 220px;
  height: 280px;
  cursor: pointer;
  animation: mechaFloat 5s ease-in-out infinite;
}

.left { left: 16px; }
.right { right: 16px; }

.mecha-svg {
  width: 100%;
  height: 100%;
  filter: drop-shadow(0 0 20px rgba(0, 229, 255, 0.08));
}

.mecha-svg.flipped {
  transform: scaleX(-1);
}

@keyframes mechaFloat {
  0%, 100% { transform: translateY(calc(-50% + 0px)); }
  50% { transform: translateY(calc(-50% - 7px)); }
}

.right {
  animation: mechaFloat 5s ease-in-out 0.75s infinite;
}

/* Arm hover */
.mecha-arm {
  transform-origin: 42px 204px;
  transition: transform 0.35s ease;
}

.arm-hover .mecha-arm {
  transform: rotate(3deg);
}

/* HUD */
.mecha-hud {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 150px;
  padding: 10px 12px;
  background: rgba(0, 0, 0, 0.9);
  border: 1px solid rgba(0, 229, 255, 0.3);
  font-family: var(--diroy-font-mono);
  font-size: 9px;
  letter-spacing: 0.1em;
  z-index: 55;
  pointer-events: none;
}

.left .mecha-hud { left: 235px; }
.right .mecha-hud { right: 235px; }

.hud-line {
  color: rgba(0, 229, 255, 0.55);
  margin-bottom: 4px;
  display: flex;
  gap: 10px;
}

.hud-label {
  color: rgba(0, 229, 255, 0.3);
  min-width: 55px;
}

.hud-online {
  color: var(--diroy-green);
  text-shadow: 0 0 5px rgba(0, 255, 136, 0.5);
}

.hud-pop-enter-active { transition: opacity 0.15s ease, transform 0.15s ease; }
.hud-pop-leave-active { transition: opacity 0.08s ease; }
.hud-pop-enter-from { opacity: 0; transform: translateY(-50%) scale(0.95); }

@media (max-width: 1300px) {
  .mecha-guardian { width: 160px; height: 210px; }
  .left .mecha-hud { left: 175px; }
  .right .mecha-hud { right: 175px; }
}

@media (max-width: 1000px) {
  .mecha-guardian { display: none; }
}

@media (prefers-reduced-motion: reduce) {
  .mecha-guardian { animation: none !important; }
  .mecha-arm { transition: none !important; }
}
</style>

<template>
  <a-layout-footer class="footer">
    <div class="footer-content">
      <div class="footer-line top-line"></div>
      <p class="copyright">
        <span class="tech-bracket">DIRO AI Studio</span>
        <span class="separator">//</span>
        <span class="motto">Generate. Deploy. Evolve.</span>
      </p>
      <div class="footer-line bottom-line"></div>
    </div>
  </a-layout-footer>
</template>

<script setup lang="ts">
</script>

<style scoped>
.footer {
  background: transparent;
  text-align: center;
  padding: 32px 20px;
  margin-top: 60px;
  position: relative;
}

.footer-content {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.footer-line {
  width: 120px;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(0, 229, 255, 0.3), transparent);
}

.copyright {
  margin: 0;
  color: var(--diroy-text-dim);
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 12px;
  font-family: var(--diroy-font-mono);
  letter-spacing: 0.05em;
}

.separator {
  color: rgba(0, 229, 255, 0.3);
  font-size: 11px;
}

.motto {
  color: rgba(0, 229, 255, 0.25);
  font-style: italic;
}
</style>

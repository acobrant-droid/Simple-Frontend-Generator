import type { Directive } from 'vue'

const CORNER_OUT = '6'
const CORNER_LEN = '14'
const DURATION = '0.25s'

const styleEl = document.createElement('style')
styleEl.id = 'vision-focus-styles'
styleEl.textContent = `
.vf-container {
  position: relative;
  display: inline-block;
}
.vf-container.vf-block {
  display: block;
}
.vf-track {
  position: absolute;
  pointer-events: none;
  z-index: 5;
}
.vf-track::before,
.vf-track::after {
  content: '';
  position: absolute;
  background: rgba(0, 229, 255, 0.75);
  box-shadow: 0 0 8px rgba(0, 229, 255, 0.5);
  transition: all ${DURATION} ease;
}
.vf-tl { top: -${CORNER_OUT}px; left: -${CORNER_OUT}px; }
.vf-tr { top: -${CORNER_OUT}px; right: -${CORNER_OUT}px; }
.vf-bl { bottom: -${CORNER_OUT}px; left: -${CORNER_OUT}px; }
.vf-br { bottom: -${CORNER_OUT}px; right: -${CORNER_OUT}px; }
.vf-tl::before { top: 0; left: 0; width: ${CORNER_LEN}px; height: 1.5px; }
.vf-tl::after  { top: 0; left: 0; width: 1.5px; height: ${CORNER_LEN}px; }
.vf-tr::before { top: 0; right: 0; width: ${CORNER_LEN}px; height: 1.5px; }
.vf-tr::after  { top: 0; right: 0; width: 1.5px; height: ${CORNER_LEN}px; }
.vf-bl::before { bottom: 0; left: 0; width: ${CORNER_LEN}px; height: 1.5px; }
.vf-bl::after  { bottom: 0; left: 0; width: 1.5px; height: ${CORNER_LEN}px; }
.vf-br::before { bottom: 0; right: 0; width: ${CORNER_LEN}px; height: 1.5px; }
.vf-br::after  { bottom: 0; right: 0; width: 1.5px; height: ${CORNER_LEN}px; }
.vf-container:hover .vf-track::before,
.vf-container:hover .vf-track::after,
.vf-container:focus-within .vf-track::before,
.vf-container:focus-within .vf-track::after {
  background: rgba(0, 229, 255, 0.95);
  box-shadow: 0 0 14px rgba(0, 229, 255, 0.7);
}
.vf-data {
  position: absolute;
  top: -20px;
  right: -${CORNER_OUT}px;
  font-family: 'Fira Code', monospace;
  font-size: 9px;
  color: rgba(0, 229, 255, 0.6);
  letter-spacing: 0.12em;
  opacity: 0;
  transition: opacity 0.2s ease;
  pointer-events: none;
  z-index: 6;
}
.vf-container:hover .vf-data,
.vf-container:focus-within .vf-data {
  opacity: 1;
  animation: vfDataFlash 0.5s ease-in-out infinite alternate;
}
@keyframes vfDataFlash {
  0% { opacity: 0.4; }
  100% { opacity: 0.9; }
}
`
if (!document.querySelector('#vision-focus-styles')) {
  document.head.appendChild(styleEl)
}

const MARKERS = ['CONF:0.99', 'LOCK', 'TGT+', 'FIXED', 'DFRN', 'PING', fmtScore()]
function fmtScore() { return `S:${Math.floor(Math.random() * 100)}%` }
const getRandomMarker = () => MARKERS[Math.floor(Math.random() * MARKERS.length)]

const TRACKS = ['tl', 'tr', 'bl', 'br'] as const

export const visionFocus: Directive = {
  mounted(el: HTMLElement) {
    const display = getComputedStyle(el).display
    const wrapper = document.createElement('span')
    wrapper.classList.add('vf-container')
    if (display === 'block' || display === 'flex') {
      wrapper.classList.add('vf-block')
    }
    el.parentNode?.insertBefore(wrapper, el)
    wrapper.appendChild(el)

    TRACKS.forEach((pos) => {
      const track = document.createElement('span')
      track.classList.add('vf-track', `vf-${pos}`)
      wrapper.appendChild(track)
    })

    const dataEl = document.createElement('span')
    dataEl.classList.add('vf-data')
    dataEl.textContent = getRandomMarker()
    wrapper.appendChild(dataEl)

    el.addEventListener('focusin', () => {
      dataEl.textContent = getRandomMarker()
    })
  },
}

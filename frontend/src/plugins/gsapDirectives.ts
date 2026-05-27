import type { App, DirectiveBinding } from 'vue'
import gsap from 'gsap'

function animateCardDirective(el: HTMLElement, binding: DirectiveBinding) {
  const cards = el.querySelectorAll('.el-card')
  if (cards.length === 0) return

  gsap.fromTo(cards,
    { opacity: 0, y: 24, scale: 0.96, filter: 'blur(2px)' },
    {
      opacity: 1,
      y: 0,
      scale: 1,
      filter: 'blur(0)',
      duration: 0.5,
      stagger: binding.value?.stagger ?? 0.06,
      ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
      delay: binding.value?.delay ?? 0.2,
    },
  )
}

function animateRowDirective(el: HTMLElement, binding: DirectiveBinding) {
  const rows = el.querySelectorAll('.el-table__body-wrapper tbody tr')
  if (rows.length === 0) return

  gsap.fromTo(rows,
    { opacity: 0, x: -16, filter: 'blur(1px)' },
    {
      opacity: 1,
      x: 0,
      filter: 'blur(0)',
      duration: 0.35,
      stagger: binding.value?.stagger ?? 0.03,
      ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
      delay: binding.value?.delay ?? 0.2,
    },
  )
}

function animateFadeDirective(el: HTMLElement, binding: DirectiveBinding) {
  gsap.fromTo(el,
    { opacity: 0, y: 16, scale: 0.97 },
    {
      opacity: 1,
      y: 0,
      scale: 1,
      duration: binding.value?.duration ?? 0.45,
      delay: binding.value?.delay ?? 0,
      ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
    },
  )
}

/** v-ripple — attach click ripple to any element */
function rippleDirective(el: HTMLElement, binding: DirectiveBinding) {
  const color = binding.value?.color ?? 'rgba(99, 102, 241, 0.18)'

  function createRipple(e: MouseEvent) {
    const rect = el.getBoundingClientRect()
    const size = Math.max(rect.width, rect.height) * 2
    const x = e.clientX - rect.left - size / 2
    const y = e.clientY - rect.top - size / 2

    const ripple = document.createElement('span')
    ripple.style.cssText = `
      position: absolute;
      border-radius: 50%;
      background: ${color};
      width: ${size}px;
      height: ${size}px;
      left: ${x}px;
      top: ${y}px;
      transform: scale(0);
      animation: rippleExpand 0.6s ease-out;
      pointer-events: none;
      z-index: 0;
    `
    el.style.position = getComputedStyle(el).position === 'static' ? 'relative' : el.style.position
    el.style.overflow = 'hidden'
    el.appendChild(ripple)
    ripple.addEventListener('animationend', () => ripple.remove())
  }

  el.addEventListener('click', createRipple)
  ;(el as any).__rippleCleanup = () => el.removeEventListener('click', createRipple)
}

/** v-liquid-row — liquid entrance for table body rows */
function liquidRowDirective(el: HTMLElement, binding: DirectiveBinding) {
  const rows = el.querySelectorAll('.el-table__body-wrapper tbody tr')
  if (rows.length === 0) return

  gsap.fromTo(rows,
    { opacity: 0, x: -20, filter: 'blur(3px)' },
    {
      opacity: 1,
      x: 0,
      filter: 'blur(0)',
      duration: 0.4,
      stagger: binding.value?.stagger ?? 0.03,
      ease: 'cubic-bezier(0.76, 0, 0.24, 1)',
      delay: binding.value?.delay ?? 0.25,
    },
  )
}

/** v-spring — spring entrance for a single element */
function springDirective(el: HTMLElement, binding: DirectiveBinding) {
  gsap.fromTo(el,
    { opacity: 0, scale: 0.85, y: 16 },
    {
      opacity: 1,
      scale: 1,
      y: 0,
      duration: binding.value?.duration ?? 0.7,
      delay: binding.value?.delay ?? 0,
      ease: 'elastic.out(1, 0.6)',
    },
  )
}

export const gsapDirectives = {
  install(app: App) {
    app.directive('animate-card', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        animateCardDirective(el, binding)
      },
    })

    app.directive('animate-row', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        animateRowDirective(el, binding)
      },
      updated(el: HTMLElement, binding: DirectiveBinding) {
        animateRowDirective(el, binding)
      },
    })

    app.directive('animate-fade', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        animateFadeDirective(el, binding)
      },
    })

    app.directive('ripple', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        rippleDirective(el, binding)
      },
      unmounted(el: HTMLElement) {
        ;(el as any).__rippleCleanup?.()
      },
    })

    app.directive('liquid-row', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        liquidRowDirective(el, binding)
      },
      updated(el: HTMLElement, binding: DirectiveBinding) {
        liquidRowDirective(el, binding)
      },
    })

    app.directive('spring', {
      mounted(el: HTMLElement, binding: DirectiveBinding) {
        springDirective(el, binding)
      },
    })
  },
}

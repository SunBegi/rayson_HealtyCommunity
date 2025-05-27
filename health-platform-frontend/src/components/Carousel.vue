<!-- components/Carousel.vue -->
<template>
  <div class="carousel">
    <div class="slides" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
      <div
          v-for="(image, index) in images"
          :key="image.id"
          class="slide"
          :class="{ active: currentIndex === index }"
      >
        <img :src="require('@/assets/bj.jpg')" :alt="image.title">
        <div class="slide-caption">{{ image.title }}</div>
      </div>
    </div>
    <button class="arrow prev" @click="prevSlide">‹</button>
    <button class="arrow next" @click="nextSlide">›</button>
    <div class="dots">
      <span
          v-for="(_, index) in images"
          :key="index"
          :class="{ active: currentIndex === index }"
          @click="currentIndex = index"
      ></span>
    </div>
  </div>
</template>

<script setup>
import { ref, watchEffect } from 'vue'

const props = defineProps({
  articles: {
    type: Array,
    default: () => []
  }
})

const currentIndex = ref(0)
const autoPlay = ref(true)

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % props.images.length
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + props.images.length) % props.images.length
}

// 自动播放逻辑
watchEffect(() => {
  if (autoPlay.value) {
    const timer = setInterval(nextSlide, 5000)
    return () => clearInterval(timer)
  }
})
</script>

<style lang="scss" scoped>
.carousel {
  position: relative;
  overflow: hidden;
  border-radius: 8px;
  height: 400px;

  .slides {
    display: flex;
    transition: transform 0.5s ease;

    .slide {
      flex: 0 0 100%;
      position: relative;

      img {
        width: 100%;
        height: 400px;
        object-fit: cover;
      }

      .slide-caption {
        position: absolute;
        bottom: 2rem;
        left: 2rem;
        color: white;
        font-size: 1.5rem;
        text-shadow: 1px 1px 3px rgba(0,0,0,0.5);
      }
    }
  }

  .arrow {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    background: rgba(255,255,255,0.3);
    border: none;
    padding: 1rem;
    cursor: pointer;
    font-size: 2rem;
    color: white;

    &.prev { left: 1rem; }
    &.next { right: 1rem; }

    &:hover {
      background: rgba(255,255,255,0.5);
    }
  }

  .dots {
    position: absolute;
    bottom: 1rem;
    left: 50%;
    transform: translateX(-50%);
    display: flex;
    gap: 0.5rem;

    span {
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background: rgba(255,255,255,0.5);
      cursor: pointer;

      &.active {
        background: $primary-color;
      }
    }
  }
}
</style>
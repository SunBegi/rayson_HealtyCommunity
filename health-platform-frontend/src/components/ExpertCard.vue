<!-- components/ExpertCard.vue -->
<template>
  <div class="expert-card">
    <img :src="expert.avatar" class="expert-avatar">
    <div class="expert-info">
      <h4 class="expert-name">{{ expert.name }}</h4>
      <p class="expert-title">{{ expert.title }}</p>
      <div class="expert-stats">
        <span>回答 {{ expert.answers }}</span>
        <span>粉丝 {{ expert.followers }}</span>
      </div>
      <button class="follow-btn">+ 关注</button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  expert: {
    type: Object,
    default: () => ({
      id: 1,
      name: '李健康教授',
      title: '心血管疾病专家',
      answers: 234,
      followers: 1892,
      avatar: require('@/assets/stu.png')
    })
  }
})
</script>

<style lang="scss" scoped>
.expert-card {
  display: flex;
  align-items: center;
  padding: 1rem;
  background: white;
  border-radius: 8px;
  margin-bottom: 1rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);

  .expert-avatar {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    margin-right: 1rem;
  }

  .expert-name {
    color: $text-primary;
    margin-bottom: 0.25rem;
  }

  .expert-title {
    color: $text-secondary;
    font-size: 0.9rem;
    margin-bottom: 0.5rem;
  }

  .expert-stats {
    display: flex;
    gap: 1rem;
    color: $text-secondary;
    font-size: 0.9rem;
  }

  .follow-btn {
    margin-top: 0.5rem;
    padding: 4px 12px;
    border: 1px solid $primary-color;
    color: $primary-color;
    border-radius: 15px;
    background: transparent;
    cursor: pointer;

    &:hover {
      background: rgba($primary-color, 0.1);
    }
  }
}
</style>
<template>
  <div class="emoji-picker-container">
    <div class="emoji-tabs">
      <div
          v-for="(category, index) in emojiCategories"
          :key="index"
          :class="{ active: activeTab === index }"
          @click="activeTab = index"
      >
        {{ category.name }}
      </div>
    </div>

    <div class="emoji-grid">
      <div
          v-for="emoji in activeEmojis"
          :key="emoji"
          class="emoji-item"
          @click="$emit('select', emoji)"
      >
        {{ emoji }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'


const activeTab = ref(0)

const activeEmojis = computed(() => {
  return emojiCategories[activeTab.value].emojis
})

 const emojiCategories = [
  {
    name: "笑脸与情感",
    emojis: [
      "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
      "😊", "😇", "🙂", "🙃", "😉", "😌", "😍", "🥰",
      "😘", "😗", "😙", "😚", "😋", "😛", "😝", "🤑",
      "🤗", "🤭", "🤫", "🤔", "😐", "😑", "😶", "😏",
      "😒", "🙄", "😬", "🤥", "😪", "😴", "😷", "🤒"
    ]
  },
  {
    name: "手势与人物",
    emojis: [
      "👋", "🤚", "🖐", "✋", "🖖", "👌", "🤏", "✌️",
      "🤞", "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇",
      "👍", "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌",
      "👐", "🤲", "🤝", "🙏", "✍️", "💅", "🤳", "💪"
    ]
  },
  {
    name: "动物与自然",
    emojis: [
      "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼",
      "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🐔",
      "🐧", "🐦", "🐤", "🦆", "🦅", "🦉", "🦇", "🐺",
      "🐗", "🐴", "🦄", "🐝", "🐛", "🦋", "🐌", "🐞"
    ]
  },
  {
    name: "食物与饮料",
    emojis: [
      "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇",
      "🍓", "🫐", "🍈", "🍒", "🍑", "🥭", "🍍", "🥥",
      "🥝", "🍅", "🥑", "🥦", "🥬", "🥒", "🌶", "🫑",
      "🍔", "🍟", "🍕", "🌭", "🥪", "🌮", "🌯", "🫔"
    ]
  },
  {
    name: "旅行与地点",
    emojis: [
      "🚗", "🚕", "🚙", "🚌", "🚎", "🏎", "🚓", "🚑",
      "✈️", "🛩", "🚀", "🛸", "🚁", "🛶", "⛵️", "🚤",
      "🏠", "🏡", "🏢", "🏣", "🏤", "🏥", "🏦", "🏨",
      "🌋", "🗻", "🏕", "⛺️", "🏟", "🎡", "🎢", "🚂"
    ]
  },
  {
    name: "活动与运动",
    emojis: [
      "⚽️", "🏀", "🏈", "⚾️", "🥎", "🎾", "🏐", "🏉",
      "🎱", "🏓", "🏸", "🥅", "🏒", "🏑", "🥍", "🏏",
      "🎯", "🪀", "🪁", "🎣", "🎮", "🎲", "🎳", "🎭",
      "🎨", "🖼", "🎤", "🎧", "🎼", "🎹", "🥁", "🎷"
    ]
  },
  {
    name: "物品与符号",
    emojis: [
      "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
      "💔", "❣️", "💕", "💞", "💓", "💗", "💖", "💘",
      "💝", "💟", "☮️", "✝️", "☪️", "🕉", "☸️", "✡️",
      "🔯", "🪯", "🛐", "⚛️", "♈️", "♉️", "♊️", "♋️"
    ]
  }
]
</script>

<style scoped>
.emoji-picker-container {
  width: 350px;
  height: 280px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.emoji-tabs {
  display: flex;
  padding: 8px;
  background: #f8f8f8;
  border-bottom: 1px solid #eee;
  overflow-x: auto;

  div {
    padding: 6px 12px;
    font-size: 12px;
    white-space: nowrap;
    cursor: pointer;
    border-radius: 16px;
    margin-right: 4px;

    &:hover {
      background: #eaeaea;
    }

    &.active {
      background: #409eff;
      color: white;
    }
  }
}

.emoji-grid {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 4px;
  padding: 12px;
  overflow-y: auto;
}

.emoji-item {
  font-size: 22px;
  text-align: center;
  padding: 4px;
  cursor: pointer;
  border-radius: 6px;
  transition: all 0.2s;

  &:hover {
    background: #f0f7ff;
    transform: scale(1.2);
  }
}
</style>
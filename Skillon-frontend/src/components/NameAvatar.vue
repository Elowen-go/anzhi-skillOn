<template>
  <span class="name-avatar" :class="{ 'avatar-small': size === 24 }">
    <img
      v-if="imageUrl && !imageFailed"
      :key="imageUrl"
      :src="imageUrl"
      :alt="displayName"
      @error="imageFailed = true"
    />
    <span v-else class="avatar-initial" role="img" :aria-label="`${displayName}头像`">{{ initial }}</span>
  </span>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { getImageUrl } from '../utils/url'

const props = defineProps<{
  src?: string | null
  name?: string | null
  fallbackName?: string
  size?: 24 | 32
}>()

const imageFailed = ref(false)
const imageUrl = computed(() => {
  const url = getImageUrl(props.src?.trim())
  if (!url) return ''
  try {
    // The API's generic image placeholder is not a user's profile photo.
    return new URL(url, 'http://skillon.invalid').pathname === '/images/placeholder.svg' ? '' : url
  } catch {
    return ''
  }
})
const displayName = computed(() => props.name?.trim() || props.fallbackName?.trim() || '用户')
const initial = computed(() => Array.from(displayName.value)[0])

watch(imageUrl, () => { imageFailed.value = false })
</script>

<style scoped>
.name-avatar {
  display: inline-flex;
  width: 32px;
  height: 32px;
  flex: 0 0 32px;
  overflow: hidden;
  border-radius: 50%;
  vertical-align: middle;
}

.name-avatar img,
.avatar-initial {
  width: 100%;
  height: 100%;
}

.name-avatar img {
  display: block;
  object-fit: cover;
}

.avatar-initial {
  display: flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  background: #e5d8c8;
  border: 1px solid #d9c7b1;
  color: #765938;
  font-size: 14px;
  font-weight: 600;
  line-height: 1;
}

.avatar-small {
  width: 24px;
  height: 24px;
  flex-basis: 24px;
}

.avatar-small .avatar-initial {
  font-size: 12px;
}
</style>

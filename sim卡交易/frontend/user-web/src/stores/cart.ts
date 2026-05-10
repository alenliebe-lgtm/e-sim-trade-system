import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { CartItem, ProductItem } from '@/types'

export const useCartStore = defineStore('cart', () => {
  const items = ref<CartItem[]>(loadCart())

  function loadCart(): CartItem[] {
    try {
      const stored = localStorage.getItem('cart')
      return stored ? JSON.parse(stored) : []
    } catch {
      return []
    }
  }

  function saveCart() {
    localStorage.setItem('cart', JSON.stringify(items.value))
  }

  const totalCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))

  const checkedItems = computed(() => items.value.filter((item) => item.checked))

  const checkedTotal = computed(() =>
    checkedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
  )

  function addToCart(product: ProductItem, quantity: number = 1) {
    const existing = items.value.find((item) => item.productId === product.id)
    if (existing) {
      existing.quantity += quantity
    } else {
      items.value.push({
        productId: product.id,
        productName: product.name,
        price: product.price,
        image: product.imageUrls?.[0] || '',
        quantity,
        checked: true
      })
    }
    saveCart()
  }

  function removeFromCart(productId: number) {
    items.value = items.value.filter((item) => item.productId !== productId)
    saveCart()
  }

  function updateQuantity(productId: number, quantity: number) {
    const item = items.value.find((item) => item.productId === productId)
    if (item) {
      item.quantity = Math.max(1, quantity)
      saveCart()
    }
  }

  function toggleCheck(productId: number) {
    const item = items.value.find((item) => item.productId === productId)
    if (item) {
      item.checked = !item.checked
      saveCart()
    }
  }

  function toggleCheckAll(checked: boolean) {
    items.value.forEach((item) => (item.checked = checked))
    saveCart()
  }

  function clearChecked() {
    items.value = items.value.filter((item) => !item.checked)
    saveCart()
  }

  return {
    items,
    totalCount,
    checkedItems,
    checkedTotal,
    addToCart,
    removeFromCart,
    updateQuantity,
    toggleCheck,
    toggleCheckAll,
    clearChecked
  }
})

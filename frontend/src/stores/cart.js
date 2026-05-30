import { reactive, computed } from 'vue'

const CART_KEY = 'dessert_cart'

const loadCart = () => {
  try {
    return JSON.parse(localStorage.getItem(CART_KEY)) || []
  } catch {
    return []
  }
}

const saveCart = (items) => {
  localStorage.setItem(CART_KEY, JSON.stringify(items))
}

const items = reactive(loadCart())

const totalCount = computed(() => items.reduce((sum, i) => sum + i.quantity, 0))
const totalPrice = computed(() => items.reduce((sum, i) => sum + i.price * i.quantity, 0))

export function useCart() {
  const addItem = (dessert) => {
    const exist = items.find(i => i.id === dessert.id)
    if (exist) {
      exist.quantity++
    } else {
      items.push({
        id: dessert.id,
        name: dessert.name,
        price: dessert.price,
        imageUrl: dessert.imageUrl,
        quantity: 1
      })
    }
    saveCart(items)
  }

  const removeItem = (id) => {
    const idx = items.findIndex(i => i.id === id)
    if (idx > -1) {
      items.splice(idx, 1)
      saveCart(items)
    }
  }

  const increaseQty = (id) => {
    const item = items.find(i => i.id === id)
    if (item) {
      item.quantity++
      saveCart(items)
    }
  }

  const decreaseQty = (id) => {
    const item = items.find(i => i.id === id)
    if (item && item.quantity > 1) {
      item.quantity--
      saveCart(items)
    } else {
      removeItem(id)
    }
  }

  const clearCart = () => {
    items.splice(0, items.length)
    saveCart(items)
  }

  return { items, totalCount, totalPrice, addItem, removeItem, increaseQty, decreaseQty, clearCart }
}

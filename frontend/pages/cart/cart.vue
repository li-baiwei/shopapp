<template>
	<view class="container">
		<view v-if="cartList.length > 0">
			<view class="cart-item" v-for="(item, index) in cartList" :key="index">
			<view class="checkbox" :class="{ checked: item.selected }" @click="toggleSelect(index)">
				<text class="check-icon" v-if="item.selected">✓</text>
			</view>
				<image class="goods-img" :src="item.goodsImage || ''" mode="aspectFill"></image>
				<view class="goods-info">
					<text class="goods-name">{{ item.goodsName }}</text>
					<text class="goods-price">¥{{ item.goodsPrice }}</text>
					<view class="quantity-box">
						<text class="btn-minus" @click="changeQty(item.cartId, item.quantity - 1)">-</text>
						<text class="qty-num">{{ item.quantity }}</text>
						<text class="btn-plus" @click="changeQty(item.cartId, item.quantity + 1)">+</text>
					</view>
				</view>
				<text class="delete-btn" @click="removeCart(item.cartId)">删除</text>
			</view>
		</view>
		<view class="empty" v-else>
			<text>购物车空空如也~</text>
			<text class="go-shop" @click="goIndex">去逛逛</text>
		</view>

		<!-- 底部结算栏 -->
		<view class="settle-bar" v-if="cartList.length > 0">
			<view class="select-all" @click="toggleSelectAll">
				<view class="checkbox" :class="{ checked: allSelected }">
					<text class="check-icon" v-if="allSelected">✓</text>
				</view>
				<text class="all-text">全选</text>
			</view>
			<view class="total-box">
				<text class="total-text">合计：</text>
				<text class="total-price">¥{{ totalPrice }}</text>
			</view>
			<button class="settle-btn" @click="submitOrder">去结算</button>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				cartList: [],
				userId: null
			}
		},
		computed: {
			allSelected() {
				if (this.cartList.length === 0) return false
				return this.cartList.every(item => item.selected)
			},
			totalPrice() {
				return this.cartList
					.filter(item => item.selected)
					.reduce((sum, item) => sum + (Number(item.goodsPrice) || 0) * item.quantity, 0)
					.toFixed(2)
			}
		},
		onShow() {
			this.checkLogin()
		},
		methods: {
			checkLogin() {
				const token = uni.getStorageSync('token')
				if (!token || typeof token !== 'string' || !token.includes('.')) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
					return
				}
				this.getCartList()
			},
			getCartList() {
				const token = uni.getStorageSync('token')
				if (!token) return
				uni.request({
					url: BASE_URL + '/cart/findAllCart',
					method: 'GET',
					header: { 'token': token },
					success: (res) => {
						if (res.data.code === 200) {
							const list = res.data.data || []
							this.cartList = list.map(item => ({ ...item, selected: false }))
						} else {
							this.cartList = []
						}
					},
					fail: () => {
						this.cartList = []
					}
				})
			},
			toggleSelect(index) {
				this.cartList[index].selected = !this.cartList[index].selected
			},
			toggleSelectAll() {
				const target = !this.allSelected
				this.cartList.forEach(item => {
					item.selected = target
				})
			},
			changeQty(cartId, quantity) {
				if (quantity <= 0) {
					this.removeCart(cartId)
					return
				}
				const token = uni.getStorageSync('token')
				uni.request({
					url: BASE_URL + '/cart/changeQuantity',
					method: 'POST',
					header: { 'Content-Type': 'application/json', 'token': token },
					data: { cartId: cartId, quantity: quantity },
					success: (res) => {
						if (res.data.code === 200) {
							this.getCartList()
						}
					}
				})
			},
			removeCart(cartId) {
				uni.showModal({
					title: '提示',
					content: '确定删除该商品吗？',
					success: (res) => {
						if (res.confirm) {
							const token = uni.getStorageSync('token')
							uni.request({
								url: BASE_URL + '/cart/removeCart',
								method: 'POST',
								header: { 'Content-Type': 'application/json', 'token': token },
								data: { cartId: cartId },
								success: (res) => {
									if (res.data.code === 200) {
										this.getCartList()
									}
								}
							})
						}
					}
				})
			},
			submitOrder() {
				const selectedItems = this.cartList.filter(item => item.selected)
				if (selectedItems.length === 0) {
					uni.showToast({ title: '请选择要购买的商品', icon: 'none' })
					return
				}

				const items = selectedItems.map(item => ({
					goodsId: Number(item.goodsId),
					quantity: Number(item.quantity),
					cartId: Number(item.cartId)
				}))

				const token = uni.getStorageSync('token')
				uni.showLoading({ title: '提交订单...' })
				uni.request({
					url: BASE_URL + '/order/addOrder',
					method: 'POST',
					header: { 'Content-Type': 'application/json', 'token': token },
					data: { items: items },
					success: (res) => {
						uni.hideLoading()
						if (res.data.code === 200) {
							uni.showModal({
								title: '下单成功',
								content: '订单已创建，去订单列表查看？',
								confirmText: '去查看',
								cancelText: '继续逛逛',
								success: (modal) => {
									if (modal.confirm) {
										uni.navigateTo({ url: '/pages/order/order' })
									} else {
										uni.switchTab({ url: '/pages/index/index' })
									}
								}
							})
						} else {
							uni.showToast({ title: res.data.message || '下单失败', icon: 'none' })
						}
					},
					fail: () => {
						uni.hideLoading()
						uni.showToast({ title: '网络错误', icon: 'none' })
					}
				})
			},
			goIndex() {
				uni.switchTab({ url: '/pages/index/index' })
			}
		}
	}
</script>

<style>
	.container {
		padding: 20rpx;
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 140rpx;
	}

	.cart-item {
		display: flex;
		align-items: center;
		background-color: #fff;
		border-radius: 16rpx;
		padding: 20rpx;
		margin-bottom: 20rpx;
		position: relative;
	}

	.checkbox {
		width: 40rpx;
		height: 40rpx;
		border: 2rpx solid #ddd;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 20rpx;
		flex-shrink: 0;
	}

	.check-icon {
		font-size: 24rpx;
		color: #fff;
	}

	.checkbox.checked {
		background-color: #f7889a;
		border-color: #f7889a;
	}

	.goods-img {
		width: 140rpx;
		height: 140rpx;
		border-radius: 12rpx;
		margin-right: 20rpx;
		flex-shrink: 0;
	}

	.goods-info {
		flex: 1;
	}

	.goods-name {
		font-size: 28rpx;
		color: #333;
		display: block;
		margin-bottom: 12rpx;
	}

	.goods-price {
		font-size: 32rpx;
		color: #f7889a;
		font-weight: bold;
		display: block;
		margin-bottom: 16rpx;
	}

	.quantity-box {
		display: flex;
		align-items: center;
	}

	.btn-minus, .btn-plus {
		width: 50rpx;
		height: 50rpx;
		line-height: 50rpx;
		text-align: center;
		border: 2rpx solid #ddd;
		border-radius: 8rpx;
		font-size: 28rpx;
		color: #666;
	}

	.qty-num {
		min-width: 60rpx;
		text-align: center;
		font-size: 28rpx;
		margin: 0 10rpx;
	}

	.delete-btn {
		position: absolute;
		top: 20rpx;
		right: 20rpx;
		color: #ff4d4f;
		font-size: 26rpx;
	}

	.empty {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 200rpx 0;
		color: #999;
		font-size: 30rpx;
	}

	.go-shop {
		color: #f7889a;
		font-size: 28rpx;
		margin-top: 20rpx;
		text-decoration: underline;
	}

	.settle-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		align-items: center;
		padding: 16rpx 30rpx;
		background-color: #fff;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
	}

	.select-all {
		display: flex;
		align-items: center;
	}

	.all-text {
		font-size: 28rpx;
		color: #666;
		margin-left: 12rpx;
	}

	.total-box {
		flex: 1;
		text-align: right;
		margin-right: 20rpx;
	}

	.total-text {
		font-size: 28rpx;
		color: #333;
	}

	.total-price {
		font-size: 34rpx;
		color: #f7889a;
		font-weight: bold;
	}

	.settle-btn {
		width: 200rpx;
		height: 76rpx;
		line-height: 76rpx;
		background-color: #f7889a;
		color: #fff;
		font-size: 30rpx;
		border-radius: 38rpx;
		margin: 0;
	}
</style>
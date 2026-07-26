<template>
	<view class="container" v-if="order">
		<view class="order-card">
			<view class="header">
				<text class="title">订单信息</text>
				<text class="status" :class="'status-' + order.paymentStatus">
					{{ formatStatus(order.paymentStatus) }}
				</text>
			</view>
			<view class="info-row">
				<text class="label">订单编号</text>
				<text class="value">{{ order.orderId }}</text>
			</view>
			<view class="info-row">
				<text class="label">下单时间</text>
				<text class="value">{{ formatTime(order.createTime) }}</text>
			</view>
			<view class="info-row">
				<text class="label">订单总价</text>
				<text class="value price">¥{{ order.totalPrice }}</text>
			</view>
		</view>

		<view class="item-card">
			<text class="title">商品明细</text>
			<view class="item" v-for="(item, index) in items" :key="index">
				<image class="goods-img" :src="item.goodsImage || '/static/logo.png'" mode="aspectFill"></image>
				<view class="goods-info">
					<text class="goods-name">{{ item.goodsName || '商品' }}</text>
					<text class="goods-price">¥{{ item.price }} × {{ item.quantity }}</text>
					<text class="subtotal">小计：¥{{ multiply(item.price, item.quantity) }}</text>
				</view>
			</view>
		</view>

		<view class="action-bar">
			<button v-if="order.paymentStatus === 0" class="btn pay-btn" @click="payOrder">去支付</button>
			<button v-if="order.paymentStatus === 0" class="btn cancel-btn" @click="cancelOrder">取消订单</button>
			<button v-if="order.paymentStatus === 1" class="btn" disabled>已支付</button>
			<button v-if="order.paymentStatus === 2" class="btn" disabled>已取消</button>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				orderId: null,
				order: null,
				items: []
			}
		},
		onLoad(options) {
			this.orderId = options.orderId
			this.getDetail()
		},
		methods: {
			getDetail() {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
					return
				}
				uni.showLoading({ title: '加载中...' })
				uni.request({
					url: BASE_URL + '/order/findOrderDetail',
					method: 'GET',
					header: { 'token': token },
					data: { orderId: this.orderId },
					success: (res) => {
						uni.hideLoading()
						if (res.data.code === 200) {
							this.order = res.data.data.order
							this.items = res.data.data.items || []
						} else {
							uni.showToast({ title: res.data.message || '加载失败', icon: 'none' })
						}
					},
					fail: () => {
						uni.hideLoading()
						uni.showToast({ title: '网络错误', icon: 'none' })
					}
				})
			},
			payOrder() {
				uni.showModal({
					title: '模拟支付',
					content: `确认支付 ¥${this.order.totalPrice} 吗？`,
					success: (res) => {
						if (res.confirm) {
							const token = uni.getStorageSync('token')
							uni.showLoading({ title: '支付中...' })
							uni.request({
								url: BASE_URL + '/order/updateOrderStatus',
								method: 'POST',
								header: { 'Content-Type': 'application/json', 'token': token },
								data: {
									orderId: this.order.orderId,
									paymentStatus: 1
								},
								success: (res) => {
									uni.hideLoading()
									if (res.data.code === 200) {
										uni.showToast({ title: '支付成功', icon: 'success' })
										this.getDetail()
									} else {
										uni.showToast({ title: res.data.message || '支付失败', icon: 'none' })
									}
								},
								fail: () => {
									uni.hideLoading()
									uni.showToast({ title: '网络错误', icon: 'none' })
								}
							})
						}
					}
				})
			},
			cancelOrder() {
				uni.showModal({
					title: '提示',
					content: '确定取消该订单吗？',
					success: (res) => {
						if (res.confirm) {
							const token = uni.getStorageSync('token')
							uni.showLoading({ title: '处理中...' })
							uni.request({
								url: BASE_URL + '/order/cancelOrder',
								method: 'POST',
								header: { 'Content-Type': 'application/json', 'token': token },
								data: { orderId: this.order.orderId },
								success: (res) => {
									uni.hideLoading()
									if (res.data.code === 200) {
										uni.showToast({ title: '已取消', icon: 'success' })
										this.getDetail()
									} else {
										uni.showToast({ title: res.data.message || '取消失败', icon: 'none' })
									}
								},
								fail: () => {
									uni.hideLoading()
									uni.showToast({ title: '网络错误', icon: 'none' })
								}
							})
						}
					}
				})
			},
			formatStatus(status) {
				switch (status) {
					case 0: return '待支付'
					case 1: return '已支付'
					case 2: return '已取消'
					default: return '未知'
				}
			},
			formatTime(time) {
				if (!time) return ''
				const date = new Date(time)
				const y = date.getFullYear()
				const m = String(date.getMonth() + 1).padStart(2, '0')
				const d = String(date.getDate()).padStart(2, '0')
				const h = String(date.getHours()).padStart(2, '0')
				const min = String(date.getMinutes()).padStart(2, '0')
				return `${y}-${m}-${d} ${h}:${min}`
			},
			multiply(a, b) {
				return (Number(a) * Number(b)).toFixed(2)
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

	.order-card,
	.item-card {
		background-color: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
	}

	.title {
		font-size: 30rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 20rpx;
		display: block;
	}

	.header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 20rpx;
	}

	.status {
		font-size: 26rpx;
	}

	.status.status-0 { color: #ff9500; }
	.status.status-1 { color: #52c41a; }
	.status.status-2 { color: #999; }

	.info-row {
		display: flex;
		justify-content: space-between;
		padding: 14rpx 0;
		border-bottom: 1rpx solid #f8f8f8;
		font-size: 28rpx;
	}

	.info-row:last-child {
		border-bottom: none;
	}

	.label {
		color: #999;
	}

	.value {
		color: #333;
	}

	.price {
		color: #f7889a;
		font-weight: bold;
	}

	.item {
		display: flex;
		align-items: center;
		margin-bottom: 20rpx;
		padding-bottom: 20rpx;
		border-bottom: 1rpx solid #f8f8f8;
	}

	.item:last-child {
		border-bottom: none;
		margin-bottom: 0;
		padding-bottom: 0;
	}

	.goods-img {
		width: 140rpx;
		height: 140rpx;
		border-radius: 12rpx;
		margin-right: 20rpx;
		background-color: #f5f5f5;
	}

	.goods-info {
		flex: 1;
	}

	.goods-name {
		display: block;
		font-size: 28rpx;
		color: #333;
		margin-bottom: 12rpx;
	}

	.goods-price {
		display: block;
		font-size: 26rpx;
		color: #999;
		margin-bottom: 8rpx;
	}

	.subtotal {
		font-size: 26rpx;
		color: #f7889a;
	}

	.action-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		padding: 20rpx 30rpx;
		background-color: #fff;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
		gap: 20rpx;
	}

	.btn {
		flex: 1;
		height: 76rpx;
		line-height: 76rpx;
		font-size: 28rpx;
		border-radius: 38rpx;
		margin: 0;
	}

	.pay-btn {
		background-color: #f7889a;
		color: #fff;
	}

	.cancel-btn {
		background-color: #fff;
		color: #666;
		border: 1rpx solid #ddd;
	}
</style>
<template>
	<view class="container">
		<!-- 状态筛选 -->
		<view class="status-tabs">
			<view
				class="tab-item"
				:class="{ active: currentStatus === tab.value }"
				v-for="(tab, index) in statusTabs"
				:key="index"
				@click="switchStatus(tab.value)"
			>
				{{ tab.label }}
			</view>
		</view>

		<scroll-view
			scroll-y
			class="order-list"
			:refresher-enabled="true"
			:refresher-triggered="refreshing"
			@refresherrefresh="onRefresh"
			@scrolltolower="loadMore"
		>
			<view v-if="orderList.length > 0">
				<view class="order-card" v-for="(order, index) in orderList" :key="index">
					<view class="order-header">
						<text class="order-no">订单号：{{ order.orderId }}</text>
						<text class="order-status" :class="'status-' + order.paymentStatus">
							{{ formatStatus(order.paymentStatus) }}
						</text>
					</view>
					<view class="order-time">
						{{ formatTime(order.createTime) }}
					</view>

					<view class="item-list">
						<view class="goods-item" v-for="(item, i) in order.items" :key="i">
							<image class="goods-img" :src="item.goodsImage || '/static/logo.png'" mode="aspectFill"></image>
							<view class="goods-info">
								<text class="goods-name">{{ item.goodsName || '商品' }}</text>
								<text class="goods-price">¥{{ item.price }} × {{ item.quantity }}</text>
							</view>
						</view>
					</view>

					<view class="order-footer">
						<text class="total-price">合计：¥{{ order.totalPrice }}</text>
						<view class="action-btns">
							<button
								v-if="order.paymentStatus === 0"
								class="btn pay-btn"
								@click="payOrder(order)"
							>
								去支付
							</button>
							<button
								v-if="order.paymentStatus === 0"
								class="btn cancel-btn"
								@click="cancelOrder(order.orderId)"
							>
								取消订单
							</button>
							<button
								v-if="order.paymentStatus === 1"
								class="btn detail-btn"
								@click="viewDetail(order.orderId)"
							>
								查看详情
							</button>
						</view>
					</view>
				</view>

				<view class="load-more" v-if="loading">加载中...</view>
				<view class="no-more" v-if="noMore && orderList.length > 0">没有更多订单了</view>
			</view>

			<view class="empty" v-else>
				<text>暂无订单</text>
				<text class="go-shop" @click="goIndex">去逛逛</text>
			</view>
		</scroll-view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	const statusTabs = [
		{ label: '全部', value: -1 },
		{ label: '待支付', value: 0 },
		{ label: '已支付', value: 1 },
		{ label: '已取消', value: 2 }
	]

	export default {
		data() {
			return {
				statusTabs,
				currentStatus: -1,
				orderList: [],
				pageNum: 1,
				pageSize: 10,
				loading: false,
				refreshing: false,
				noMore: false
			}
		},
		onShow() {
			this.checkLogin(() => {
				this.pageNum = 1
				this.noMore = false
				this.getOrderList()
			})
		},
		methods: {
			checkLogin(callback) {
				const token = uni.getStorageSync('token')
				if (!token || typeof token !== 'string' || !token.includes('.')) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
					return
				}
				if (callback) callback()
			},
			getOrderList() {
				const token = uni.getStorageSync('token')
				if (!token) return
				this.loading = true
				uni.request({
					url: BASE_URL + '/order/findOrderByUserId',
					method: 'GET',
					header: { 'token': token },
					data: {
						pageNum: this.pageNum,
						pageSize: this.pageSize
					},
					success: (res) => {
						this.loading = false
						this.refreshing = false
						if (res.data.code === 200) {
							const page = res.data.data || {}
							const records = page.records || []
							const filtered = this.currentStatus === -1
								? records
								: records.filter(item => item.paymentStatus === this.currentStatus)

							if (this.pageNum === 1) {
								this.orderList = filtered
							} else {
								this.orderList = this.orderList.concat(filtered)
							}
							this.noMore = records.length < this.pageSize

							// 加载每个订单的明细
							this.orderList.forEach(order => {
								if (!order.items) {
									this.loadOrderItems(order)
								}
							})
						} else {
							uni.showToast({ title: res.data.message || '加载失败', icon: 'none' })
						}
					},
					fail: () => {
						this.loading = false
						this.refreshing = false
						uni.showToast({ title: '网络错误', icon: 'none' })
					}
				})
			},
			loadOrderItems(order) {
				const token = uni.getStorageSync('token')
				uni.request({
					url: BASE_URL + '/order/findOrderDetail',
					method: 'GET',
					header: { 'token': token },
					data: { orderId: order.orderId },
					success: (res) => {
						if (res.data.code === 200) {
							Object.assign(order, { items: res.data.data.items || [] })
						}
					}
				})
			},
			switchStatus(status) {
				this.currentStatus = status
				this.pageNum = 1
				this.noMore = false
				this.getOrderList()
			},
			onRefresh() {
				this.refreshing = true
				this.pageNum = 1
				this.noMore = false
				this.getOrderList()
			},
			loadMore() {
				if (this.loading || this.noMore) return
				this.pageNum++
				this.getOrderList()
			},
			cancelOrder(orderId) {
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
								data: { orderId: orderId },
								success: (res) => {
									uni.hideLoading()
									if (res.data.code === 200) {
										uni.showToast({ title: '已取消', icon: 'success' })
										this.onRefresh()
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
			payOrder(order) {
				uni.showModal({
					title: '模拟支付',
					content: `确认支付 ¥${order.totalPrice} 吗？`,
					success: (res) => {
						if (res.confirm) {
							const token = uni.getStorageSync('token')
							uni.showLoading({ title: '支付中...' })
							uni.request({
								url: BASE_URL + '/order/updateOrderStatus',
								method: 'POST',
								header: { 'Content-Type': 'application/json', 'token': token },
								data: {
									orderId: order.orderId,
									paymentStatus: 1
								},
								success: (res) => {
									uni.hideLoading()
									if (res.data.code === 200) {
										uni.showToast({ title: '支付成功', icon: 'success' })
										this.onRefresh()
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
			viewDetail(orderId) {
				uni.navigateTo({ url: '/pages/order/detail?orderId=' + orderId })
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
			goIndex() {
				uni.switchTab({ url: '/pages/index/index' })
			}
		}
	}
</script>

<style>
	.container {
		height: 100vh;
		background-color: #f5f5f5;
		display: flex;
		flex-direction: column;
	}

	.status-tabs {
		display: flex;
		background-color: #fff;
		padding: 20rpx 0;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.tab-item {
		flex: 1;
		text-align: center;
		font-size: 28rpx;
		color: #666;
		position: relative;
	}

	.tab-item.active {
		color: #f7889a;
		font-weight: bold;
	}

	.tab-item.active::after {
		content: '';
		position: absolute;
		bottom: -16rpx;
		left: 50%;
		transform: translateX(-50%);
		width: 40rpx;
		height: 4rpx;
		background-color: #f7889a;
		border-radius: 2rpx;
	}

	.order-list {
		flex: 1;
		padding: 20rpx;
	}

	.order-card {
		background-color: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
	}

	.order-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		margin-bottom: 12rpx;
	}

	.order-no {
		font-size: 28rpx;
		color: #333;
		font-weight: bold;
	}

	.order-status {
		font-size: 26rpx;
	}

	.order-status.status-0 { color: #ff9500; }
	.order-status.status-1 { color: #52c41a; }
	.order-status.status-2 { color: #999; }

	.order-time {
		font-size: 24rpx;
		color: #999;
		margin-bottom: 20rpx;
	}

	.item-list {
		border-top: 1rpx solid #f0f0f0;
		padding-top: 16rpx;
	}

	.goods-item {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.goods-img {
		width: 120rpx;
		height: 120rpx;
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
		font-size: 26rpx;
		color: #999;
	}

	.order-footer {
		display: flex;
		justify-content: space-between;
		align-items: center;
		border-top: 1rpx solid #f0f0f0;
		padding-top: 20rpx;
		margin-top: 8rpx;
	}

	.total-price {
		font-size: 30rpx;
		color: #f7889a;
		font-weight: bold;
	}

	.action-btns {
		display: flex;
		gap: 16rpx;
	}

	.btn {
		min-width: 140rpx;
		height: 56rpx;
		line-height: 56rpx;
		font-size: 24rpx;
		border-radius: 28rpx;
		margin: 0;
		padding: 0 20rpx;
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

	.detail-btn {
		background-color: #fff;
		color: #f7889a;
		border: 1rpx solid #f7889a;
	}

	.load-more,
	.no-more {
		text-align: center;
		padding: 24rpx 0;
		color: #999;
		font-size: 24rpx;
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
</style>
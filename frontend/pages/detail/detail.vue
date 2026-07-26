<template>
	<view class="container" v-if="goodsInfo">
		<image class="detail-img" :src="goodsInfo.image" mode="widthFix"></image>
		<view class="info-box">
			<text class="goods-name">{{ goodsInfo.goodsName }}</text>
			<text class="goods-price">¥{{ goodsInfo.price }}</text>
			<view class="desc">
				<text class="label">规格：</text>
				<text>{{ goodsInfo.specifications }}</text>
			</view>
			<view class="desc">
				<text class="label">分类：</text>
				<text>{{ goodsInfo.category }}</text>
			</view>
			<view class="desc">
				<text class="label">品牌：</text>
				<text>{{ goodsInfo.brand }}</text>
			</view>
			<view class="desc detail-desc">
				<text class="label">描述：</text>
				<text>{{ goodsInfo.description }}</text>
			</view>
			<view class="stock-info">
				库存：{{ goodsInfo.stock }} | 销量：{{ goodsInfo.sales }}
			</view>
		</view>
		<view class="bottom-bar">
			<button class="cart-btn" @click="addCart">加入购物车</button>
			<button class="buy-btn" @click="buyNow">立即购买</button>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				goodsId: null,
				goodsInfo: null
			}
		},
		onLoad(options) {
			this.goodsId = options.goodsId
			this.getDetail()
		},
		methods: {
			getDetail() {
				uni.request({
					url: BASE_URL + '/goods/findById',
					method: 'GET',
					data: { id: this.goodsId },
						success: (res) => {
							if (res.data.code === 200) {
								this.goodsInfo = res.data.data
							}
						}
					})
			},
			addCart() {
				const token = uni.getStorageSync('token')
				if (!token) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
					return
				}
				uni.request({
					url: BASE_URL + '/cart/addCart',
					method: 'POST',
					header: { 'Content-Type': 'application/json', 'token': token },
					data: { goodsId: Number(this.goodsId), quantity: 1 },
					success: (res) => {
						if (res.data.code === 200) {
							uni.showToast({ title: '已加入购物车', icon: 'success' })
						} else {
							uni.showToast({ title: res.data.message || '加购失败', icon: 'none' })
						}
					}
				})
			},
			buyNow() {
				const token = uni.getStorageSync('token')
				if (!token || !token.includes('.')) {
					uni.showToast({ title: '请先登录', icon: 'none' })
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login' }), 1000)
					return
				}
				uni.showLoading({ title: '提交订单...' })
				uni.request({
					url: BASE_URL + '/order/addOrder',
					method: 'POST',
					header: { 'Content-Type': 'application/json', 'token': token },
					data: {
						items: [{ goodsId: Number(this.goodsId), quantity: 1 }]
					},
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
		}
	}
</script>

<style>
	.container {
		padding-bottom: 120rpx;
		background-color: #fff;
	}

	.detail-img {
		width: 100%;
	}

	.info-box {
		padding: 30rpx;
	}

	.goods-name {
		display: block;
		font-size: 34rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 16rpx;
	}

	.goods-price {
		display: block;
		font-size: 42rpx;
		color: #f7889a;
		font-weight: bold;
		margin-bottom: 24rpx;
	}

	.desc {
		font-size: 28rpx;
		color: #666;
		line-height: 1.6;
		margin-bottom: 12rpx;
	}

	.label {
		color: #999;
	}

	.detail-desc {
		background-color: #fafafa;
		padding: 20rpx;
		border-radius: 12rpx;
		margin-top: 16rpx;
	}

	.stock-info {
		font-size: 26rpx;
		color: #999;
		margin-top: 20rpx;
	}

	.bottom-bar {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		display: flex;
		padding: 16rpx 30rpx;
		background-color: #fff;
		box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
	}

	.cart-btn {
		flex: 1;
		background-color: #ff9500;
		color: #fff;
		font-size: 28rpx;
		border-radius: 40rpx;
		margin-right: 16rpx;
	}

	.buy-btn {
		flex: 1;
		background-color: #f7889a;
		color: #fff;
		font-size: 28rpx;
		border-radius: 40rpx;
	}
</style>
<template>
	<view class="container">
		<view class="classify-wrapper">
			<!-- 左侧分类列表 -->
			<scroll-view class="left-menu" scroll-y="true">
				<view
					class="menu-item"
					v-for="(item, index) in categoryList"
					:key="index"
					:class="{ active: currentCategory === index }"
					@click="selectCategory(index)"
				>{{ item }}</view>
			</scroll-view>

			<!-- 右侧商品列表 -->
			<scroll-view class="right-content" scroll-y="true">
				<view class="goods-item" v-for="(item, index) in goodsList" :key="index" @click="goDetail(item.goodsId)">
					<image class="goods-img" :src="item.image" mode="aspectFill"></image>
					<view class="goods-info">
						<text class="goods-name">{{ item.goodsName }}</text>
						<text class="goods-price">¥{{ item.price }}</text>
					</view>
				</view>
				<view class="empty" v-if="categorySelected && goodsList.length === 0">
					<text>该分类暂无商品</text>
				</view>
			</scroll-view>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				categoryList: [],
				currentCategory: 0,
				goodsList: [],
				categorySelected: false
			}
		},
		onLoad() {
			this.getCategoryList()
		},
		methods: {
			getCategoryList() {
				uni.request({
					url: BASE_URL + '/goods/findCategoryList',
					method: 'GET',
					success: (res) => {
						if (res.data.code === 200 && res.data.data) {
							this.categoryList = Object.keys(res.data.data)
							if (this.categoryList.length > 0) {
								this.selectCategory(0)
							}
						}
					}
				})
			},
			selectCategory(index) {
				this.currentCategory = index
				this.categorySelected = true
				this.getGoodsByCategory(this.categoryList[index])
			},
			getGoodsByCategory(category) {
				uni.request({
					url: BASE_URL + '/goods/findByCategory',
					method: 'GET',
					data: { category: category },
					success: (res) => {
						if (res.data.code === 200) {
							this.goodsList = res.data.data || []
						} else {
							this.goodsList = []
						}
					}
				})
			},
			goDetail(goodsId) {
				uni.navigateTo({ url: '/pages/detail/detail?goodsId=' + goodsId })
			}
		}
	}
</script>

<style>
	.container {
		height: 100vh;
	}

	.classify-wrapper {
		display: flex;
		height: calc(100vh - var(--window-top));
	}

	.left-menu {
		width: 180rpx;
		background-color: #f5f5f5;
	}

	.menu-item {
		padding: 30rpx 20rpx;
		font-size: 28rpx;
		color: #333;
		text-align: center;
		border-left: 6rpx solid transparent;
	}

	.menu-item.active {
		background-color: #fff;
		color: #f7889a;
		border-left-color: #f7889a;
		font-weight: bold;
	}

	.right-content {
		flex: 1;
		background-color: #fff;
		padding: 16rpx;
	}

	.goods-item {
		display: flex;
		padding: 16rpx;
		border-bottom: 1rpx solid #f0f0f0;
	}

	.goods-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		margin-right: 20rpx;
	}

	.goods-info {
		flex: 1;
		display: flex;
		flex-direction: column;
		justify-content: space-between;
	}

	.goods-name {
		font-size: 28rpx;
		color: #333;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
	}

	.goods-price {
		font-size: 32rpx;
		color: #f7889a;
		font-weight: bold;
	}

	.empty {
		text-align: center;
		padding: 100rpx 0;
		color: #999;
		font-size: 28rpx;
	}
</style>
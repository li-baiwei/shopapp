<template>
	<view class="container">
		<!-- 搜索栏 -->
		<view class="search-bar" @click="goSearch">
			<icon type="search" size="14"></icon>
			<text class="search-text">搜索商品</text>
		</view>

		<!-- 轮播图 -->
		<swiper class="banner" :indicator-dots="true" :autoplay="true" :interval="3000" :duration="500" :circular="true">
			<swiper-item v-for="(item, index) in bannerList" :key="index">
				<image class="banner-img" :src="item.imgurl" mode="aspectFill" @click="goDetail(item.goodsId)"></image>
			</swiper-item>
		</swiper>

		<!-- 商品列表 -->
		<view class="goods-list">
			<view class="goods-item" v-for="(item, index) in goodsList" :key="index" @click="goDetail(item.goodsId)">
				<image class="goods-img" :src="item.image" mode="aspectFill"></image>
				<view class="goods-info">
					<text class="goods-name">{{item.goodsName}}</text>
					<text class="goods-price">¥{{item.price}}</text>
				</view>
			</view>
		</view>

		<!-- 加载更多提示 -->
		<view class="load-more" v-if="goodsList.length > 0">
			<text v-if="hasMore">正在加载...</text>
			<text v-else>没有更多了</text>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				bannerList: [],
				goodsList: [],
				page: 1,
				pageSize: 10,
				totalPage: 1,
				hasMore: true
			}
		},
		onLoad() {
			this.getBanner()
			this.getGoods()
		},
		onPullDownRefresh() {
			this.page = 1
			this.goodsList = []
			this.hasMore = true
			this.getBanner()
			this.getGoods()
		},
		onReachBottom() {
			if (this.page < this.totalPage) {
				this.page++
				this.getGoods()
			} else {
				this.hasMore = false
			}
		},
		methods: {
			getBanner() {
				uni.request({
					url: 'http://localhost:8080/banner/findBanner',
					method: 'GET',
					success: (res) => {
						if (res.data.code === 200) {
							this.bannerList = res.data.data
						}
					}
				})
			},
			getGoods() {
				uni.request({
					url: 'http://localhost:8080/goods/findAllGoods',
					method: 'GET',
				data: {
					pageNum: this.page,
					pageSize: this.pageSize
				},
					success: (res) => {
						if (res.data.code === 200) {
							this.goodsList = this.goodsList.concat(res.data.data.records)
							this.totalPage = res.data.data.pages
							if (this.page >= this.totalPage) {
								this.hasMore = false
							}
						}
					},
					complete: () => {
						uni.stopPullDownRefresh()
					}
				})
			},
			goSearch() {
				uni.navigateTo({ url: '/pages/search/search' })
			},
			goDetail(goodsId) {
				if (goodsId) {
					uni.navigateTo({ url: '/pages/detail/detail?goodsId=' + goodsId })
				}
			}
		}
	}
</script>

<style>
	.container {
		padding: 20rpx;
		background-color: #f5f5f5;
	}

	.search-bar {
		display: flex;
		align-items: center;
		background-color: #fff;
		border-radius: 30rpx;
		padding: 16rpx 24rpx;
		margin-bottom: 20rpx;
	}

	.search-text {
		margin-left: 12rpx;
		color: #999;
		font-size: 28rpx;
	}

	.banner {
		width: 100%;
		height: 300rpx;
		border-radius: 16rpx;
		overflow: hidden;
		margin-bottom: 20rpx;
	}

	.banner-img {
		width: 100%;
		height: 300rpx;
		border-radius: 16rpx;
	}

	.goods-list {
		display: flex;
		flex-wrap: wrap;
		justify-content: space-between;
	}

	.goods-item {
		width: 48%;
		background-color: #fff;
		border-radius: 16rpx;
		overflow: hidden;
		margin-bottom: 20rpx;
	}

	.goods-img {
		width: 100%;
		height: 320rpx;
	}

	.goods-info {
		padding: 16rpx;
	}

	.goods-name {
		font-size: 26rpx;
		color: #333;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
		display: block;
	}

	.goods-price {
		font-size: 32rpx;
		color: #f7889a;
		font-weight: bold;
		display: block;
		margin-top: 10rpx;
	}

	.load-more {
		text-align: center;
		padding: 20rpx;
		color: #999;
		font-size: 26rpx;
	}
</style>
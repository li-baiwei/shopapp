<template>
	<view class="container">
		<view class="search-box">
			<input class="search-input" v-model="keyword" placeholder="请输入商品关键词" placeholder-class="placeholder" @confirm="doSearch" confirm-type="search" />
			<button class="search-btn" @click="doSearch">搜索</button>
		</view>

		<view class="goods-list" v-if="goodsList.length > 0">
			<view class="goods-item" v-for="(item, index) in goodsList" :key="index" @click="goDetail(item.goodsId)">
				<image class="goods-img" :src="item.image" mode="aspectFill"></image>
				<view class="goods-info">
					<text class="goods-name">{{ item.goodsName }}</text>
					<text class="goods-price">¥{{ item.price }}</text>
				</view>
			</view>
		</view>

		<view class="empty" v-else-if="searched">
			<text>没有找到相关商品</text>
		</view>

		<view class="load-more" v-if="hasMore && goodsList.length > 0">
			<text>上拉加载更多...</text>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				keyword: '',
				goodsList: [],
				page: 1,
				pageSize: 10,
				totalPage: 1,
				hasMore: true,
				searched: false
			}
		},
		onReachBottom() {
			if (this.page < this.totalPage) {
				this.page++
				this.doSearch()
			} else {
				this.hasMore = false
			}
		},
		methods: {
			doSearch() {
				if (!this.keyword.trim()) {
					uni.showToast({ title: '请输入搜索关键词', icon: 'none' })
					return
				}
				if (this.page === 1) {
					this.goodsList = []
					this.hasMore = true
				}
				uni.request({
					url: BASE_URL + '/goods/findByKey',
					method: 'GET',
					data: { key: this.keyword.trim(), pageNum: this.page, pageSize: this.pageSize },
					success: (res) => {
						if (res.data.code === 200) {
							const data = res.data.data
							if (this.page === 1) {
								this.goodsList = data.records || []
							} else {
								this.goodsList = this.goodsList.concat(data.records || [])
							}
							this.totalPage = data.pages || 1
							this.searched = true
							if (this.page >= this.totalPage) {
								this.hasMore = false
							}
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
		padding: 20rpx;
		background-color: #f5f5f5;
	}

	.search-box {
		display: flex;
		align-items: center;
		background-color: #fff;
		border-radius: 40rpx;
		padding: 10rpx 20rpx;
		margin-bottom: 20rpx;
	}

	.search-input {
		flex: 1;
		font-size: 28rpx;
		height: 60rpx;
	}

	.placeholder {
		color: #ccc;
	}

	.search-btn {
		background-color: #f7889a;
		color: #fff;
		font-size: 26rpx;
		border-radius: 30rpx;
		padding: 0 24rpx;
		height: 60rpx;
		line-height: 60rpx;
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

	.empty {
		text-align: center;
		padding: 100rpx 0;
		color: #999;
		font-size: 28rpx;
	}

	.load-more {
		text-align: center;
		padding: 20rpx;
		color: #999;
		font-size: 26rpx;
	}
</style>
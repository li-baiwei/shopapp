<template>
	<view class="container">
		<!-- 未登录状态 -->
		<view class="not-login" v-if="!isLoggedIn">
			<image class="avatar-default" src="/static/logo.png" mode="aspectFill"></image>
			<text class="login-text">未登录</text>
			<view class="btn-group">
				<button class="btn login-btn" @click="goLogin">登录</button>
				<button class="btn reg-btn" @click="goRegister">注册</button>
			</view>
		</view>

		<!-- 已登录状态 -->
		<view class="logged-in" v-else>
			<view class="user-header">
				<image class="avatar" :src="userInfo.userImg || '/static/logo.png'" mode="aspectFill"></image>
				<text class="username">{{ userInfo.username }}</text>
			</view>
			<view class="menu-list">
				<view class="menu-item" @click="goOrders">
					<text>我的订单</text>
					<text class="arrow">></text>
				</view>
				<view class="menu-item">
					<text>收货地址</text>
					<text class="arrow">></text>
				</view>
				<view class="menu-item">
					<text>关于我们</text>
					<text class="arrow">></text>
				</view>
			</view>
			<button class="logout-btn" @click="logout">退出登录</button>
		</view>
	</view>
</template>

<script>
	const BASE_URL = 'http://localhost:8080'
	export default {
		data() {
			return {
				isLoggedIn: false,
				userInfo: {},
				userId: null
			}
		},
		onShow() {
			this.checkLoginStatus()
		},
		methods: {
		checkLoginStatus() {
			const token = uni.getStorageSync('token')
			if (!token || typeof token !== 'string' || !token.includes('.')) {
				this.isLoggedIn = false
				return
			}
			// 有token则直接调接口获取用户信息，成功则视为已登录
			this.getUserInfo(token)
		},
			getUser() {
				try {
					const token = uni.getStorageSync('token')
					const base64Url = token.split('.')[1]
					const jsonPayload = decodeURIComponent(atob(base64Url).split('').map(function(c) {
						return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
					}).join(''))
					return JSON.parse(jsonPayload).userId
				} catch (e) {
					return null
				}
			},
			getUserId(token) {
				try {
					const base64Url = token.split('.')[1]
					const jsonPayload = decodeURIComponent(atob(base64Url).split('').map(function(c) {
						return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
					}).join(''))
					return JSON.parse(jsonPayload).userId
				} catch (e) {
					return null
				}
			},
		getUserInfo(token) {
			const t = token || uni.getStorageSync('token')
			if (!t) return
			uni.request({
				url: BASE_URL + '/user/findUserInfo',
				method: 'GET',
				header: { 'token': t },
				success: (res) => {
					if (res.data.code === 200) {
						this.userInfo = res.data.data || {}
						this.isLoggedIn = true
					} else {
						// token无效，清除登录状态
						this.isLoggedIn = false
						uni.removeStorageSync('token')
						uni.removeStorageSync('userId')
						uni.removeStorageSync('username')
					}
				},
				fail: () => {
					// 网络失败也清除（可按需保留）
					this.isLoggedIn = false
				}
			})
		},
			goLogin() {
				uni.navigateTo({ url: '/pages/login/login' })
			},
			goRegister() {
				uni.navigateTo({ url: '/pages/register/register' })
			},
			logout() {
				uni.showModal({
					title: '提示',
					content: '确定退出登录吗？',
					success: (res) => {
						if (res.confirm) {
							uni.removeStorageSync('token')
							uni.removeStorageSync('userId')
							uni.removeStorageSync('username')
							this.isLoggedIn = false
							this.userInfo = {}
							uni.showToast({ title: '已退出', icon: 'success' })
						}
					}
				})
			},
		goOrders() {
			uni.navigateTo({ url: '/pages/order/order' })
		}
		}
	}
</script>

<style>
	.container {
		min-height: 100vh;
		background-color: #f5f5f5;
	}

	.not-login {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding-top: 150rpx;
	}

	.avatar-default {
		width: 160rpx;
		height: 160rpx;
		border-radius: 50%;
		margin-bottom: 24rpx;
	}

	.login-text {
		font-size: 34rpx;
		color: #666;
		margin-bottom: 50rpx;
	}

	.btn-group {
		display: flex;
		gap: 30rpx;
	}

	.btn {
		width: 220rpx;
		height: 76rpx;
		line-height: 76rpx;
		border-radius: 38rpx;
		font-size: 30rpx;
	}

	.login-btn {
		background-color: #f7889a;
		color: #fff;
	}

	.reg-btn {
		background-color: #fff;
		color: #f7889a;
		border: 2rpx solid #f7889a;
	}

	.logged-in {
		padding: 30rpx;
	}

	.user-header {
		display: flex;
		align-items: center;
		background-color: #f7889a;
		padding: 40rpx 30rpx;
		border-radius: 20rpx;
		margin-bottom: 30rpx;
	}

	.avatar {
		width: 120rpx;
		height: 120rpx;
		border-radius: 50%;
		margin-right: 24rpx;
	}

	.username {
		font-size: 36rpx;
		color: #fff;
		font-weight: bold;
	}

	.menu-list {
		background-color: #fff;
		border-radius: 16rpx;
		overflow: hidden;
		margin-bottom: 30rpx;
	}

	.menu-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 32rpx 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		font-size: 30rpx;
		color: #333;
	}

	.menu-item:last-child {
		border-bottom: none;
	}

	.arrow {
		color: #ccc;
	}

	.logout-btn {
		background-color: #fff;
		color: #ff4d4f;
		border: 2rpx solid #ff4d4f;
		font-size: 30rpx;
		border-radius: 40rpx;
		margin-top: 20rpx;
	}
</style>
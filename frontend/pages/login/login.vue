<template>
	<view class="container">
		<view class="title">用户登录</view>
		<view class="form">
			<input class="input" v-model="username" placeholder="请输入用户名" placeholder-class="placeholder" />
			<input class="input" v-model="password" type="password" placeholder="请输入密码" placeholder-class="password" />
			<button class="btn" @click="login">登 录</button>
			<view class="link" @click="goRegister">没有账号？去注册</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				username: '',
				password: ''
			}
		},
		methods: {
			login() {
				if (!this.username || !this.password) {
					uni.showToast({ title: '请填写完整信息', icon: 'none' })
					return
				}
				uni.request({
					url: 'http://localhost:8080/user/login',
					method: 'POST',
					header: { 'Content-Type': 'application/json' },
					data: {
						username: this.username,
						password: this.password
					},
				success: (res) => {
						if (res.data.code === 200) {
							// 后端返回 { token, userId, username }，取 token 字段
							const tokenData = res.data.data
							const token = tokenData.token || tokenData
							uni.setStorageSync('token', token)
							uni.setStorageSync('userId', tokenData.userId || '')
							uni.setStorageSync('username', tokenData.username || '')
							uni.showToast({ title: '登录成功', icon: 'success' })
							setTimeout(() => {
								uni.switchTab({ url: '/pages/mine/mine' })
							}, 1500)
						} else {
							uni.showToast({ title: res.data.message || '登录失败', icon: 'none' })
						}
					}
				})
			},
			goRegister() {
				uni.navigateTo({ url: '/pages/register/register' })
			}
		}
	}
</script>

<style>
	.container {
		padding: 60rpx 40rpx;
	}

	.title {
		text-align: center;
		font-size: 44rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 80rpx;
	}

	.form {
		margin-top: 40rpx;
	}

	.input {
		height: 90rpx;
		border-bottom: 2rpx solid #eee;
		font-size: 30rpx;
		margin-bottom: 30rpx;
	}

	.placeholder {
		color: #ccc;
	}

	.btn {
		background-color: #f7889a;
		color: #fff;
		font-size: 32rpx;
		border-radius: 45rpx;
		margin-top: 50rpx;
	}

	.link {
		text-align: center;
		color: #f7889a;
		font-size: 28rpx;
		margin-top: 40rpx;
	}
</style>
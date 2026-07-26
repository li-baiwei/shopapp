<template>
	<view class="container">
		<view class="title">用户注册</view>
		<view class="form">
			<input class="input" v-model="username" placeholder="请输入用户名" placeholder-class="placeholder" />
			<input class="input" v-model="password" type="password" placeholder="请输入密码" placeholder-class="placeholder" />
			<input class="input" v-model="rePassword" type="password" placeholder="请确认密码" placeholder-class="placeholder" />
			<button class="btn" @click="register">注 册</button>
			<view class="link" @click="goLogin">已有账号？去登录</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				username: '',
				password: '',
				rePassword: ''
			}
		},
		methods: {
			register() {
				if (!this.username || !this.password || !this.rePassword) {
					uni.showToast({ title: '请填写完整信息', icon: 'none' })
					return
				}
				if (this.password !== this.rePassword) {
					uni.showToast({ title: '两次密码不一致', icon: 'none' })
					return
				}
				uni.request({
					url: 'http://localhost:8080/user/register',
					method: 'POST',
					header: { 'Content-Type': 'application/json' },
					data: {
						username: this.username,
						password: this.password
					},
					success: (res) => {
						if (res.data.code === 200) {
							uni.showToast({ title: '注册成功', icon: 'success' })
							setTimeout(() => {
								uni.navigateTo({ url: '/pages/login/login' })
							}, 1500)
						} else {
							uni.showToast({ title: res.data.message, icon: 'none' })
						}
					}
				})
			},
			goLogin() {
				uni.navigateTo({ url: '/pages/login/login' })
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
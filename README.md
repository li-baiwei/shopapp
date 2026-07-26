# 在线商城全栈系统

前后端分离的移动端电商系统，覆盖用户注册登录、商品浏览搜索、购物车管理、订单创建与支付取消完整业务闭环。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.2.5 · MyBatis-Plus 3.5.7 · JWT · Redis · Druid |
| 前端 | UniApp Vue3 · 10 页面 |
| 数据库 | MySQL 8.0 · 6 张表 |
| JDK | 24.0.2 |

## 项目结构

```
shopapp-repo/
├── backend/                # Spring Boot 后端
│   ├── src/main/java/      # 37 个 Java 类
│   ├── src/main/resources/ # 配置文件
│   └── pom.xml
├── frontend/               # UniApp 前端
│   ├── pages/              # 10 个页面
│   ├── static/             # 图标资源
│   └── pages.json
├── database/
│   └── shopdb.sql          # 数据库建表脚本
└── README.md
```

## 快速启动

### 1. 数据库

```bash
mysql -u root -p < database/shopdb.sql
```

### 2. 后端

```bash
cd backend
mvn spring-boot:run
```

后端启动在 `http://localhost:8080`

### 3. 前端

用 HBuilderX 打开 `frontend/` 目录，点击「运行」→「运行到浏览器」或「运行到手机」。

## 核心功能

- 用户注册 / 登录（JWT 认证）
- 商品首页 / 分类 / 搜索 / 详情
- 购物车（增删改查、勾选合计）
- 订单（创建、支付、取消、分页列表、详情）
- Redis 缓存（商品详情、列表、轮播图）

## 关键接口

| 接口 | 说明 |
|------|------|
| POST /user/register | 用户注册 |
| POST /user/login | 登录，返回 JWT |
| GET /goods/findAllGoods | 商品分页列表 |
| GET /goods/findById | 商品详情 |
| GET /banner/findBanner | 首页轮播图 |
| POST /cart/addCart | 加入购物车 |
| POST /order/addOrder | 创建订单 |
| GET /order/findOrderByUserId | 订单列表 |
| POST /order/cancelOrder | 取消订单 |

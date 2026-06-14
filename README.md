# 蔬果连连看 (Vegetable and Fruit Connect-the-Dots) 🍎🥦

[![Android Arcade](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

一款基于 Android 开发的精品休闲益智闯关游戏。拥有 200 个精心设计的关卡，采用温馨的暖色调视觉风格，支持 MySQL 数据库账号系统，带给玩家极致的消除体验。

---

## 🌟 核心特性

- **🎮 海量关卡**：内置 **200 个原创关卡**，难度曲线平滑，从 4x4 简单网格逐渐进阶至 10x12 专家级挑战。
- **🎨 暖色调美学**：整体界面采用米黄、暖橙、草绿配色，色彩柔和，为玩家提供舒适的视觉享受。
- **🛡️ 账号安全系统**：
  - 支持手机号注册与登录。
  - 严格的密码校验逻辑（字母+数字组合，长度 > 6位）。
  - 连接 MySQL 数据库，实现用户数据安全存储。
- **🍎 丰富图标库**：包含 **40 种** 精美的蔬菜和水果图标，画面丰富多彩。
- **🧠 智能游戏引擎**：
  - **死锁自动检测**：当棋盘无解时自动洗牌（Shuffle），确保游戏可顺利进行。
  - **路径高亮**：连接成功时显示绿色连线动画（支持最多 2 次转弯）。
  - **评分系统**：根据通关用时统计，给予 1-3 颗星的评价奖励。
- **💾 自动进度保存**：单机进度自动保存至本地，随时随地继续你的挑战之旅。
- **📱 全面屏优化**：沉浸式全屏布局，智能适配各种屏幕比例，确保图标无拉伸。

---

## 🛠️ 技术栈

- **开发环境**：Android Studio
- **编程语言**：Java
- **数据库**：MySQL (通过 JDBC 驱动连接)
- **UI 框架**：XML 布局 + 自定义 View (GameView)
- **构建工具**：Gradle

---

## 🚀 快速开始

### 1. 数据库配置
在你的 MySQL 中运行以下 SQL 脚本初始化数据库：

```sql
CREATE DATABASE fruit_game;
USE fruit_game;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(11) UNIQUE NOT NULL, -- 手机号
    password VARCHAR(50) NOT NULL         -- 强密码
);
```

### 2. 项目配置
1. 克隆仓库：`git clone https://github.com/你的用户名/Vegetable-and-Fruit-Connect-the-Dots.git`
2. 在 Android Studio 中打开项目。
3. 修改 `DatabaseHelper.java` 中的数据库连接地址：
   - **模拟器**：使用 `10.0.2.2`。
   - **真机**：请修改为你电脑在局域网下的 IP 地址。

### 3. 运行
点击 **Run** 按钮，在模拟器或真机上安装 APK。

---

## 📜 规则说明
- 点击两个相同的蔬果图标。
- 两个图标之间的连接路径不能超过 **2 个转弯**。
- 清除屏幕上所有的图标即可过关。
- 用时越短，获得的星星越多！

---

## 🤝 贡献
欢迎提交 Issue 或 Pull Request 来完善这个项目。

## 📄 开源协议
本项目采用 [MIT License](LICENSE) 协议。

# Fruit Connect (蔬果连连看) - Code Wiki

## 1. 项目概述

**项目名称**: Fruit Connect (蔬果连连看)  
**项目类型**: Android 休闲益智游戏  
**编程语言**: Java  
**最低 SDK**: Android 7.0 (API 24)  
**目标 SDK**: Android 14 (API 34)  
**编译 SDK**: API 35

### 核心特性
- 200 个精心设计的关卡，难度从 4x4 逐渐进阶至 10x12
- 40 种精美的蔬菜水果图标
- 支持经典闯关、限时挑战、无尽模式三种游戏模式
- 死锁自动检测与洗牌功能
- 路径高亮动画（最多 2 次转弯）
- 基于时间的评分系统（1-3 星评价）
- 用户账号系统（本地存储）

---

## 2. 项目架构

### 2.1 整体架构图

```
┌─────────────────────────────────────────────────────────────┐
│                     Fruit Connect App                        │
├─────────────────────────────────────────────────────────────┤
│  Activities (UI Layer)                                      │
│  ┌─────────────┬─────────────┬─────────────┬─────────────┐ │
│  │LoginActivity│WelcomeActivity│MainActivity│LevelSelect  │ │
│  └─────────────┴─────────────┴─────────────┴─────────────┘ │
│  ┌─────────────┬─────────────┐                              │
│  │RegisterAct.│ProfileActivity│                             │
│  └─────────────┴─────────────┘                              │
├─────────────────────────────────────────────────────────────┤
│  Core Game Logic (Business Logic Layer)                     │
│  ┌─────────────┬─────────────┬─────────────┐               │
│  │  GameView   │ LevelManager │  GameMode   │               │
│  └─────────────┴─────────────┴─────────────┘               │
├─────────────────────────────────────────────────────────────┤
│  Data Layer                                                  │
│  ┌─────────────────────────────────────────┐                │
│  │        DatabaseHelper (SharedPreferences) │              │
│  └─────────────────────────────────────────┘                │
├─────────────────────────────────────────────────────────────┤
│  Resources                                                  │
│  ┌─────────────┬─────────────┬─────────────┐               │
│  │   layouts   │   drawable  │   values    │               │
│  └─────────────┴─────────────┴─────────────┘               │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 项目目录结构

```
/workspace/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/fruitconnect/
│   │   │   ├── LoginActivity.java         # 登录界面
│   │   │   ├── RegisterActivity.java       # 注册界面
│   │   │   ├── WelcomeActivity.java        # 欢迎主菜单
│   │   │   ├── MainActivity.java           # 游戏主界面
│   │   │   ├── LevelSelectActivity.java     # 关卡选择界面
│   │   │   ├── ProfileActivity.java        # 个人中心
│   │   │   ├── GameView.java               # 游戏核心视图
│   │   │   ├── LevelManager.java           # 关卡管理
│   │   │   ├── GameMode.java               # 游戏模式枚举
│   │   │   └── DatabaseHelper.java          # 数据存储助手
│   │   ├── res/
│   │   │   ├── layout/                     # XML 布局文件
│   │   │   ├── drawable/                   # 可绘制资源
│   │   │   └── values/                      # 字符串/颜色/主题
│   │   └── AndroidManifest.xml             # 应用清单
│   └── build.gradle                        # 应用级构建配置
├── build.gradle                            # 项目级构建配置
├── settings.gradle                         # 项目设置
└── gradle.properties                       # Gradle 配置
```

---

## 3. Activity 组件详解

### 3.1 Activity 清单与跳转流程

| Activity | 启动模式 | 描述 | 可跳转至 |
|----------|---------|------|----------|
| LoginActivity | MAIN LAUNCHER | 登录入口 | RegisterActivity, WelcomeActivity |
| RegisterActivity | 标准 | 注册账号 | LoginActivity |
| WelcomeActivity | 标准 | 主菜单 | LoginActivity, LevelSelectActivity, ProfileActivity, MainActivity |
| LevelSelectActivity | 标准 | 关卡选择 | MainActivity |
| MainActivity | 标准 | 游戏主界面 | WelcomeActivity |
| ProfileActivity | 标准 | 个人中心 | LoginActivity |

### 3.2 Activity 详细说明

#### LoginActivity
**文件**: `LoginActivity.java`  
**功能**: 用户登录验证

**核心组件**:
- `usernameEditText` - 手机号输入框
- `passwordEditText` - 密码输入框
- `loginButton` - 登录按钮
- `goToRegisterText` - 注册入口链接

**关键方法**:
```java
loginButton.setOnClickListener()  // 验证登录，调用 DatabaseHelper.login()
```

---

#### WelcomeActivity
**文件**: `WelcomeActivity.java`  
**功能**: 游戏主菜单，提供模式选择

**核心组件**:
- `startButton` - 开始闯关（从已解锁关卡开始）
- `timeAttackButton` - 限时挑战模式
- `endlessButton` - 无尽模式
- `levelSelectButton` - 关卡选择
- `profileButton` - 个人中心
- `exitButton` - 退出游戏

**关键方法**:
```java
startGame(int level, GameMode mode)  // 启动游戏 intent
```

---

#### MainActivity
**文件**: `MainActivity.java`  
**功能**: 游戏主界面，负责游戏流程控制

**核心组件**:
- `gameView` - 游戏视图 (GameView)
- `scoreTextView` - 得分显示
- `timerTextView` - 计时器显示
- `pauseButton` - 暂停按钮
- `hintButton` - 提示按钮
- `shuffleButton` - 洗牌按钮

**游戏流程**:
1. 初始化游戏配置（根据关卡和模式）
2. 启动计时器
3. 处理游戏事件（得分、通关、游戏结束）
4. 支持暂停/恢复功能

---

#### LevelSelectActivity
**文件**: `LevelSelectActivity.java`  
**功能**: 关卡选择界面（200 个关卡网格）

**核心组件**:
- `GridView` - 6 列关卡网格
- 动态计算按钮尺寸适配屏幕

**关键逻辑**:
```java
// 根据解锁状态显示不同样式
if (level <= unlockedLevel) {
    btn.setBackgroundResource(R.drawable.bg_level_unlocked);  // 可点击
} else {
    btn.setBackgroundResource(R.drawable.bg_level_locked);    // 锁定
}
```

---

#### ProfileActivity
**文件**: `ProfileActivity.java`  
**功能**: 用户个人中心

**核心功能**:
- 查看当前账号
- 修改昵称
- 修改密码
- 切换账号

---

#### RegisterActivity
**文件**: `RegisterActivity.java`  
**功能**: 用户注册

**输入校验**:
- 手机号: `^1[3-9]\d{9}$` (11位，以1开头)
- 密码: `^(?=.*[A-Za-z])(?=.*\d).{7,}$` (字母+数字，大于6位)
- 两次密码一致性校验

---

## 4. 核心类与函数说明

### 4.1 GameView
**文件**: `GameView.java`  
**功能**: 游戏核心视图，处理游戏逻辑和渲染

**成员变量**:
| 变量 | 类型 | 描述 |
|------|------|------|
| `grid` | `int[][]` | 游戏网格，0 表示空，非 0 表示水果类型 |
| `ROWS` | `int` | 行数 |
| `COLS` | `int` | 列数 |
| `selectedPoint` | `Point` | 当前选中的格子坐标 |
| `connectionPath` | `List<Point>` | 连接路径，用于绘制高亮线 |
| `fruitEmojis` | `String[]` | 40 种水果/蔬菜 emoji 数组 |
| `isPaused` | `boolean` | 暂停状态 |
| `isEndlessMode` | `boolean` | 无尽模式标志 |
| `score` | `int` | 当前得分 |

**核心方法**:

| 方法 | 描述 |
|------|------|
| `initGame(int r, int c, int types)` | 初始化游戏网格，r 行 c 列，types 种水果 |
| `onTouchEvent(MotionEvent)` | 处理触摸事件，选择水果并检查匹配 |
| `getConnectPath(Point p1, Point p2)` | 获取两点之间的连接路径 |
| `shuffle()` | 当无解时打乱剩余水果 |
| `showHint()` | 显示提示（高亮一个可连接的对） |
| `findMatch()` | 查找任意可连接的一对水果 |
| `isGameCleared()` | 判断是否已清除所有水果 |

**路径算法** (最多 2 次转弯):
```java
getConnectPath() -> checkLinePath()      // 直线连接
                -> checkOneTurnPath()    // 一次转弯
                -> checkTwoTurnsPath()   // 两次转弯
```

**接口**:
```java
public interface GameListener {
    void onScoreUpdated(int score);      // 得分更新回调
    void onGameCleared();                 // 游戏清除回调
    void onMatchBonus();                  // 匹配成功回调（限时模式加时）
}
```

---

### 4.2 LevelManager
**文件**: `LevelManager.java`  
**功能**: 关卡配置管理和进度保存

**单例模式**: `LevelManager.getInstance()`

**LevelConfig 内部类**:
```java
public static class LevelConfig {
    public int rows;      // 行数
    public int cols;      // 列数
    public int fruitTypes; // 水果种类数
}
```

**难度曲线** (200 关):
| 关卡范围 | 网格大小 | 水果种类 |
|---------|---------|---------|
| 1-20 | 4x4 ~ 4x6 | 4-8 |
| 21-50 | 6x6 ~ 6x8 | 8-12 |
| 51-100 | 8x8 ~ 8x10 | 12-17 |
| 101-200 | 10x10 ~ 10x12 | 18-40 |

**关键方法**:
| 方法 | 描述 |
|------|------|
| `getLevelConfig(int levelIndex)` | 获取指定关卡的配置 |
| `getUnlockedLevel(Context)` | 获取当前用户已解锁的关卡数 |
| `unlockNextLevel(Context, int)` | 解锁下一关 |

**存储**: 使用 SharedPreferences，key 格式为 `GameProgress_{username}`

---

### 4.3 DatabaseHelper
**文件**: `DatabaseHelper.java`  
**功能**: 用户数据管理（本地 SharedPreferences 实现）

**存储键**:
| 键名 | 用途 |
|------|------|
| `LocalUsers` | 用户密码存储 |
| `LocalNicknames` | 用户昵称存储 |
| `UserSession` | 当前登录会话 |

**关键方法**:
| 方法 | 描述 |
|------|------|
| `login(Context, phone, password, callback)` | 异步登录验证 |
| `register(Context, phone, password, nickname, callback)` | 异步注册 |
| `setCurrentUser(Context, phone)` | 设置当前用户 |
| `getCurrentUser(Context)` | 获取当前用户手机号 |
| `getCurrentNickname(Context)` | 获取当前用户昵称 |
| `updateNickname(Context, newNickname)` | 更新昵称 |
| `updatePassword(Context, oldPass, newPass)` | 更新密码 |
| `logout(Context)` | 退出登录 |

---

### 4.4 GameMode
**文件**: `GameMode.java`  
**功能**: 游戏模式枚举

```java
public enum GameMode {
    CLASSIC,      // 经典闯关模式
    TIME_ATTACK,   // 限时挑战模式（60秒）
    ENDLESS        // 无尽模式（120秒，可续命）
}
```

| 模式 | 计时方式 | 通关条件 | 特殊机制 |
|------|---------|---------|---------|
| CLASSIC | 正计时（记录用时） | 清除所有水果 | 根据用时评星 |
| TIME_ATTACK | 倒计时（60秒起） | 尽可能多得分 | 每次匹配+2秒 |
| ENDLESS | 倒计时（120秒起） | 尽可能多得分 | 每次匹配+2秒，消除的水果会重新生成 |

---

## 5. 依赖关系

### 5.1 Gradle 依赖

**应用级 build.gradle**:
```gradle
dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.8.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
}
```

### 5.2 内部模块依赖

```
MainActivity
    ├── GameView (游戏视图)
    ├── LevelManager (关卡管理)
    └── DatabaseHelper (数据管理)

WelcomeActivity
    ├── LevelManager
    └── DatabaseHelper

LevelSelectActivity
    └── LevelManager

LoginActivity
    └── DatabaseHelper

RegisterActivity
    └── DatabaseHelper

ProfileActivity
    └── DatabaseHelper

GameView
    └── DatabaseHelper (获取当前用户)
```

---

## 6. 资源文件

### 6.1 布局文件

| 文件 | 对应 Activity | 描述 |
|------|--------------|------|
| `activity_login.xml` | LoginActivity | 登录界面布局 |
| `activity_register.xml` | RegisterActivity | 注册界面布局 |
| `activity_welcome.xml` | WelcomeActivity | 主菜单界面布局 |
| `activity_main.xml` | MainActivity | 游戏主界面布局 |
| `activity_level_select.xml` | LevelSelectActivity | 关卡选择布局 |
| `activity_profile.xml` | ProfileActivity | 个人中心布局 |

### 6.2 颜色主题

| 颜色名 | 色值 | 用途 |
|--------|------|------|
| `warm_bg` | `#FFFDE7` | 浅米黄背景 |
| `warm_primary` | `#FFB74D` | 暖橙色主色 |
| `warm_primary_dark` | `#F57C00` | 深橙色 |
| `warm_accent` | `#81C784` | 草绿色强调 |
| `text_dark` | `#5D4037` | 巧克力棕文字 |

---

## 7. 运行与构建

### 7.1 环境要求

- **Android Studio**: Arctic Fox 或更高版本
- **JDK**: 1.8 或更高版本
- **Android SDK**: API 35 (CompileSdk)
- **Gradle**: 8.13.2

### 7.2 构建命令

```bash
# 清理并构建 Debug APK
./gradlew clean assembleDebug

# 构建 Release APK
./gradlew assembleRelease
```

### 7.3 运行

1. 在 Android Studio 中打开项目
2. 选择模拟器或连接真机
3. 点击 Run 按钮 (Shift + F10)

### 7.4 配置数据库连接

> **注意**: 当前版本使用本地 SharedPreferences 存储数据。如需连接远程 MySQL，需修改 `DatabaseHelper.java` 中的连接逻辑（目前代码中未实现 JDBC 连接）。

---

## 8. 游戏规则

1. 点击两个相同的蔬果图标
2. 两个图标之间的连接路径**最多允许 2 次转弯**
3. 连接路径上不能有其他图标阻挡
4. 清除屏幕上所有图标即可过关
5. 用时越短，获得的星星越多：
   - 60 秒内: ⭐⭐⭐
   - 120 秒内: ⭐⭐
   - 其他: ⭐

---

## 9. 版本信息

| 项目 | 值 |
|------|-----|
| VersionCode | 1 |
| VersionName | 1.0 |
| ApplicationId | com.example.fruitconnect |

---

*文档生成时间: 2026-06-22*

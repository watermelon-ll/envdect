# 环境异常检测 Android 应用

## 功能概述

这是一个模块化的Android环境异常检测应用，能够检测设备的各种安全风险和环境异常。

## 主要功能

### 1. Mock GPS检测
- 检测当前定位是否来自虚拟定位应用
- 支持Android S (API 31)及以上版本的新API
- 兼容旧版本Android系统
- 实时位置更新检测

### 2. Root环境检测
- 检测设备是否已Root
- 多种检测方法：
  - su文件检测
  - Root管理应用检测
  - su命令执行检测
  - 系统属性检测
  - Build标签检测

### 3. Xposed环境检测
- 检测设备是否安装了Xposed框架
- 支持检测多种Xposed变体：
  - 原版Xposed
  - EdXposed
  - LSPosed
  - 其他Hook框架

### 4. 位置信息检测
- **多种定位方式**: GPS、网络定位、被动定位
- **基站定位信息**: 运营商、网络类型、基站信号强度
- **WiFi定位信息**: WiFi状态、SSID、信号强度、MAC地址
- **定位提供者分析**: 显示所有可用提供者及其状态
- **位置对比分析**: 自动计算不同定位方式的差异
- **Mock位置检测**: 检测虚拟定位状态
- **扩展位置数据**: 海拔、速度、方向等信息

### 5. 设备信息获取
- 设备型号 (Model)
- 设备品牌 (Brand)
- IMEI (需要权限)
- Android ID
- 设备序列号
- 设备唯一标识符 (DUI)
- 详细硬件信息

## 技术特点

### 模块化架构
- 基于`BaseDetector`抽象类的统一检测接口
- 每个检测功能独立模块，便于扩展和维护
- `DetectionManager`统一管理所有检测器

### 现代化UI设计
- Material Design风格
- 卡片式布局展示检测结果
- 颜色编码状态指示：
  - 绿色：正常
  - 红色：异常/风险
  - 蓝色：信息展示
- 下拉刷新支持
- 悬浮按钮快速刷新

### 权限管理
- 动态权限请求
- 优雅的权限缺失处理
- 部分权限缺失时仍可进行其他检测

## 权限说明

- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`: 用于GPS和位置检测
- `READ_PHONE_STATE`: 用于获取IMEI、基站信息等设备信息
- `ACCESS_WIFI_STATE`: 用于获取WiFi状态和连接信息
- `ACCESS_NETWORK_STATE`: 用于检查网络连接状态
- `INTERNET`: 用于网络相关检测（预留）

## 使用方法

1. 安装应用后首次启动会请求必要权限
2. 主界面自动开始检测
3. 可通过下拉刷新或点击悬浮按钮重新检测
4. 点击检测结果卡片查看详细信息

## 开发说明

### 项目结构
```
com.watermelon.envdect/
├── detector/              # 检测模块
│   ├── BaseDetector.java     # 检测器基类
│   ├── DetectionResult.java  # 检测结果数据类
│   ├── DetectionManager.java # 检测管理器
│   ├── MockGpsDetector.java  # Mock GPS检测
│   ├── RootDetector.java     # Root检测
│   ├── XposedDetector.java   # Xposed检测
│   ├── LocationDetector.java # 位置信息检测
│   └── DeviceInfoDetector.java # 设备信息检测
├── adapter/               # UI适配器
│   └── DetectionResultAdapter.java
└── MainActivity.java      # 主界面
```

### 扩展新检测功能
1. 继承`BaseDetector`类
2. 实现`detect()`和`getDetectorName()`方法
3. 在`DetectionManager`中注册新检测器

## 编译要求

- Android Studio 2022.1+
- Gradle 7.0+
- compileSdk 36
- minSdk 24
- targetSdk 36

## Android 10+ 兼容性

从Android 10 (API 29)开始，系统限制对IMEI和设备序列号的访问。如果看到以下信息，这是正常的系统行为：

```
IMEI: Android 10+系统限制访问
序列号: Android 10+系统限制访问
```

应用会明确标识出无法获取的信息，不会影响其他检测功能的正常使用。

## 注意事项

1. 某些检测功能可能在模拟器中无法正常工作
2. Root和Xposed检测可能存在误报，建议结合多种方法判断
3. **Android 10+系统**: IMEI和序列号无法获取是正常现象，应用会明确标识
4. 设备信息获取受Android版本限制，高版本系统部分信息可能无法获取
5. 应用仅用于安全检测，请勿用于恶意目的

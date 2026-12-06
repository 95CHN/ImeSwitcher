# 切换输入法

HyperOS 3 / Miuix 风格的极简输入法切换工具：点按控制中心「输入法」磁贴，直接打开系统原生输入法选择器。

## 功能

- 点按磁贴弹出系统输入法选择器，App 在后台或被清理后同样有效
- 长按磁贴打开应用主界面
- 应用不出现在最近任务中
- 无需 root 或 Shizuku，不申请额外权限

## 兼容性

- Android 8.0（API 26）及以上
- 已在 Xiaomi 14 / HyperOS 3 / Android 16 上验证

## 构建

需要 JDK 17 与 Android SDK（compileSdk 37.2）。

```bash
./gradlew assembleRelease      # macOS / Linux
gradlew.bat assembleRelease    # Windows
```

签名文件 `sign/imeswitch.p12` 与密码配置 `local.properties` 均为本地文件，不包含在仓库中。

## 下载

前往 [Releases](https://github.com/95CHN/ImeSwitcher/releases) 下载 APK。

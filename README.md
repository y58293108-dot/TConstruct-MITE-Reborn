# Tinkers' Construct MITE (`TConstruct-MITE` v1.7.0 开源工程仓库)

适配 **Minecraft 1.6.4-MITE (MITE 196)** 与 **FishModLoader (`FML >= 3.4.0`, Java 17)** 的匠魂独立本体完整开源代码仓库。

## 1. 开源许可证 (MIT License)
- 原作 Tinkers' Construct & Mantle 版权归属：`Copyright (c) SlimeKnights (boni, KnightMiner, mDiyo, fuj1n, ProgWML6, Sunstrike, Pillbox, Alexbegt)`。
- 本工程全部 80 个 Java 源文件与配置文件均以 **MIT License** 开源（详见根目录 `LICENSE`），与附属模组 `ConArm-MITE` 的 **GNU LGPL v3.0-or-later** 完全双向兼容，绝不限制用户对附属护甲库进行任何修改、重新链接组合或逆向调试。

## 2. 标准源码目录结构
- `src/main/java/slimeknights/tconstruct/mite/`：匠魂本体全部 Java 17 源码（`common`、`client`、`lib`、`compat/emi`、`mixin`）
- `src/main/java/port/tconstruct/`：兼容暮色森林 `twilight_mite` 启动字节码校验的轻量桥接接口
- `src/main/resources/`：`fml.mod.json`、`tconstruct.mixins.json`、`LICENSE_MIT.txt`、双大小写 `zh_cn.lang` / `zh_CN.lang` 全中文汉化及全套 PNG 贴图与流体 `.mcmeta` 动画配置
- `src/compileStubs/java/`：仅用于编译期的可选外部 API 声明桩（EMI / LWJGL / GlacierCreativeTabs），不会打包进产物 JAR
- `build.gradle` / `settings.gradle`：标准 Gradle 构建配置
- `build_jar.sh` / `build_jar.bat`：免 Gradle 的纯 JDK 17 一键编译打包脚本

## 3. 本地编译步骤（JDK 17）
1. 将本地游戏环境中的 `1.6.4-MITE.jar` 与 `FishModLoader-v3.4.2.jar` 复制到 `libs/` 目录下；
2. 执行 `./build_jar.sh`（Linux / macOS / Termux）、`build_jar.bat`（Windows）或 `gradle jar`；
3. 生成的可运行模组位于 `build/libs/TConstruct-MITE-1.7.0.jar`。

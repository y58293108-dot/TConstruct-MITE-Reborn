# TConstruct-MITE-Reborn (匠魂 MITE 重制独立版 `v1.7.1`)

面向 **Minecraft 1.6.4-MITE (MITE 196)** 与 **FishModLoader (`FML >= 3.4.0`, Java 17)**（支持 PC 及 Android Fold Craft Launcher / `Holy-GL4ES`）重制适配的匠魂独立本体开源仓库。

- **本仓库地址**：<https://github.com/y58293108-dot/TConstruct-MITE-Reborn>
- **配套匠魂护甲独立附属仓库**：[ConstructsArmory-MITE-Reborn](https://github.com/y58293108-dot/ConstructsArmory-MITE-Reborn)（`GNU LGPL v3.0-or-later`）

## 核心特性
- **MITE 196 原版深度对齐**：原版金属 1:1 白板属性对齐、彻底移除石头工具与石部件、木质工具严格仅保留 **木棍棒** 与 **木铲**（原木制作木部件时自动按树种返还剩余木板且优先消耗散装木板）、100% 封禁一切原版附魔。
- **2000°C 可放置无限炽焱熔岩 & 高阶合金体系**：支持 7 种 MITE 金属桶盛装与落地放置 15 级发光的 `2000°C` **炽焱熔岩**（空金属桶右键不消源方块无限盛取 / `Ctrl + 右键` 移除源方块 / `2×2` 与 `1×3` 无限熔岩池），解锁秘银及以上高阶合金与屠龙前泰坦金路线。
- **高难特殊版暮色森林动态联动 & 60 FPS 3D 浇铸凝固动画**：自动检测高难特殊版暮色森林动态调整合金等级（最高 `15.0 级`），配备全高亮流体贴图二阶段 3D 浇铸流淌与冷却凝固显形动画及 MITE EMI 全工序配方支持。

## 开源许可 (MIT License)
- 原作 Tinkers' Construct & Mantle 版权归属：`Copyright (c) SlimeKnights (boni, KnightMiner, mDiyo, fuj1n, ProgWML6, Sunstrike, Pillbox, Alexbegt)`，遵循 **MIT License**（详见 `LICENSE`）。

## 本地编译（JDK 17）
将 `1.6.4-MITE.jar` 与 `FishModLoader-v3.4.2.jar` 放入 `libs/` 目录，运行 `./build_jar.sh`（或 Windows 下 `build_jar.bat` / `gradle jar`），输出位于 `build/libs/TConstruct-MITE-1.7.1.jar`。

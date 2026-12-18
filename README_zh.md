# 儿童虚拟书房（Kids Virtual Study）

【PICO Space Program 参赛作品】《儿童虚拟书房》把书架搬进空间：孩子在主窗口挑选书籍，完成 12 项阅读任务并记录发现，家长陪同勾选后一键生成亲子阅读报告；左右子窗口分别承载报告与可选的 AI 故事识别，构成选书—阅读—记录—分享的完整闭环。

> 在空间里选书、完成阅读任务、记录发现，生成亲子阅读报告。

![海报](docs/assets/poster.png)

## 功能闭环

- 书架台账：4 本示例书籍，可切换选择
- 12 项阅读任务：亲子勾选、记录发现与喜爱程度
- 一键生成阅读报告：左子窗口展示，可复制分享
- 右子窗口 AI 故事识别：可选填 Key，无 Key 时亲子勾选照常完成
- 保留 PICO Spatial 多窗口与预打包空间场景 bundle（轻量界面）

## 示例内容

- 示例 1：《小王子》（绘本故事，儿童书房 · 故事书架）
- 示例 2：《昆虫记》（自然科普，儿童书房 · 科普书架）
- 示例 3：《唐诗三百首》（诗歌朗读，儿童书房 · 诗歌角）
- 示例 4：《海底两万里》（冒险小说，儿童书房 · 冒险书架）

## 构建

- 包名：`com.benbenda.kidsvirtualstudy`
- 基于 PICO Spatial SDK 多窗口工程改造，保留预打包空间场景 bundle 与轻量界面。
- GitHub Actions：推送后自动构建 Debug APK，并运行模拟器预览截图（见 `.github/workflows/`）。
- 本地：用 Android Studio 打开工程，或运行 `./gradlew :app:assembleDebug`。

## 隐私说明

AI 功能为可选：API Key 仅由使用者在设备上现场输入、只放内存，不写入仓库、不落盘；无 Key 或无网时，亲子勾选照常完成全部流程。

## 截图与材料

- 图标：`docs/assets/icon.png`
- 海报：`docs/assets/poster.png`
- 界面截图（材料图）：`docs/assets/screenshot-1.png`、`docs/assets/screenshot-2.png`
- 提交材料草稿：`docs/submission.md`（待作者确认后再提交，未自动提交）


## 最终完美版（V1.0.1 备用分支 perfect/final-v1）

![Poster](docs/assets/poster.jpg)

- 完成进度条与百分比、2560x1440 海报/截图、1024x1024 图标（docs/assets/）。
- 预打包 bundle（约 11 MB），无编辑器依赖，克隆即可构建；CI 构建前校验 bundle 且确认无 editor-asset。
- 方案与重交记录见 [docs/PERFECT_PLAN.md](docs/PERFECT_PLAN.md)。

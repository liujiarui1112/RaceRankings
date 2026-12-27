# 竞速排行榜 · RaceRankings

**1.0.2** · Minecraft Java 26.2 · Paper · Java 25

读取 RaceClock 的个人最好成绩，按项目和名次在计分板侧栏轮播。

[下载本版](https://github.com/liujiarui1112/RaceRankings/releases/tag/v1.0.2) · [全部版本](https://github.com/liujiarui1112/RaceRankings/releases) · [更新记录](CHANGELOG.md) · [SHA-256](SHA256SUMS.txt)

[说明文档](docs/README.md) · [安装手册（Word）](https://github.com/liujiarui1112/RaceRankings/releases/download/v1.0.2/RaceRankings-1.0.2-guide.docx)

## 本版内容

轮播三种竞速的个人最好成绩，支持紧凑字体和原版侧栏。

| 文件 | 用途 |
| --- | --- |
| [RaceRankings-1.0.2-paper26.2.jar](https://github.com/liujiarui1112/RaceRankings/releases/download/v1.0.2/RaceRankings-1.0.2-paper26.2.jar) | 服务端插件 |
| [RaceClock-1.x-HUD-mc26.2.zip](https://github.com/liujiarui1112/RaceRankings/releases/download/v1.0.2/RaceClock-1.x-HUD-mc26.2.zip) | 可选的客户端界面包 |

## 快速开始

停服后把 JAR 放入 Paper 的 `plugins/` 目录，启动服务端。升级时先备份数据目录，移走同名旧版，只保留一份 JAR。

搭配 RaceClock 1.x 使用。没有紧凑字体包时将 `compact` 设为 `false`。RaceClock 2.x 已包含排行功能，使用整合版时请移走这个独立插件。

可选的界面 ZIP 请原样放进客户端 `resourcepacks/` 并启用。只含界面资源，不含音乐。竞速的组合包已包含羊毛比分牌，无需重复启用。

## 安装

1. 停服后用 `RaceRankings-1.0.2-paper26.2.jar` 替换 `plugins/` 里的旧版 RaceRankings，再启动子服。排行榜读取 `plugins/RaceClock/best-times.json`。
2. 下载本页随附的 HUD 界面包，放入客户端 `resourcepacks/` 并启用。
3. 将 Minecraft 界面尺寸设为「自动」。紧凑侧栏约半个物品栏宽，小字沿用聊天栏像素字形。编号为黄色，成绩为亮蓝色。名字列可显示 23 个大写英文字母，赛事标题上下都有留白。

## 轮播和成绩

每页最多十条，依次显示第 1–10 名、第 11–20 名等。每页停留 10 秒，播完一个项目才切换。飞行大赛、冰船狂飙、跑酷王国按此顺序循环。

各项目按个人最好用时从快到慢排列。同成绩者按取得成绩的先后排序。三列分别是排名、玩家名称和成绩，用时格式为 `MM:SS:mmm`。新成绩在对应项目下一次轮播时显示。

## 字体和原版侧栏

`plugins/RaceRankings/config.yml` 的 `compact` 默认为 `true`，玩家需启用更新后的合并包。若有玩家未安装资源包，可将 `compact` 改为 `false` 并重启子服，统一使用原版字号。特别长的用时、排名或非标准玩家名也会用原版字号显示完整内容。

插件运行时使用右侧侧栏。停用时会恢复它接管前仍存在的侧栏。计时器仍显示在屏幕顶部，和右侧排行榜可同时观看。

## 构建

用 Java 25 和 Maven 执行 `mvn clean verify`。用 `tools/build_pack.py` 指定原合并资源包、输出 ZIP 和 Minecraft 26.2 客户端的 `minecraft/font/unifont.zip` 资源，即可构建新版合并包。英数字由客户端原版 `minecraft:font/ascii.png` 提供，缩放后的中文列名与标题使用游戏自带 Unifont 字形，许可位于 ZIP 的 `licenses/` 下。

[仙建 Minecraft 项目目录](https://github.com/liujiarui1112/XAUAT-mod)

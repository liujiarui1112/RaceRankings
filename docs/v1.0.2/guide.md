# 竞速排行榜 RaceRankings 1.0.2

> 原手册中的文件名沿用当时的打包方式。安装时请以本版发布页的文件为准，公开的界面包不含音乐。


在 Minecraft 原版右侧记分板显示飞行大赛、冰船狂飙和跑酷王国的个人最好成绩。适用于 XAUAT_TJ 的 Paper 26.2 和 Java 25。

## 安装

1. 停服后用 `RaceRankings-1.0.2-paper26.2.jar` 替换 `plugins/` 里的旧版 RaceRankings，再启动子服。排行榜读取 `plugins/RaceClock/best-times.json`。
2. 从桌面「竞速计时 RaceClock 1.0.1」文件夹取用更新后的 `RaceClock-1.0.0-WoolClash-resourcepack-mc26.2.zip`。客户端覆盖原同名包，再重新启用。该包包括排行榜紧凑字体、原有霓虹计时器、羊毛争夺比分牌和音乐。
3. 将 Minecraft 界面尺寸设为「自动」。紧凑侧栏约半个物品栏宽，小字沿用聊天栏像素字形。编号为黄色，成绩为亮蓝色。名字列可显示 23 个大写英文字母，赛事标题上下都有留白。

## 轮播和成绩

每页最多十条，依次显示第 1–10 名、第 11–20 名等。每页停留 10 秒，播完一个项目才切换。飞行大赛、冰船狂飙、跑酷王国按此顺序循环。

各项目按个人最好用时从快到慢排列。同成绩者按取得成绩的先后排序。三列分别是排名、玩家名称和成绩，用时格式为 `MM:SS:mmm`。新成绩在对应项目下一次轮播时显示。

## 字体和原版侧栏

`plugins/RaceRankings/config.yml` 的 `compact` 默认为 `true`，玩家需启用更新后的合并包。若有玩家未安装资源包，可将 `compact` 改为 `false` 并重启子服，统一使用原版字号。特别长的用时、排名或非标准玩家名也会用原版字号显示完整内容。

插件运行时使用右侧侧栏。停用时会恢复它接管前仍存在的侧栏。计时器仍显示在屏幕顶部，和右侧排行榜可同时观看。

## 构建

用 Java 25 和 Maven 执行 `mvn clean verify`。用 `tools/build_pack.py` 指定原合并资源包、输出 ZIP 和 Minecraft 26.2 客户端的 `minecraft/font/unifont.zip` 资源，即可构建新版合并包。英数字由客户端原版 `minecraft:font/ascii.png` 提供，缩放后的中文列名与标题使用游戏自带 Unifont 字形，许可位于 ZIP 的 `licenses/` 下。

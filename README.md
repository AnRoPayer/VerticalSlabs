# 竖半砖 · Vertical Slabs

**[下载竖半砖 JAR · Minecraft 1.21.1 / NeoForge](https://github.com/AnRoPayer/VerticalSlabs/releases/download/v1.0.2/verticalslabs-neoforge-1.21.1-1.0.2.jar)**　·　[所有版本](https://github.com/AnRoPayer/VerticalSlabs/releases)　·　[源码](https://github.com/AnRoPayer/VerticalSlabs/tree/v1.0.2)

用手里的普通半砖砌半格厚的墙。主手照常铺地，副手把半砖立起来。无需新物品、配方、按键或模式切换。

<img src="src/main/resources/verticalslabs.png" alt="竖半砖模组图标" width="180">

## 安装

使用 Minecraft Java 版 1.21.1、NeoForge 21.1.190 或更高的 21.1.x 版本及 Java 21。
把上方下载的 JAR 放进游戏实例的 `mods` 文件夹。联机时服务端和每个客户端都要安装相同版本。

当安装我尚未发布/开源的mod“太初之梦”（`metaomni_cmd`）时，独立版静默跳过全部注入，由主体提供功能。
请使用内置竖半砖的主体版本。旧版主体也会触发让位。

**第一次安装、升级或移除前请备份世界。** 缺少提供竖半砖状态的模组时，已放置的竖半砖可能恢复成水平半砖。

## 试着砌一面墙

1. 主手留空，副手拿普通半砖。点墙面会贴墙放置，点地面或天花板时，靠哪条边就占据哪一侧。正中心按视线选择远侧。
2. 点竖半砖顶面继续向上砌。副手拿同材质半砖点朝向空侧的内平面，即可补成双半砖。
3. 换回主手，在墙顶铺水平半砖。潜行仍保留原版交互。主手或方块已处理右键时，副手不会抢先使用。

横竖或不同材质无法同格合并。支持含水、结构旋转和镜像。支持原版全部 60 种半砖，以及直接使用标准 SlabBlock 的常规材质。自定义子类、特殊模型和渲染模组可能需要单独适配。

### 结构与命令

`metaomni_vertical` 表示留空的一侧，可用 `north`、`east`、`south`、`west`。下面在东侧两格放置北实南空的石砖半砖。

```mcfunction
/setblock ~2 ~ ~ minecraft:stone_brick_slab[type=bottom,metaomni_vertical=south,waterlogged=false]
```

`none` 保持水平。上半砖和双半砖忽略方向。若需对特定材质关闭副手竖放，在客户端和服务端设置相同的 JVM 参数，例如 `-Dmetaomni_cmd.verticalSlabExclusions=example:one_slab,example:two_slab`。

## 构建和许可

安装 JDK 21，在项目根目录运行 Windows 的 `gradlew.bat build` 或 Linux/macOS 的 `./gradlew build`。产物位于 `build/libs/`。

© 2026 AnRoPayer · [竖半砖非商业源码共享许可 1.0](LICENSE)。允许非商业免费转载，须保留署名、许可及源码链接。分发集成本代码的衍生模组时，须按相同条款公开整个衍生模组的对应源码。原样收录独立 JAR 不要求其他独立模组公开源码。太初之梦主体不在本许可范围内。

## English

[Download for NeoForge 1.21.1](https://github.com/AnRoPayer/VerticalSlabs/releases/download/v1.0.2/verticalslabs-neoforge-1.21.1-1.0.2.jar). Install on both client and server. Keep your main hand empty and place a slab with your off hand. Click a wall to attach it, or aim near a floor edge to choose the solid half. Click the inner face with a matching slab to complete the block. Back up your world before removing the mod. All standalone injections are skipped when `metaomni_cmd` is present.

Source available for noncommercial use. See [LICENSE](LICENSE) for redistribution and source sharing requirements.

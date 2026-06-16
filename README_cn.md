# guardian

[English](README.md) | **中文**

一个供技术 Minecraft 玩家使用的，储存着 Minecraft 源代码历史的仓库

使用魔改版的 [monument](https://github.com/Fallen-Breath/monument) 工具生成 ([上游仓库](https://github.com/skyrising/monument))

## 反混淆表

本仓库使用多种反混淆表来反编译 Minecraft 代码，包括：

- [mojmap](https://zh.minecraft.wiki/w/%E6%B7%B7%E6%B7%86%E6%98%A0%E5%B0%84%E8%A1%A8)，来自 Mojang 的官方反混淆表
- [parchment](https://parchmentmc.org/)，在 mojmap 的基础上提供了额外的参数命名及注释
- [yarn](https://github.com/FabricMC/yarn)，一个自由的 Minecraft 反混淆表，任何人都可以免费使用
- [legacy-yarn](https://github.com/Legacy-Fabric/yarn)，适用于旧版本 Minecraft 的 yarn 实现
- [feather-gen1](https://github.com/OrnitheMC/feather/tree/gen1)，适用于旧版本 Minecraft 的反混淆表
- [feather-gen2](https://github.com/OrnitheMC/feather/tree/gen2)，适用于旧版本 Minecraft 的反混淆表

## 分支

| 分支                        | 反混淆表               | 版本范围             | 覆盖范围     | 使用场景                          |
|---------------------------|--------------------|------------------|----------|-------------------------------|
| `mojmap/vineflower`       | mojmap             | 1.14.4 ~ 最新版本    | 快照 + 正式版 | 看看快照改了啥；查看代码实现的变更历史           |
| `parchment/vineflower`    | mojmap + parchment | 1.16.5 ~ 1.21.11 | 大部分正式版   | 阅读代码，比 mojmap 多了变量命名等         |
| `yarn/vineflower`         | yarn               | 1.14 ~ 1.21.11   | 快照 + 正式版 | 阅读代码；Mod 制作参照；无需顾虑 mojmap 的拘束 |
| `legacy-yarn/vineflower`  | legacy-yarn        | 1.3.1 ~ 1.13.2   | 快照 + 正式版 | 阅读/挖掘旧版本的 MC 的代码              |
| `feather-gen1/vineflower` | feather-gen1       | 1.3.1 ~ 1.14.4   | 快照 + 正式版 | 阅读/挖掘旧版本的 MC 的代码              |
| `feather-gen2/vineflower` | feather-gen2       | 1.3.1 ~ 1.14.4   | 快照 + 正式版 | 阅读/挖掘旧版本的 MC 的代码              |

在每个快照发布时，`mojmap/vineflower` 分支会自动更新并推送新快照的代码

除了 `mojmap/vineflower` 分之外，其他分支都是在正式版发布一段时间后手动更新的

## 注意事项

> [!CAUTION]
> **禁止** 把这个仓库里的代码直接全量对外公开发布，这是非常 illegal 的行为，小心被麻将盯上！
>
> 另见：[Minecraft 的最终用户许可协议](https://www.minecraft.net/zh-hans/eula)

同时，也请注意 mojmap 反混淆映射的版权声明（内容来自 [1.21.4 服务端反混淆表](https://piston-data.mojang.com/v1/objects/0b1e60cc509cfb0172573ae56b436c29febbc187/server.txt)）：

> (c) 2020 Microsoft Corporation. These mappings are provided "as-is" and you bear the risk of using them.
> You may copy and use the mappings for development purposes, but you may not redistribute the mappings complete and unmodified.
> Microsoft makes no warranties, express or implied, with respect to the mappings provided here.  
> Use and modification of this document or the source code (in any form) of Minecraft: Java Edition is governed by
> the Minecraft End User License Agreement available at https://account.mojang.com/documents/minecraft_eula.

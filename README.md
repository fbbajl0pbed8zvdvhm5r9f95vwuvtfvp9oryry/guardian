# guardian

**English** | [中文](README_cn.md)

A repository that holds the history of Minecraft source codes for technical Minecraft players

Generated using a modified version of [monument](https://github.com/Fallen-Breath/monument) ([upstream](https://github.com/skyrising/monument))

## Mappings

This repository provides the source code decompiled using various deobfuscation mappings, including:

- [mojmap](https://minecraft.wiki/w/Obfuscation_map), the official mapping from Mojang, published since 1.14.4
- [parchment](https://parchmentmc.org/), providing additional parameter names and javadocs on mojmap
- [yarn](https://github.com/FabricMC/yarn), a libre Minecraft mappings which is free to use for everyone

## Branches

| Branch                    | Mapping            | Since  | Coverage      | Use cases                                                           |
|---------------------------|--------------------|--------|---------------|---------------------------------------------------------------------|
| `mojmap/vineflower`       | mojmap             | 1.14.4 | All versions  | See what's new in snapshots; Reveal implementation history changes  |
| `parchment/vineflower`    | mojmap + parchment | 1.16.5 | Most releases | Code digging with mojmap mapping, with additional javadocs and more |
| `yarn/vineflower`         | yarn               | 1.14   | All versions  | Code digging with yarn mapping; Modding references; Liberty yes     |

The `mojmap/vineflower` branch will be automatically updated on each snapshot releases

Except for the `mojmap/vineflower` branch, the other branches are manually updated some time after a Minecraft release is published

## ATTENTION

> [!CAUTION]
> It's illegal to fully publish codes inside this repository to the outside world. Mojang is watching you!
>
> See also: [Minecraft's EULA](https://www.minecraft.net/en-us/eula)

Please also note the copyright notice for the mojmap deobfuscation mapping (content from the [1.21.4 server mapping](https://piston-data.mojang.com/v1/objects/0b1e60cc509cfb0172573ae56b436c29febbc187/server.txt))

> (c) 2020 Microsoft Corporation. These mappings are provided "as-is" and you bear the risk of using them. 
> You may copy and use the mappings for development purposes, but you may not redistribute the mappings complete and unmodified.
> Microsoft makes no warranties, express or implied, with respect to the mappings provided here.  
> Use and modification of this document or the source code (in any form) of Minecraft: Java Edition is governed by 
> the Minecraft End User License Agreement available at https://account.mojang.com/documents/minecraft_eula.

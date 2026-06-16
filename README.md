# guardian

**English** | [中文](README_cn.md)

A repository that holds the history of Minecraft source codes for technical Minecraft players

Generated using a modified version of [monument](https://github.com/Fallen-Breath/monument) ([upstream](https://github.com/skyrising/monument))

## Mappings

This repository provides the source code decompiled using various deobfuscation mappings, including:

- [mojmap](https://minecraft.wiki/w/Obfuscation_map), the official mapping from Mojang
- [parchment](https://parchmentmc.org/), providing additional parameter names and javadocs on mojmap
- [yarn](https://github.com/FabricMC/yarn), a libre Minecraft mapping which is free to use for everyone
- [legacy-yarn](https://github.com/Legacy-Fabric/yarn), a yarn implementation for legacy Minecraft versions
- [feather-gen1](https://github.com/OrnitheMC/feather/tree/gen1), Minecraft mappings for legacy versions
- [feather-gen2](https://github.com/OrnitheMC/feather/tree/gen2), Minecraft mappings for legacy versions

## Branches

| Branch                    | Mapping            | Version Range    | Coverage             | Use cases                                                          |
|---------------------------|--------------------|------------------|----------------------|--------------------------------------------------------------------|
| `mojmap/vineflower`       | mojmap             | 1.14.4 ~ Latest  | Snapshots + Releases | See what's new in snapshots; Reveal implementation history changes |
| `parchment/vineflower`    | mojmap + parchment | 1.16.5 ~ 1.21.11 | Most releases        | Code reading, with more parameter names than mojmap                |
| `yarn/vineflower`         | yarn               | 1.14 ~ 1.21.11   | Snapshots + Releases | Code reading; Modding references; Free from mojmap restrictions    |
| `legacy-yarn/vineflower`  | legacy-yarn        | 1.3.1 ~ 1.13.2   | Snapshots + Releases | Code digging for older MC versions                                 |
| `feather-gen1/vineflower` | feather-gen1       | 1.3.1 ~ 1.14.4   | Snapshots + Releases | Code digging for older MC versions                                 |
| `feather-gen2/vineflower` | feather-gen2       | 1.3.1 ~ 1.14.4   | Snapshots + Releases | Code digging for older MC versions                                 |

The `mojmap/vineflower` branch will be automatically updated and pushed with new snapshot code on each snapshot release

Except for the `mojmap/vineflower` branch, the other branches are manually updated some time after a release is published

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

package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.map.MapState;
import net.minecraft.item.map.class_90;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class FilledMapItem extends NetworkSyncedItem {
    protected FilledMapItem(int var1) {
        super(var1);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    public static MapState method_3455(short var0, World var1) {
        String var2 = "map_" + var0;
        MapState var3 = (MapState)var1.getOrCreateState(MapState.class, var2);
        if (var3 == null) {
            var3 = new MapState(var2);
            var1.replaceState(var2, var3);
        }

        return var3;
    }

    public MapState getMapState(ItemStack var1, World var2) {
        String var3 = "map_" + var1.getData();
        MapState var4 = (MapState)var2.getOrCreateState(MapState.class, var3);
        if (var4 == null && !var2.isClient) {
            var1.setDamage(var2.getIntState("map"));
            var3 = "map_" + var1.getData();
            var4 = new MapState(var3);
            var4.scale = 3;
            int var5 = 128 * (1 << var4.scale);
            var4.xCenter = Math.round((float)var2.getLevelProperties().getSpawnX() / var5) * var5;
            var4.zCenter = Math.round(var2.getLevelProperties().getSpawnZ() / var5) * var5;
            var4.dimensionId = (byte)var2.dimension.dimensionType;
            var4.markDirty();
            var2.replaceState(var3, var4);
        }

        return var4;
    }

    public void updateColors(World var1, Entity var2, MapState var3) {
        if (var1.dimension.dimensionType == var3.dimensionId && var2 instanceof PlayerEntity) {
            short var4 = 128;
            short var5 = 128;
            int var6 = 1 << var3.scale;
            int var7 = var3.xCenter;
            int var8 = var3.zCenter;
            int var9 = MathHelper.floor(var2.x - var7) / var6 + var4 / 2;
            int var10 = MathHelper.floor(var2.z - var8) / var6 + var5 / 2;
            int var11 = 128 / var6;
            if (var1.dimension.hasNoSkylight) {
                var11 /= 2;
            }

            class_90 var12 = var3.method_4127((PlayerEntity)var2);
            var12.field_4983++;

            for (int var13 = var9 - var11 + 1; var13 < var9 + var11; var13++) {
                if ((var13 & 15) == (var12.field_4983 & 15)) {
                    int var14 = 255;
                    int var15 = 0;
                    double var16 = 0.0;

                    for (int var18 = var10 - var11 - 1; var18 < var10 + var11; var18++) {
                        if (var13 >= 0 && var18 >= -1 && var13 < var4 && var18 < var5) {
                            int var19 = var13 - var9;
                            int var20 = var18 - var10;
                            boolean var21 = var19 * var19 + var20 * var20 > (var11 - 2) * (var11 - 2);
                            int var22 = (var7 / var6 + var13 - var4 / 2) * var6;
                            int var23 = (var8 / var6 + var18 - var5 / 2) * var6;
                            int[] var24 = new int[256];
                            Chunk var25 = var1.getChunkFromPos(var22, var23);
                            if (!var25.isEmpty()) {
                                int var26 = var22 & 15;
                                int var27 = var23 & 15;
                                int var28 = 0;
                                double var29 = 0.0;
                                if (var1.dimension.hasNoSkylight) {
                                    int var31 = var22 + var23 * 231871;
                                    var31 = var31 * var31 * 31287121 + var31 * 11;
                                    if ((var31 >> 20 & 1) == 0) {
                                        var24[Block.DIRT.id] = var24[Block.DIRT.id] + 10;
                                    } else {
                                        var24[Block.STONE_BLOCK.id] = var24[Block.STONE_BLOCK.id] + 10;
                                    }

                                    var29 = 100.0;
                                } else {
                                    for (int var41 = 0; var41 < var6; var41++) {
                                        for (int var32 = 0; var32 < var6; var32++) {
                                            int var33 = var25.getHighestBlockY(var41 + var26, var32 + var27) + 1;
                                            int var34 = 0;
                                            if (var33 > 1) {
                                                boolean var35;
                                                do {
                                                    var35 = true;
                                                    var34 = var25.getBlock(var41 + var26, var33 - 1, var32 + var27);
                                                    if (var34 == 0) {
                                                        var35 = false;
                                                    } else if (var33 > 0 && var34 > 0 && Block.BLOCKS[var34].material.color == MaterialColor.AIR) {
                                                        var35 = false;
                                                    }

                                                    if (!var35) {
                                                        if (--var33 <= 0) {
                                                            break;
                                                        }

                                                        var34 = var25.getBlock(var41 + var26, var33 - 1, var32 + var27);
                                                    }
                                                } while (var33 > 0 && !var35);

                                                if (var33 > 0 && var34 != 0 && Block.BLOCKS[var34].material.isFluid()) {
                                                    int var36 = var33 - 1;
                                                    int var37 = 0;

                                                    do {
                                                        var37 = var25.getBlock(var41 + var26, var36--, var32 + var27);
                                                        var28++;
                                                    } while (var36 > 0 && var37 != 0 && Block.BLOCKS[var37].material.isFluid());
                                                }
                                            }

                                            var29 += (double)var33 / (var6 * var6);
                                            var24[var34]++;
                                        }
                                    }
                                }

                                var28 /= var6 * var6;
                                int var42 = 0;
                                int var43 = 0;

                                for (int var44 = 0; var44 < 256; var44++) {
                                    if (var24[var44] > var42) {
                                        var43 = var44;
                                        var42 = var24[var44];
                                    }
                                }

                                double var45 = (var29 - var16) * 4.0 / (var6 + 4) + ((var13 + var18 & 1) - 0.5) * 0.4;
                                byte var47 = 1;
                                if (var45 > 0.6) {
                                    var47 = 2;
                                }

                                if (var45 < -0.6) {
                                    var47 = 0;
                                }

                                int var48 = 0;
                                if (var43 > 0) {
                                    MaterialColor var50 = Block.BLOCKS[var43].material.color;
                                    if (var50 == MaterialColor.WATER) {
                                        var45 = var28 * 0.1 + (var13 + var18 & 1) * 0.2;
                                        var47 = 1;
                                        if (var45 < 0.5) {
                                            var47 = 2;
                                        }

                                        if (var45 > 0.9) {
                                            var47 = 0;
                                        }
                                    }

                                    var48 = var50.id;
                                }

                                var16 = var29;
                                if (var18 >= 0 && var19 * var19 + var20 * var20 < var11 * var11 && (!var21 || (var13 + var18 & 1) != 0)) {
                                    byte var51 = var3.colors[var13 + var18 * var4];
                                    byte var38 = (byte)(var48 * 4 + var47);
                                    if (var51 != var38) {
                                        if (var14 > var18) {
                                            var14 = var18;
                                        }

                                        if (var15 < var18) {
                                            var15 = var18;
                                        }

                                        var3.colors[var13 + var18 * var4] = var38;
                                    }
                                }
                            }
                        }
                    }

                    if (var14 <= var15) {
                        var3.method_182(var13, var14, var15);
                    }
                }
            }
        }
    }

    @Override
    public void inventoryTick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
        if (!var2.isClient) {
            MapState var6 = this.getMapState(var1, var2);
            if (var3 instanceof PlayerEntity) {
                PlayerEntity var7 = (PlayerEntity)var3;
                var6.update(var7, var1);
            }

            if (var5) {
                this.updateColors(var2, var3, var6);
            }
        }
    }

    @Override
    public Packet createSyncPacket(ItemStack var1, World var2, PlayerEntity var3) {
        byte[] var4 = this.getMapState(var1, var2).method_184(var1, var2, var3);
        return var4 == null ? null : new MapUpdateS2CPacket((short)Item.MAP.id, (short)var1.getData(), var4);
    }

    @Override
    public void onCraft(ItemStack var1, World var2, PlayerEntity var3) {
        if (var1.hasNbt() && var1.getNbt().getBoolean("map_is_scaling")) {
            MapState var4 = Item.MAP.getMapState(var1, var2);
            var1.setDamage(var2.getIntState("map"));
            MapState var5 = new MapState("map_" + var1.getData());
            var5.scale = (byte)(var4.scale + 1);
            if (var5.scale > 4) {
                var5.scale = 4;
            }

            var5.xCenter = var4.xCenter;
            var5.zCenter = var4.zCenter;
            var5.dimensionId = var4.dimensionId;
            var5.markDirty();
            var2.replaceState("map_" + var1.getData(), var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        MapState var5 = this.getMapState(var1, var2.world);
        if (var4) {
            if (var5 == null) {
                var3.add("Unknown map");
            } else {
                var3.add("Scaling at 1:" + (1 << var5.scale));
                var3.add("(Level " + var5.scale + "/" + 4 + ")");
            }
        }
    }
}


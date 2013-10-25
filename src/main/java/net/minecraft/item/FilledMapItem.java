package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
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
    protected FilledMapItem() {
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    public static MapState getMapState(int var0, World var1) {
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
            int var4 = 1 << var3.scale;
            int var5 = var3.xCenter;
            int var6 = var3.zCenter;
            int var7 = MathHelper.floor(var2.x - var5) / var4 + 64;
            int var8 = MathHelper.floor(var2.z - var6) / var4 + 64;
            int var9 = 128 / var4;
            if (var1.dimension.hasNoSkylight) {
                var9 /= 2;
            }

            class_90 var10 = var3.method_4127((PlayerEntity)var2);
            var10.field_4983++;

            for (int var11 = var7 - var9 + 1; var11 < var7 + var9; var11++) {
                if ((var11 & 15) == (var10.field_4983 & 15)) {
                    int var12 = 255;
                    int var13 = 0;
                    double var14 = 0.0;

                    for (int var16 = var8 - var9 - 1; var16 < var8 + var9; var16++) {
                        if (var11 >= 0 && var16 >= -1 && var11 < 128 && var16 < 128) {
                            int var17 = var11 - var7;
                            int var18 = var16 - var8;
                            boolean var19 = var17 * var17 + var18 * var18 > (var9 - 2) * (var9 - 2);
                            int var20 = (var5 / var4 + var11 - 64) * var4;
                            int var21 = (var6 / var4 + var16 - 64) * var4;
                            HashMultiset var22 = HashMultiset.create();
                            Chunk var23 = var1.getChunkFromPos(var20, var21);
                            if (!var23.isEmpty()) {
                                int var24 = var20 & 15;
                                int var25 = var21 & 15;
                                int var26 = 0;
                                double var27 = 0.0;
                                if (var1.dimension.hasNoSkylight) {
                                    int var29 = var20 + var21 * 231871;
                                    var29 = var29 * var29 * 31287121 + var29 * 11;
                                    if ((var29 >> 20 & 1) == 0) {
                                        var22.add(Blocks.DIRT.getMapColor(0), 10);
                                    } else {
                                        var22.add(Blocks.STONE.getMapColor(0), 100);
                                    }

                                    var27 = 100.0;
                                } else {
                                    for (int var38 = 0; var38 < var4; var38++) {
                                        for (int var30 = 0; var30 < var4; var30++) {
                                            int var31 = var23.getHighestBlockY(var38 + var24, var30 + var25) + 1;
                                            Block var32 = Blocks.AIR;
                                            int var33 = 0;
                                            if (var31 > 1) {
                                                do {
                                                    var32 = var23.getBlock(var38 + var24, --var31, var30 + var25);
                                                    var33 = var23.getBlockData(var38 + var24, var31, var30 + var25);
                                                } while (var32.getMapColor(var33) == MaterialColor.AIR && var31 > 0);

                                                if (var31 > 0 && var32.getMaterial().isFluid()) {
                                                    int var34 = var31 - 1;

                                                    Block var35;
                                                    do {
                                                        var35 = var23.getBlock(var38 + var24, var34--, var30 + var25);
                                                        var26++;
                                                    } while (var34 > 0 && var35.getMaterial().isFluid());
                                                }
                                            }

                                            var27 += (double)var31 / (var4 * var4);
                                            var22.add(var32.getMapColor(var33));
                                        }
                                    }
                                }

                                var26 /= var4 * var4;
                                double var39 = (var27 - var14) * 4.0 / (var4 + 4) + ((var11 + var16 & 1) - 0.5) * 0.4;
                                byte var41 = 1;
                                if (var39 > 0.6) {
                                    var41 = 2;
                                }

                                if (var39 < -0.6) {
                                    var41 = 0;
                                }

                                MaterialColor var42 = Iterables.getFirst(Multisets.copyHighestCountFirst(var22), MaterialColor.AIR);
                                if (var42 == MaterialColor.WATER) {
                                    var39 = var26 * 0.1 + (var11 + var16 & 1) * 0.2;
                                    var41 = 1;
                                    if (var39 < 0.5) {
                                        var41 = 2;
                                    }

                                    if (var39 > 0.9) {
                                        var41 = 0;
                                    }
                                }

                                var14 = var27;
                                if (var16 >= 0 && var17 * var17 + var18 * var18 < var9 * var9 && (!var19 || (var11 + var16 & 1) != 0)) {
                                    byte var43 = var3.colors[var11 + var16 * 128];
                                    byte var44 = (byte)(var42.id * 4 + var41);
                                    if (var43 != var44) {
                                        if (var12 > var16) {
                                            var12 = var16;
                                        }

                                        if (var13 < var16) {
                                            var13 = var16;
                                        }

                                        var3.colors[var11 + var16 * 128] = var44;
                                    }
                                }
                            }
                        }
                    }

                    if (var12 <= var13) {
                        var3.method_182(var11, var12, var13);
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
        return var4 == null ? null : new MapUpdateS2CPacket(var1.getData(), var4);
    }

    @Override
    public void onCraft(ItemStack var1, World var2, PlayerEntity var3) {
        if (var1.hasNbt() && var1.getNbt().getBoolean("map_is_scaling")) {
            MapState var4 = Items.FILLED_MAP.getMapState(var1, var2);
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


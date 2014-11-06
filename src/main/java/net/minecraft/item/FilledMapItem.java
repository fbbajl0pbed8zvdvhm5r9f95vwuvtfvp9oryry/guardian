package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.class_2217;
import net.minecraft.class_2553;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.map.MapState;
import net.minecraft.item.map.class_90;
import net.minecraft.network.Packet;
import net.minecraft.util.math.BlockPos;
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
            var4.method_9308(var2.getLevelProperties().getSpawnX(), var2.getLevelProperties().getSpawnZ(), var4.scale);
            var4.dimensionId = (byte)var2.dimension.getType();
            var4.markDirty();
            var2.replaceState(var3, var4);
        }

        return var4;
    }

    public void updateColors(World var1, Entity var2, MapState var3) {
        if (var1.dimension.getType() == var3.dimensionId && var2 instanceof PlayerEntity) {
            int var4 = 1 << var3.scale;
            int var5 = var3.xCenter;
            int var6 = var3.zCenter;
            int var7 = MathHelper.floor(var2.x - var5) / var4 + 64;
            int var8 = MathHelper.floor(var2.z - var6) / var4 + 64;
            int var9 = 128 / var4;
            if (var1.dimension.hasNoSkylight()) {
                var9 /= 2;
            }

            class_90 var10 = var3.method_4127((PlayerEntity)var2);
            var10.field_4983++;
            boolean var11 = false;

            for (int var12 = var7 - var9 + 1; var12 < var7 + var9; var12++) {
                if ((var12 & 15) == (var10.field_4983 & 15) || var11) {
                    var11 = false;
                    double var13 = 0.0;

                    for (int var15 = var8 - var9 - 1; var15 < var8 + var9; var15++) {
                        if (var12 >= 0 && var15 >= -1 && var12 < 128 && var15 < 128) {
                            int var16 = var12 - var7;
                            int var17 = var15 - var8;
                            boolean var18 = var16 * var16 + var17 * var17 > (var9 - 2) * (var9 - 2);
                            int var19 = (var5 / var4 + var12 - 64) * var4;
                            int var20 = (var6 / var4 + var15 - 64) * var4;
                            HashMultiset var21 = HashMultiset.create();
                            Chunk var22 = var1.getChunk(new BlockPos(var19, 0, var20));
                            if (!var22.isEmpty()) {
                                int var23 = var19 & 15;
                                int var24 = var20 & 15;
                                int var25 = 0;
                                double var26 = 0.0;
                                if (var1.dimension.hasNoSkylight()) {
                                    int var28 = var19 + var20 * 231871;
                                    var28 = var28 * var28 * 31287121 + var28 * 11;
                                    if ((var28 >> 20 & 1) == 0) {
                                        var21.add(Blocks.DIRT.getMaterialColor(Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.DIRT)), 10);
                                    } else {
                                        var21.add(Blocks.STONE.getMaterialColor(Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.STONE)), 100);
                                    }

                                    var26 = 100.0;
                                } else {
                                    class_2553 var37 = new class_2553();

                                    for (int var29 = 0; var29 < var4; var29++) {
                                        for (int var30 = 0; var30 < var4; var30++) {
                                            int var31 = var22.getHighestBlockY(var29 + var23, var30 + var24) + 1;
                                            BlockState var32 = Blocks.AIR.getDefaultState();
                                            if (var31 > 1) {
                                                do {
                                                    var32 = var22.method_9154(var37.method_10512(var29 + var23, --var31, var30 + var24));
                                                } while (var32.getBlock().getMaterialColor(var32) == MaterialColor.AIR && var31 > 0);

                                                if (var31 > 0 && var32.getBlock().getMaterial().isFluid()) {
                                                    int var33 = var31 - 1;

                                                    Block var34;
                                                    do {
                                                        var34 = var22.method_9131(var29 + var23, var33--, var30 + var24);
                                                        var25++;
                                                    } while (var33 > 0 && var34.getMaterial().isFluid());
                                                }
                                            }

                                            var26 += (double)var31 / (var4 * var4);
                                            var21.add(var32.getBlock().getMaterialColor(var32));
                                        }
                                    }
                                }

                                var25 /= var4 * var4;
                                double var38 = (var26 - var13) * 4.0 / (var4 + 4) + ((var12 + var15 & 1) - 0.5) * 0.4;
                                byte var40 = 1;
                                if (var38 > 0.6) {
                                    var40 = 2;
                                }

                                if (var38 < -0.6) {
                                    var40 = 0;
                                }

                                MaterialColor var41 = Iterables.getFirst(Multisets.copyHighestCountFirst(var21), MaterialColor.AIR);
                                if (var41 == MaterialColor.WATER) {
                                    var38 = var25 * 0.1 + (var12 + var15 & 1) * 0.2;
                                    var40 = 1;
                                    if (var38 < 0.5) {
                                        var40 = 2;
                                    }

                                    if (var38 > 0.9) {
                                        var40 = 0;
                                    }
                                }

                                var13 = var26;
                                if (var15 >= 0 && var16 * var16 + var17 * var17 < var9 * var9 && (!var18 || (var12 + var15 & 1) != 0)) {
                                    byte var42 = var3.colors[var12 + var15 * 128];
                                    byte var43 = (byte)(var41.id * 4 + var40);
                                    if (var42 != var43) {
                                        var3.colors[var12 + var15 * 128] = var43;
                                        var3.markDirty(var12, var15);
                                        var11 = true;
                                    }
                                }
                            }
                        }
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
        return this.getMapState(var1, var2).createMapSyncPacket(var1, var2, var3);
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

            var5.method_9308(var4.xCenter, var4.zCenter, var5.scale);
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


package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multisets;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.StoneBlock__Variant;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.map.SavedMapData__Holder;

public class FilledMapItem extends NetworkSyncedItem {
    protected FilledMapItem() {
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    public static SavedMapData getMapData(int var0, World var1) {
        String var2 = "map_" + var0;
        SavedMapData var3 = (SavedMapData)var1.loadSavedData(SavedMapData.class, var2);
        if (var3 == null) {
            var3 = new SavedMapData(var2);
            var1.setSavedData(var2, var3);
        }

        return var3;
    }

    public SavedMapData getSavedMapData(ItemStack var1, World var2) {
        String var3 = "map_" + var1.getMetadata();
        SavedMapData var4 = (SavedMapData)var2.loadSavedData(SavedMapData.class, var3);
        if (var4 == null && !var2.isClient) {
            var1.setDamage(var2.getSavedDataCount("map"));
            var3 = "map_" + var1.getMetadata();
            var4 = new SavedMapData(var3);
            var4.scale = 3;
            var4.updateCenter(var2.getData().getSpawnX(), var2.getData().getSpawnZ(), var4.scale);
            var4.dimension = (byte)var2.dimension.getId();
            var4.markDirty();
            var2.setSavedData(var3, var4);
        }

        return var4;
    }

    public void update(World var1, Entity var2, SavedMapData var3) {
        if (var1.dimension.getId() == var3.dimension && var2 instanceof PlayerEntity) {
            int var4 = 1 << var3.scale;
            int var5 = var3.centerX;
            int var6 = var3.centerZ;
            int var7 = MathHelper.floor(var2.x - var5) / var4 + 64;
            int var8 = MathHelper.floor(var2.z - var6) / var4 + 64;
            int var9 = 128 / var4;
            if (var1.dimension.hasNoSky()) {
                var9 /= 2;
            }

            SavedMapData__Holder var10 = var3.addHolder((PlayerEntity)var2);
            var10.step++;
            boolean var11 = false;

            for (int var12 = var7 - var9 + 1; var12 < var7 + var9; var12++) {
                if ((var12 & 15) == (var10.step & 15) || var11) {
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
                            WorldChunk var22 = var1.getChunk(new BlockPos(var19, 0, var20));
                            if (!var22.isEmpty()) {
                                int var23 = var19 & 15;
                                int var24 = var20 & 15;
                                int var25 = 0;
                                double var26 = 0.0;
                                if (var1.dimension.hasNoSky()) {
                                    int var28 = var19 + var20 * 231871;
                                    var28 = var28 * var28 * 31287121 + var28 * 11;
                                    if ((var28 >> 20 & 1) == 0) {
                                        var21.add(Blocks.DIRT.getMapColor(Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock__Variant.DIRT)), 10);
                                    } else {
                                        var21.add(Blocks.STONE.getMapColor(Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.STONE)), 100);
                                    }

                                    var26 = 100.0;
                                } else {
                                    BlockPos__Mutable var37 = new BlockPos__Mutable();

                                    for (int var29 = 0; var29 < var4; var29++) {
                                        for (int var30 = 0; var30 < var4; var30++) {
                                            int var31 = var22.getHeight(var29 + var23, var30 + var24) + 1;
                                            BlockState var32 = Blocks.AIR.defaultState();
                                            if (var31 > 1) {
                                                do {
                                                    var32 = var22.getBlockState(var37.set(var29 + var23, --var31, var30 + var24));
                                                } while (var32.getBlock().getMapColor(var32) == MapColor.AIR && var31 > 0);

                                                if (var31 > 0 && var32.getBlock().getMaterial().isLiquid()) {
                                                    int var33 = var31 - 1;

                                                    Block var34;
                                                    do {
                                                        var34 = var22.getBlock(var29 + var23, var33--, var30 + var24);
                                                        var25++;
                                                    } while (var33 > 0 && var34.getMaterial().isLiquid());
                                                }
                                            }

                                            var26 += (double)var31 / (var4 * var4);
                                            var21.add(var32.getBlock().getMapColor(var32));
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

                                MapColor var41 = Iterables.getFirst(Multisets.copyHighestCountFirst(var21), MapColor.AIR);
                                if (var41 == MapColor.WATER) {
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
    public void tick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
        if (!var2.isClient) {
            SavedMapData var6 = this.getSavedMapData(var1, var2);
            if (var3 instanceof PlayerEntity) {
                PlayerEntity var7 = (PlayerEntity)var3;
                var6.tickHolder(var7, var1);
            }

            if (var5) {
                this.update(var2, var3, var6);
            }
        }
    }

    @Override
    public Packet getUpdatePacket(ItemStack var1, World var2, PlayerEntity var3) {
        return this.getSavedMapData(var1, var2).createUpdatePacket(var1, var2, var3);
    }

    @Override
    public void onResult(ItemStack var1, World var2, PlayerEntity var3) {
        if (var1.hasNbt() && var1.getNbt().getBoolean("map_is_scaling")) {
            SavedMapData var4 = Items.FILLED_MAP.getSavedMapData(var1, var2);
            var1.setDamage(var2.getSavedDataCount("map"));
            SavedMapData var5 = new SavedMapData("map_" + var1.getMetadata());
            var5.scale = (byte)(var4.scale + 1);
            if (var5.scale > 4) {
                var5.scale = 4;
            }

            var5.updateCenter(var4.centerX, var4.centerZ, var5.scale);
            var5.dimension = var4.dimension;
            var5.markDirty();
            var2.setSavedData("map_" + var1.getMetadata(), var5);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        SavedMapData var5 = this.getSavedMapData(var1, var2.world);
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


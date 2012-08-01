package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.network.packet.MapDataPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.map.SavedMapData;

public class MapItem extends NetworkSyncedItem {
    protected MapItem(int var1) {
        super(var1);
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Environment(EnvType.CLIENT)
    public static SavedMapData getMapData(short var0, World var1) {
        String var2 = "map_" + var0;
        SavedMapData var3 = (SavedMapData)var1.loadSavedData(SavedMapData.class, "map_" + var0);
        if (var3 == null) {
            int var4 = var1.getSavedDataCount("map");
            var2 = "map_" + var4;
            var3 = new SavedMapData(var2);
            var1.setSavedData(var2, var3);
        }

        return var3;
    }

    public SavedMapData getSavedMapData(ItemStack var1, World var2) {
        String var3 = "map_" + var1.getMetadata();
        SavedMapData var4 = (SavedMapData)var2.loadSavedData(SavedMapData.class, "map_" + var1.getMetadata());
        if (var4 == null) {
            var1.setDamage(var2.getSavedDataCount("map"));
            var3 = "map_" + var1.getMetadata();
            var4 = new SavedMapData(var3);
            var4.centerX = var2.getData().getSpawnX();
            var4.centerZ = var2.getData().getSpawnZ();
            var4.scale = 3;
            var4.dimension = (byte)var2.dimension.id;
            var4.markDirty();
            var2.setSavedData(var3, var4);
        }

        return var4;
    }

    public void update(World var1, Entity var2, SavedMapData var3) {
        if (var1.dimension.id == var3.dimension) {
            short var4 = 128;
            short var5 = 128;
            int var6 = 1 << var3.scale;
            int var7 = var3.centerX;
            int var8 = var3.centerZ;
            int var9 = MathHelper.floor(var2.x - var7) / var6 + var4 / 2;
            int var10 = MathHelper.floor(var2.z - var8) / var6 + var5 / 2;
            int var11 = 128 / var6;
            if (var1.dimension.noSky) {
                var11 /= 2;
            }

            var3.ticks++;

            for (int var12 = var9 - var11 + 1; var12 < var9 + var11; var12++) {
                if ((var12 & 15) == (var3.ticks & 15)) {
                    int var13 = 255;
                    int var14 = 0;
                    double var15 = 0.0;

                    for (int var17 = var10 - var11 - 1; var17 < var10 + var11; var17++) {
                        if (var12 >= 0 && var17 >= -1 && var12 < var4 && var17 < var5) {
                            int var18 = var12 - var9;
                            int var19 = var17 - var10;
                            boolean var20 = var18 * var18 + var19 * var19 > (var11 - 2) * (var11 - 2);
                            int var21 = (var7 / var6 + var12 - var4 / 2) * var6;
                            int var22 = (var8 / var6 + var17 - var5 / 2) * var6;
                            int var23 = 0;
                            int var24 = 0;
                            int var25 = 0;
                            int[] var26 = new int[256];
                            WorldChunk var27 = var1.getChunk(var21, var22);
                            if (!var27.isEmpty()) {
                                int var28 = var21 & 15;
                                int var29 = var22 & 15;
                                int var30 = 0;
                                double var31 = 0.0;
                                if (var1.dimension.noSky) {
                                    int var33 = var21 + var22 * 231871;
                                    var33 = var33 * var33 * 31287121 + var33 * 11;
                                    if ((var33 >> 20 & 1) == 0) {
                                        var26[Block.DIRT.id] = var26[Block.DIRT.id] + 10;
                                    } else {
                                        var26[Block.STONE.id] = var26[Block.STONE.id] + 10;
                                    }

                                    var31 = 100.0;
                                } else {
                                    for (int var46 = 0; var46 < var6; var46++) {
                                        for (int var34 = 0; var34 < var6; var34++) {
                                            int var35 = var27.getHeight(var46 + var28, var34 + var29) + 1;
                                            int var36 = 0;
                                            if (var35 > 1) {
                                                boolean var37 = false;

                                                do {
                                                    var37 = true;
                                                    var36 = var27.getBlockAt(var46 + var28, var35 - 1, var34 + var29);
                                                    if (var36 == 0) {
                                                        var37 = false;
                                                    } else if (var35 > 0 && var36 > 0 && Block.BY_ID[var36].material.color == MapColor.AIR) {
                                                        var37 = false;
                                                    }

                                                    if (!var37) {
                                                        if (--var35 <= 0) {
                                                            break;
                                                        }

                                                        var36 = var27.getBlockAt(var46 + var28, var35 - 1, var34 + var29);
                                                    }
                                                } while (var35 > 0 && !var37);

                                                if (var35 > 0 && var36 != 0 && Block.BY_ID[var36].material.isLiquid()) {
                                                    int var38 = var35 - 1;
                                                    int var39 = 0;

                                                    do {
                                                        var39 = var27.getBlockAt(var46 + var28, var38--, var34 + var29);
                                                        var30++;
                                                    } while (var38 > 0 && var39 != 0 && Block.BY_ID[var39].material.isLiquid());
                                                }
                                            }

                                            var31 += (double)var35 / (var6 * var6);
                                            var26[var36]++;
                                        }
                                    }
                                }

                                var30 /= var6 * var6;
                                var23 /= var6 * var6;
                                var24 /= var6 * var6;
                                var25 /= var6 * var6;
                                int var47 = 0;
                                int var48 = 0;

                                for (int var49 = 0; var49 < 256; var49++) {
                                    if (var26[var49] > var47) {
                                        var48 = var49;
                                        var47 = var26[var49];
                                    }
                                }

                                double var50 = (var31 - var15) * 4.0 / (var6 + 4) + ((var12 + var17 & 1) - 0.5) * 0.4;
                                byte var53 = 1;
                                if (var50 > 0.6) {
                                    var53 = 2;
                                }

                                if (var50 < -0.6) {
                                    var53 = 0;
                                }

                                int var54 = 0;
                                if (var48 > 0) {
                                    MapColor var56 = Block.BY_ID[var48].material.color;
                                    if (var56 == MapColor.WATER) {
                                        var50 = var30 * 0.1 + (var12 + var17 & 1) * 0.2;
                                        var53 = 1;
                                        if (var50 < 0.5) {
                                            var53 = 2;
                                        }

                                        if (var50 > 0.9) {
                                            var53 = 0;
                                        }
                                    }

                                    var54 = var56.id;
                                }

                                var15 = var31;
                                if (var17 >= 0 && var18 * var18 + var19 * var19 < var11 * var11 && (!var20 || (var12 + var17 & 1) != 0)) {
                                    byte var57 = var3.colors[var12 + var17 * var4];
                                    byte var40 = (byte)(var54 * 4 + var53);
                                    if (var57 != var40) {
                                        if (var13 > var17) {
                                            var13 = var17;
                                        }

                                        if (var14 < var17) {
                                            var14 = var17;
                                        }

                                        var3.colors[var12 + var17 * var4] = var40;
                                    }
                                }
                            }
                        }
                    }

                    if (var13 <= var14) {
                        var3.markDirty(var12, var13, var14);
                    }
                }
            }
        }
    }

    @Override
    public void tick(ItemStack var1, World var2, Entity var3, int var4, boolean var5) {
        if (!var2.isMultiplayer) {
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
    public void onResult(ItemStack var1, World var2, PlayerEntity var3) {
        var1.setDamage(var2.getSavedDataCount("map"));
        String var4 = "map_" + var1.getMetadata();
        SavedMapData var5 = new SavedMapData(var4);
        var2.setSavedData(var4, var5);
        var5.centerX = MathHelper.floor(var3.x);
        var5.centerZ = MathHelper.floor(var3.z);
        var5.scale = 3;
        var5.dimension = (byte)var2.dimension.id;
        var5.markDirty();
    }

    @Override
    public Packet getUpdatePacket(ItemStack var1, World var2, PlayerEntity var3) {
        byte[] var4 = this.getSavedMapData(var1, var2).getUpdateData(var1, var2, var3);
        return var4 == null ? null : new MapDataPacket((short)Item.MAP.id, (short)var1.getMetadata(), var4);
    }
}


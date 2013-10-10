package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;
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
    public static SavedMapData getMapData(short var0, World var1) {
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
        if (var4 == null && !var2.isMultiplayer) {
            var1.setDamage(var2.getSavedDataCount("map"));
            var3 = "map_" + var1.getMetadata();
            var4 = new SavedMapData(var3);
            var4.scale = 3;
            int var5 = 128 * (1 << var4.scale);
            var4.centerX = Math.round((float)var2.getData().getSpawnX() / var5) * var5;
            var4.centerZ = Math.round(var2.getData().getSpawnZ() / var5) * var5;
            var4.dimension = (byte)var2.dimension.id;
            var4.markDirty();
            var2.setSavedData(var3, var4);
        }

        return var4;
    }

    public void update(World var1, Entity var2, SavedMapData var3) {
        if (var1.dimension.id == var3.dimension && var2 instanceof PlayerEntity) {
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

            SavedMapData__Holder var12 = var3.addHolder((PlayerEntity)var2);
            var12.step++;

            for (int var13 = var9 - var11 + 1; var13 < var9 + var11; var13++) {
                if ((var13 & 15) == (var12.step & 15)) {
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
                            WorldChunk var25 = var1.getChunk(var22, var23);
                            if (!var25.isEmpty()) {
                                int var26 = var22 & 15;
                                int var27 = var23 & 15;
                                int var28 = 0;
                                double var29 = 0.0;
                                if (var1.dimension.noSky) {
                                    int var31 = var22 + var23 * 231871;
                                    var31 = var31 * var31 * 31287121 + var31 * 11;
                                    if ((var31 >> 20 & 1) == 0) {
                                        var24[this.getBlockId(Blocks.DIRT)] += 10;
                                    } else {
                                        var24[this.getBlockId(Blocks.STONE)] += 10;
                                    }

                                    var29 = 100.0;
                                } else {
                                    for (int var41 = 0; var41 < var6; var41++) {
                                        for (int var32 = 0; var32 < var6; var32++) {
                                            int var33 = var25.getHeight(var41 + var26, var32 + var27) + 1;
                                            Block var34 = null;
                                            if (var33 > 1) {
                                                boolean var35;
                                                do {
                                                    var35 = true;
                                                    var34 = var25.getBlockAt(var41 + var26, var33 - 1, var32 + var27);
                                                    if (var34.getMaterial() == Material.AIR || var33 > 0 && var34.getMaterial().color == MapColor.AIR) {
                                                        var35 = false;
                                                    }

                                                    if (!var35) {
                                                        if (--var33 <= 0) {
                                                            break;
                                                        }

                                                        var34 = var25.getBlockAt(var41 + var26, var33 - 1, var32 + var27);
                                                    }
                                                } while (var33 > 0 && !var35);

                                                if (var33 > 0 && var34.getMaterial().isLiquid()) {
                                                    int var36 = var33 - 1;

                                                    Block var37;
                                                    do {
                                                        var37 = var25.getBlockAt(var41 + var26, var36--, var32 + var27);
                                                        var28++;
                                                    } while (var36 > 0 && var37.getMaterial().isLiquid());
                                                }
                                            }

                                            var29 += (double)var33 / (var6 * var6);
                                            var24[this.getBlockId(var34)]++;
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
                                    MapColor var49 = Block.byId(var43).getMaterial().color;
                                    if (var49 == MapColor.WATER) {
                                        var45 = var28 * 0.1 + (var13 + var18 & 1) * 0.2;
                                        var47 = 1;
                                        if (var45 < 0.5) {
                                            var47 = 2;
                                        }

                                        if (var45 > 0.9) {
                                            var47 = 0;
                                        }
                                    }

                                    var48 = var49.id;
                                }

                                var16 = var29;
                                if (var18 >= 0 && var19 * var19 + var20 * var20 < var11 * var11 && (!var21 || (var13 + var18 & 1) != 0)) {
                                    byte var50 = var3.colors[var13 + var18 * var4];
                                    byte var38 = (byte)(var48 * 4 + var47);
                                    if (var50 != var38) {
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
                        var3.markDirty(var13, var14, var15);
                    }
                }
            }
        }
    }

    private int getBlockId(Block var1) {
        return MathHelper.clamp(Block.getId(var1), 0, 256);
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
    public Packet getUpdatePacket(ItemStack var1, World var2, PlayerEntity var3) {
        byte[] var4 = this.getSavedMapData(var1, var2).getUpdateData(var1, var2, var3);
        return var4 == null ? null : new MapDataS2CPacket((short)Item.getId(Items.FILLED_MAP), (short)var1.getMetadata(), var4);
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

            var5.centerX = var4.centerX;
            var5.centerZ = var4.centerZ;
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


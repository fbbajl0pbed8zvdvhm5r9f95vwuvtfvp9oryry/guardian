package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.MushroomPlantBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.WoolBlockOld;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class DyeItem extends Item {
    public static final String[] field_4196 = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
    };
    public static final int[] COLORS = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 2651799, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };

    public DyeItem(int var1) {
        super(var1);
        this.setUnbreakable(true);
        this.setMaxDamage(0);
        this.setItemGroup(ItemGroup.MATERIALS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3343(int var1) {
        int var2 = MathHelper.clamp(var1, 0, 15);
        return this.field_4310 + var2 % 8 * 16 + var2 / 8;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = MathHelper.clamp(var1.getData(), 0, 15);
        return super.getTranslationKey() + "." + field_4196[var2];
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var1.getData() == 15) {
            int var17 = var3.getBlock(var4, var5, var6);
            if (var17 == Block.SAPLING.id) {
                if (!var3.isClient) {
                    ((SaplingBlock)Block.SAPLING).method_382(var3, var4, var5, var6, var3.random);
                    var1.count--;
                }

                return true;
            }

            if (var17 != Block.BROWN_MUSHROOM.id && var17 != Block.RED_MUSHROOM.id) {
                if (var17 != Block.MELON_STEM.id && var17 != Block.PUMPKIN_STEM.id) {
                    if (var17 > 0 && Block.BLOCKS[var17] instanceof CropBlock) {
                        if (var3.getBlockData(var4, var5, var6) == 7) {
                            return false;
                        }

                        if (!var3.isClient) {
                            ((CropBlock)Block.BLOCKS[var17]).method_293(var3, var4, var5, var6);
                            var1.count--;
                        }

                        return true;
                    }

                    if (var17 == Block.COCOA.id) {
                        if (!var3.isClient) {
                            var3.method_3672(var4, var5, var6, 8 | FacingBlock.getRotation(var3.getBlockData(var4, var5, var6)));
                            var1.count--;
                        }

                        return true;
                    }

                    if (var17 == Block.GRASS_BLOCK.id) {
                        if (!var3.isClient) {
                            var1.count--;

                            label137:
                            for (int var18 = 0; var18 < 128; var18++) {
                                int var13 = var4;
                                int var14 = var5 + 1;
                                int var15 = var6;

                                for (int var16 = 0; var16 < var18 / 16; var16++) {
                                    var13 += RANDOM.nextInt(3) - 1;
                                    var14 += (RANDOM.nextInt(3) - 1) * RANDOM.nextInt(3) / 2;
                                    var15 += RANDOM.nextInt(3) - 1;
                                    if (var3.getBlock(var13, var14 - 1, var15) != Block.GRASS_BLOCK.id || var3.isBlockSolid(var13, var14, var15)) {
                                        continue label137;
                                    }
                                }

                                if (var3.getBlock(var13, var14, var15) == 0) {
                                    if (RANDOM.nextInt(10) != 0) {
                                        if (Block.TALLGRASS.canStayPlaced(var3, var13, var14, var15)) {
                                            var3.method_3683(var13, var14, var15, Block.TALLGRASS.id, 1);
                                        }
                                    } else if (RANDOM.nextInt(3) != 0) {
                                        if (Block.YELLOW_FLOWER.canStayPlaced(var3, var13, var14, var15)) {
                                            var3.method_3690(var13, var14, var15, Block.YELLOW_FLOWER.id);
                                        }
                                    } else if (Block.RED_FLOWER.canStayPlaced(var3, var13, var14, var15)) {
                                        var3.method_3690(var13, var14, var15, Block.RED_FLOWER.id);
                                    }
                                }
                            }
                        }

                        return true;
                    }

                    return false;
                }

                if (var3.getBlockData(var4, var5, var6) == 7) {
                    return false;
                }

                if (!var3.isClient) {
                    ((StemBlock)Block.BLOCKS[var17]).method_385(var3, var4, var5, var6);
                    var1.count--;
                }

                return true;
            }

            if (!var3.isClient && ((MushroomPlantBlock)Block.BLOCKS[var17]).method_345(var3, var4, var5, var6, var3.random)) {
                var1.count--;
            }

            return true;
        } else if (var1.getData() == 3) {
            int var11 = var3.getBlock(var4, var5, var6);
            int var12 = var3.getBlockData(var4, var5, var6);
            if (var11 == Block.LOG.id && LogBlock.method_495(var12) == 3) {
                if (var7 == 0) {
                    return false;
                }

                if (var7 == 1) {
                    return false;
                }

                if (var7 == 2) {
                    var6--;
                }

                if (var7 == 3) {
                    var6++;
                }

                if (var7 == 4) {
                    var4--;
                }

                if (var7 == 5) {
                    var4++;
                }

                if (var3.isAir(var4, var5, var6)) {
                    var3.method_3690(var4, var5, var6, Block.COCOA.id);
                    if (var3.getBlock(var4, var5, var6) == Block.COCOA.id) {
                        Block.BLOCKS[Block.COCOA.id].method_4185(var3, var4, var5, var6, var7, var8, var9, var10);
                    }

                    if (!var2.abilities.creativeMode) {
                        var1.count--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean method_3353(ItemStack var1, MobEntity var2) {
        if (var2 instanceof SheepEntity) {
            SheepEntity var3 = (SheepEntity)var2;
            int var4 = WoolBlockOld.method_291(var1.getData());
            if (!var3.isSheared() && var3.method_2866() != var4) {
                var3.method_2862(var4);
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}


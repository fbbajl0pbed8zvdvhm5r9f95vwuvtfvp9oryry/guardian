package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.MushroomPlantBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.WoolBlockOld;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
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
    public static final String[] field_6171 = new String[]{
        "dyePowder_black",
        "dyePowder_red",
        "dyePowder_green",
        "dyePowder_brown",
        "dyePowder_blue",
        "dyePowder_purple",
        "dyePowder_cyan",
        "dyePowder_silver",
        "dyePowder_gray",
        "dyePowder_pink",
        "dyePowder_lime",
        "dyePowder_yellow",
        "dyePowder_lightBlue",
        "dyePowder_magenta",
        "dyePowder_orange",
        "dyePowder_white"
    };
    public static final int[] COLORS = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };
    @Environment(EnvType.CLIENT)
    private Texture[] field_6172;

    public DyeItem(int var1) {
        super(var1);
        this.setUnbreakable(true);
        this.setMaxDamage(0);
        this.setItemGroup(ItemGroup.MATERIALS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        int var2 = MathHelper.clamp(var1, 0, 15);
        return this.field_6172[var2];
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
            if (method_5460(var1, var3, var4, var5, var6)) {
                if (!var3.isClient) {
                    var3.dispatchEvent(2005, var4, var5, var6, 0);
                }

                return true;
            }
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
                    int var13 = Block.BLOCKS[Block.COCOA.id].method_4185(var3, var4, var5, var6, var7, var8, var9, var10, 0);
                    var3.method_4721(var4, var5, var6, Block.COCOA.id, var13, 2);
                    if (!var2.abilities.creativeMode) {
                        var1.count--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    public static boolean method_5460(ItemStack var0, World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 == Block.SAPLING.id) {
            if (!var1.isClient) {
                if (var1.random.nextFloat() < 0.45) {
                    ((SaplingBlock)Block.SAPLING).method_4785(var1, var2, var3, var4, var1.random);
                }

                var0.count--;
            }

            return true;
        } else if (var5 != Block.BROWN_MUSHROOM.id && var5 != Block.RED_MUSHROOM.id) {
            if (var5 == Block.MELON_STEM.id || var5 == Block.PUMPKIN_STEM.id) {
                if (var1.getBlockData(var2, var3, var4) == 7) {
                    return false;
                }

                if (!var1.isClient) {
                    ((StemBlock)Block.BLOCKS[var5]).method_385(var1, var2, var3, var4);
                    var0.count--;
                }

                return true;
            } else if (var5 > 0 && Block.BLOCKS[var5] instanceof CropBlock) {
                if (var1.getBlockData(var2, var3, var4) == 7) {
                    return false;
                }

                if (!var1.isClient) {
                    ((CropBlock)Block.BLOCKS[var5]).method_293(var1, var2, var3, var4);
                    var0.count--;
                }

                return true;
            } else if (var5 == Block.COCOA.id) {
                int var11 = var1.getBlockData(var2, var3, var4);
                int var12 = FacingBlock.getRotation(var11);
                int var13 = CocoaBlock.method_292(var11);
                if (var13 >= 2) {
                    return false;
                }

                if (!var1.isClient) {
                    var1.method_4718(var2, var3, var4, ++var13 << 2 | var12, 2);
                    var0.count--;
                }

                return true;
            } else {
                if (var5 != Block.GRASS_BLOCK.id) {
                    return false;
                }

                if (!var1.isClient) {
                    var0.count--;

                    label102:
                    for (int var6 = 0; var6 < 128; var6++) {
                        int var7 = var2;
                        int var8 = var3 + 1;
                        int var9 = var4;

                        for (int var10 = 0; var10 < var6 / 16; var10++) {
                            var7 += RANDOM.nextInt(3) - 1;
                            var8 += (RANDOM.nextInt(3) - 1) * RANDOM.nextInt(3) / 2;
                            var9 += RANDOM.nextInt(3) - 1;
                            if (var1.getBlock(var7, var8 - 1, var9) != Block.GRASS_BLOCK.id || var1.isBlockSolid(var7, var8, var9)) {
                                continue label102;
                            }
                        }

                        if (var1.getBlock(var7, var8, var9) == 0) {
                            if (RANDOM.nextInt(10) != 0) {
                                if (Block.TALLGRASS.canStayPlaced(var1, var7, var8, var9)) {
                                    var1.method_4721(var7, var8, var9, Block.TALLGRASS.id, 1, 3);
                                }
                            } else if (RANDOM.nextInt(3) != 0) {
                                if (Block.YELLOW_FLOWER.canStayPlaced(var1, var7, var8, var9)) {
                                    var1.method_4719(var7, var8, var9, Block.YELLOW_FLOWER.id);
                                }
                            } else if (Block.RED_FLOWER.canStayPlaced(var1, var7, var8, var9)) {
                                var1.method_4719(var7, var8, var9, Block.RED_FLOWER.id);
                            }
                        }
                    }
                }

                return true;
            }
        } else {
            if (!var1.isClient) {
                if (var1.random.nextFloat() < 0.4) {
                    ((MushroomPlantBlock)Block.BLOCKS[var5]).method_345(var1, var2, var3, var4, var1.random);
                }

                var0.count--;
            }

            return true;
        }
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
    public static void method_5459(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var0.getBlock(var1, var2, var3);
        if (var4 == 0) {
            var4 = 15;
        }

        Block var6 = var5 > 0 && var5 < Block.BLOCKS.length ? Block.BLOCKS[var5] : null;
        if (var6 != null) {
            var6.onRender(var0, var1, var2, var3);

            for (int var7 = 0; var7 < var4; var7++) {
                double var8 = RANDOM.nextGaussian() * 0.02;
                double var10 = RANDOM.nextGaussian() * 0.02;
                double var12 = RANDOM.nextGaussian() * 0.02;
                var0.spawnParticle(
                    "happyVillager", var1 + RANDOM.nextFloat(), var2 + RANDOM.nextFloat() * var6.getMaxY(), var3 + RANDOM.nextFloat(), var8, var10, var12
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6172 = new Texture[field_6171.length];

        for (int var2 = 0; var2 < field_6171.length; var2++) {
            this.field_6172[var2] = var1.registerTexture(field_6171[var2]);
        }
    }
}


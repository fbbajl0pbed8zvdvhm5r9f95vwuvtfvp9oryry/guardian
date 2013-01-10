package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.MushroomPlantBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.WoolBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class DyeItem extends Item {
    public static final String[] TRANSLATION_KEYS = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
    };
    public static final String[] COLOR_NAMES = new String[]{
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
    private Sprite[] itemSprites;

    public DyeItem(int var1) {
        super(var1);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        int var2 = MathHelper.clamp(var1, 0, 15);
        return this.itemSprites[var2];
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = MathHelper.clamp(var1.getMetadata(), 0, 15);
        return super.getTranslationKey() + "." + TRANSLATION_KEYS[var2];
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var1.getMetadata() == 15) {
            int var17 = var3.getBlock(var4, var5, var6);
            if (var17 == Block.SAPLING.id) {
                if (!var3.isMultiplayer) {
                    ((SaplingBlock)Block.SAPLING).grow(var3, var4, var5, var6, var3.random);
                    var1.size--;
                }

                return true;
            }

            if (var17 != Block.BROWN_MUSHROOM.id && var17 != Block.RED_MUSHROOM.id) {
                if (var17 != Block.MELON_STEM.id && var17 != Block.PUMPKIN_STEM.id) {
                    if (var17 > 0 && Block.BY_ID[var17] instanceof WheatBlock) {
                        if (var3.getBlockMetadata(var4, var5, var6) == 7) {
                            return false;
                        }

                        if (!var3.isMultiplayer) {
                            ((WheatBlock)Block.BY_ID[var17]).growFully(var3, var4, var5, var6);
                            var1.size--;
                        }

                        return true;
                    }

                    if (var17 == Block.COCOA.id) {
                        if (!var3.isMultiplayer) {
                            var3.setBlockMetadata(var4, var5, var6, 8 | HorizontalFacingBlock.getFacing(var3.getBlockMetadata(var4, var5, var6)), 2);
                            var1.size--;
                        }

                        return true;
                    }

                    if (var17 == Block.GRASS.id) {
                        if (!var3.isMultiplayer) {
                            var1.size--;

                            label133:
                            for (int var18 = 0; var18 < 128; var18++) {
                                int var19 = var4;
                                int var14 = var5 + 1;
                                int var15 = var6;

                                for (int var16 = 0; var16 < var18 / 16; var16++) {
                                    var19 += random.nextInt(3) - 1;
                                    var14 += (random.nextInt(3) - 1) * random.nextInt(3) / 2;
                                    var15 += random.nextInt(3) - 1;
                                    if (var3.getBlock(var19, var14 - 1, var15) != Block.GRASS.id || var3.isSolidBlock(var19, var14, var15)) {
                                        continue label133;
                                    }
                                }

                                if (var3.getBlock(var19, var14, var15) == 0) {
                                    if (random.nextInt(10) != 0) {
                                        if (Block.TALLGRASS.canSurvive(var3, var19, var14, var15)) {
                                            var3.setBlockWithMetadata(var19, var14, var15, Block.TALLGRASS.id, 1, 3);
                                        }
                                    } else if (random.nextInt(3) != 0) {
                                        if (Block.YELLOW_FLOWER.canSurvive(var3, var19, var14, var15)) {
                                            var3.setBlock(var19, var14, var15, Block.YELLOW_FLOWER.id);
                                        }
                                    } else if (Block.RED_FLOWER.canSurvive(var3, var19, var14, var15)) {
                                        var3.setBlock(var19, var14, var15, Block.RED_FLOWER.id);
                                    }
                                }
                            }
                        }

                        return true;
                    }

                    return false;
                }

                if (var3.getBlockMetadata(var4, var5, var6) == 7) {
                    return false;
                }

                if (!var3.isMultiplayer) {
                    ((StemBlock)Block.BY_ID[var17]).grow(var3, var4, var5, var6);
                    var1.size--;
                }

                return true;
            }

            if (!var3.isMultiplayer && ((MushroomPlantBlock)Block.BY_ID[var17]).grow(var3, var4, var5, var6, var3.random)) {
                var1.size--;
            }

            return true;
        } else if (var1.getMetadata() == 3) {
            int var11 = var3.getBlock(var4, var5, var6);
            int var12 = var3.getBlockMetadata(var4, var5, var6);
            if (var11 == Block.LOG.id && LogBlock.getLogAxis(var12) == 3) {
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
                    int var13 = Block.BY_ID[Block.COCOA.id].getPlacementMetadata(var3, var4, var5, var6, var7, var8, var9, var10, 0);
                    var3.setBlockWithMetadata(var4, var5, var6, Block.COCOA.id, var13, 2);
                    if (!var2.abilities.creativeMode) {
                        var1.size--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean interact(ItemStack var1, MobEntity var2) {
        if (var2 instanceof SheepEntity) {
            SheepEntity var3 = (SheepEntity)var2;
            int var4 = WoolBlock.getBlockMetadataForItemMetadata(var1.getMetadata());
            if (!var3.isSheared() && var3.getColor() != var4) {
                var3.setColor(var4);
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.itemSprites = new Sprite[COLOR_NAMES.length];

        for (int var2 = 0; var2 < COLOR_NAMES.length; var2++) {
            this.itemSprites[var2] = var1.registerSprite(COLOR_NAMES[var2]);
        }
    }
}


package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.ColoredBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LogBlock;
import net.minecraft.block.MushroomPlantBlock;
import net.minecraft.block.SaplingBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.player.PlayerEntity;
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
            if (fertilize(var1, var3, var4, var5, var6)) {
                if (!var3.isMultiplayer) {
                    var3.doEvent(2005, var4, var5, var6, 0);
                }

                return true;
            }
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

    public static boolean fertilize(ItemStack var0, World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 == Block.SAPLING.id) {
            if (!var1.isMultiplayer) {
                if (var1.random.nextFloat() < 0.45) {
                    ((SaplingBlock)Block.SAPLING).tryGrow(var1, var2, var3, var4, var1.random);
                }

                var0.size--;
            }

            return true;
        } else if (var5 != Block.BROWN_MUSHROOM.id && var5 != Block.RED_MUSHROOM.id) {
            if (var5 == Block.MELON_STEM.id || var5 == Block.PUMPKIN_STEM.id) {
                if (var1.getBlockMetadata(var2, var3, var4) == 7) {
                    return false;
                }

                if (!var1.isMultiplayer) {
                    ((StemBlock)Block.BY_ID[var5]).grow(var1, var2, var3, var4);
                    var0.size--;
                }

                return true;
            } else if (var5 > 0 && Block.BY_ID[var5] instanceof WheatBlock) {
                if (var1.getBlockMetadata(var2, var3, var4) == 7) {
                    return false;
                }

                if (!var1.isMultiplayer) {
                    ((WheatBlock)Block.BY_ID[var5]).growFully(var1, var2, var3, var4);
                    var0.size--;
                }

                return true;
            } else if (var5 == Block.COCOA.id) {
                int var11 = var1.getBlockMetadata(var2, var3, var4);
                int var12 = HorizontalFacingBlock.getFacing(var11);
                int var13 = CocoaBlock.getNextGrowthStage(var11);
                if (var13 >= 2) {
                    return false;
                }

                if (!var1.isMultiplayer) {
                    var1.setBlockMetadata(var2, var3, var4, ++var13 << 2 | var12, 2);
                    var0.size--;
                }

                return true;
            } else {
                if (var5 != Block.GRASS.id) {
                    return false;
                }

                if (!var1.isMultiplayer) {
                    var0.size--;

                    label102:
                    for (int var6 = 0; var6 < 128; var6++) {
                        int var7 = var2;
                        int var8 = var3 + 1;
                        int var9 = var4;

                        for (int var10 = 0; var10 < var6 / 16; var10++) {
                            var7 += random.nextInt(3) - 1;
                            var8 += (random.nextInt(3) - 1) * random.nextInt(3) / 2;
                            var9 += random.nextInt(3) - 1;
                            if (var1.getBlock(var7, var8 - 1, var9) != Block.GRASS.id || var1.isSolidBlock(var7, var8, var9)) {
                                continue label102;
                            }
                        }

                        if (var1.getBlock(var7, var8, var9) == 0) {
                            if (random.nextInt(10) != 0) {
                                if (Block.TALLGRASS.canSurvive(var1, var7, var8, var9)) {
                                    var1.setBlockWithMetadata(var7, var8, var9, Block.TALLGRASS.id, 1, 3);
                                }
                            } else if (random.nextInt(3) != 0) {
                                if (Block.YELLOW_FLOWER.canSurvive(var1, var7, var8, var9)) {
                                    var1.setBlock(var7, var8, var9, Block.YELLOW_FLOWER.id);
                                }
                            } else if (Block.RED_FLOWER.canSurvive(var1, var7, var8, var9)) {
                                var1.setBlock(var7, var8, var9, Block.RED_FLOWER.id);
                            }
                        }
                    }
                }

                return true;
            }
        } else {
            if (!var1.isMultiplayer) {
                if (var1.random.nextFloat() < 0.4) {
                    ((MushroomPlantBlock)Block.BY_ID[var5]).grow(var1, var2, var3, var4, var1.random);
                }

                var0.size--;
            }

            return true;
        }
    }

    @Override
    public boolean interact(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (var3 instanceof SheepEntity) {
            SheepEntity var4 = (SheepEntity)var3;
            int var5 = ColoredBlock.getBlockMetadataForItemMetadata(var1.getMetadata());
            if (!var4.isSheared() && var4.getColor() != var5) {
                var4.setColor(var5);
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static void spawnParticles(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var0.getBlock(var1, var2, var3);
        if (var4 == 0) {
            var4 = 15;
        }

        Block var6 = var5 > 0 && var5 < Block.BY_ID.length ? Block.BY_ID[var5] : null;
        if (var6 != null) {
            var6.updateShape(var0, var1, var2, var3);

            for (int var7 = 0; var7 < var4; var7++) {
                double var8 = random.nextGaussian() * 0.02;
                double var10 = random.nextGaussian() * 0.02;
                double var12 = random.nextGaussian() * 0.02;
                var0.addParticle(
                    "happyVillager", var1 + random.nextFloat(), var2 + random.nextFloat() * var6.getMaxY(), var3 + random.nextFloat(), var8, var10, var12
                );
            }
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


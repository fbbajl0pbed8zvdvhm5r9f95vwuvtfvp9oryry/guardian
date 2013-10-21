package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLogBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ColoredBlock;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.material.Material;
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
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    };
    public static final int[] COLORS = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };
    @Environment(EnvType.CLIENT)
    private Sprite[] itemSprites;

    public DyeItem() {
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
            Block var11 = var3.getBlock(var4, var5, var6);
            int var12 = var3.getBlockMetadata(var4, var5, var6);
            if (var11 == Blocks.LOG && AbstractLogBlock.getLogAxis(var12) == 3) {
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
                    int var13 = Blocks.COCOA.getPlacementMetadata(var3, var4, var5, var6, var7, var8, var9, var10, 0);
                    var3.setBlockWithMetadata(var4, var5, var6, Blocks.COCOA, var13, 2);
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
        Block var5 = var1.getBlock(var2, var3, var4);
        if (var5 instanceof Fertilizable) {
            Fertilizable var6 = (Fertilizable)var5;
            if (var6.canGrow(var1, var2, var3, var4, var1.isMultiplayer)) {
                if (!var1.isMultiplayer) {
                    if (var6.canBeFertilized(var1, var1.random, var2, var3, var4)) {
                        var6.grow(var1, var1.random, var2, var3, var4);
                    }

                    var0.size--;
                }

                return true;
            }
        }

        return false;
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
        if (var4 == 0) {
            var4 = 15;
        }

        Block var5 = var0.getBlock(var1, var2, var3);
        if (var5.getMaterial() != Material.AIR) {
            var5.updateShape(var0, var1, var2, var3);

            for (int var6 = 0; var6 < var4; var6++) {
                double var7 = random.nextGaussian() * 0.02;
                double var9 = random.nextGaussian() * 0.02;
                double var11 = random.nextGaussian() * 0.02;
                var0.addParticle(
                    "happyVillager", var1 + random.nextFloat(), var2 + random.nextFloat() * var5.getMaxY(), var3 + random.nextFloat(), var7, var9, var11
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.itemSprites = new Sprite[COLOR_NAMES.length];

        for (int var2 = 0; var2 < COLOR_NAMES.length; var2++) {
            this.itemSprites[var2] = var1.registerSprite(this.getSpriteName() + "_" + COLOR_NAMES[var2]);
        }
    }
}


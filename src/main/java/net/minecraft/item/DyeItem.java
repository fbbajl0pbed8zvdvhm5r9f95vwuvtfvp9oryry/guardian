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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (var1.getMetadata() == 15) {
            if (fertilize(var1, var3, var4)) {
                if (!var3.isClient) {
                    var3.doEvent(2005, var4, 0);
                }

                return true;
            }
        } else if (var1.getMetadata() == 3) {
            Block var9 = var3.getBlock(var4);
            int var10 = var3.getBlockMetadata(var4);
            if (var9 == Blocks.LOG && AbstractLogBlock.getLogAxis(var10) == 3) {
                if (var5 == Direction.DOWN) {
                    return false;
                }

                if (var5 == Direction.UP) {
                    return false;
                }

                var4 = var4.offset(var5);
                if (var3.isAir(var4)) {
                    int var11 = Blocks.COCOA.getPlacementMetadata(var3, var4, var5, var6, var7, var8, 0);
                    var3.setBlockWithMetadata(var4, Blocks.COCOA, var11, 2);
                    if (!var2.abilities.creativeMode) {
                        var1.size--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    public static boolean fertilize(ItemStack var0, World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        if (var3 instanceof Fertilizable) {
            Fertilizable var4 = (Fertilizable)var3;
            if (var4.canGrow(var1, var2, var1.isClient)) {
                if (!var1.isClient) {
                    if (var4.canBeFertilized(var1, var1.random, var2)) {
                        var4.grow(var1, var1.random, var2);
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
    public static void spawnParticles(World var0, BlockPos var1, int var2) {
        if (var2 == 0) {
            var2 = 15;
        }

        Block var3 = var0.getBlock(var1);
        if (var3.getMaterial() != Material.AIR) {
            var3.updateShape(var0, var1);

            for (int var4 = 0; var4 < var2; var4++) {
                double var5 = random.nextGaussian() * 0.02;
                double var7 = random.nextGaussian() * 0.02;
                double var9 = random.nextGaussian() * 0.02;
                var0.addParticle(
                    "happyVillager",
                    var1.getX() + random.nextFloat(),
                    var1.getY() + random.nextFloat() * var3.getMaxY(),
                    var1.getZ() + random.nextFloat(),
                    var5,
                    var7,
                    var9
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


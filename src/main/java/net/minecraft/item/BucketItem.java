package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class BucketItem extends Item {
    private Block liquid;

    public BucketItem(Block var1) {
        this.maxStackSize = 1;
        this.liquid = var1;
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        boolean var4 = this.liquid == Blocks.AIR;
        HitResult var5 = this.getUseTarget(var2, var3, var4);
        if (var5 == null) {
            return var1;
        }

        if (var5.type == HitResult__Type.BLOCK) {
            int var6 = var5.x;
            int var7 = var5.y;
            int var8 = var5.z;
            if (!var2.canModify(var3, var6, var7, var8)) {
                return var1;
            }

            if (var4) {
                if (!var3.canUseItemOn(var6, var7, var8, var5.face, var1)) {
                    return var1;
                }

                if (var2.getBlock(var6, var7, var8).getMaterial() == Material.WATER && var2.getBlockMetadata(var6, var7, var8) == 0) {
                    var2.removeBlock(var6, var7, var8);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.size <= 0) {
                        return new ItemStack(Items.WATER_BUCKET);
                    }

                    if (!var3.inventory.addItem(new ItemStack(Items.WATER_BUCKET))) {
                        var3.dropItem(new ItemStack(Items.WATER_BUCKET, 1, 0), false);
                    }

                    return var1;
                }

                if (var2.getBlock(var6, var7, var8).getMaterial() == Material.LAVA && var2.getBlockMetadata(var6, var7, var8) == 0) {
                    var2.removeBlock(var6, var7, var8);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.size <= 0) {
                        return new ItemStack(Items.LAVA_BUCKET);
                    }

                    if (!var3.inventory.addItem(new ItemStack(Items.LAVA_BUCKET))) {
                        var3.dropItem(new ItemStack(Items.LAVA_BUCKET, 1, 0), false);
                    }

                    return var1;
                }
            } else {
                if (this.liquid == Blocks.AIR) {
                    return new ItemStack(Items.BUCKET);
                }

                if (var5.face == 0) {
                    var7--;
                }

                if (var5.face == 1) {
                    var7++;
                }

                if (var5.face == 2) {
                    var8--;
                }

                if (var5.face == 3) {
                    var8++;
                }

                if (var5.face == 4) {
                    var6--;
                }

                if (var5.face == 5) {
                    var6++;
                }

                if (!var3.canUseItemOn(var6, var7, var8, var5.face, var1)) {
                    return var1;
                }

                if (this.place(var2, var6, var7, var8) && !var3.abilities.creativeMode) {
                    return new ItemStack(Items.BUCKET);
                }
            }
        }

        return var1;
    }

    public boolean place(World var1, int var2, int var3, int var4) {
        if (this.liquid == Blocks.AIR) {
            return false;
        }

        Material var5 = var1.getBlock(var2, var3, var4).getMaterial();
        boolean var6 = !var5.isSolid();
        if (!var1.isAir(var2, var3, var4) && !var6) {
            return false;
        }

        if (var1.dimension.yeetsWater && this.liquid == Blocks.FLOWING_WATER) {
            var1.playSound(
                var2 + 0.5F,
                var3 + 0.5F,
                var4 + 0.5F,
                "random.fizz",
                0.5F,
                2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F,
                SoundCategory.BLOCKS
            );

            for (int var7 = 0; var7 < 8; var7++) {
                var1.addParticle("largesmoke", var2 + Math.random(), var3 + Math.random(), var4 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!var1.isMultiplayer && var6 && !var5.isLiquid()) {
                var1.breakBlock(var2, var3, var4, true);
            }

            var1.setBlockWithMetadata(var2, var3, var4, this.liquid, 0, 3);
        }

        return true;
    }
}


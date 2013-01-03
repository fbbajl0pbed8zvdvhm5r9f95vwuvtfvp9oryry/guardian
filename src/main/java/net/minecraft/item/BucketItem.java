package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.passive.animal.CowEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class BucketItem extends Item {
    private int liquid;

    public BucketItem(int var1, int var2) {
        super(var1);
        this.maxStackSize = 1;
        this.liquid = var2;
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        float var4 = 1.0F;
        double var5 = var3.lastX + (var3.x - var3.lastX) * var4;
        double var7 = var3.lastY + (var3.y - var3.lastY) * var4 + 1.62 - var3.eyeHeight;
        double var9 = var3.lastZ + (var3.z - var3.lastZ) * var4;
        boolean var11 = this.liquid == 0;
        HitResult var12 = this.getUseTarget(var2, var3, var11);
        if (var12 == null) {
            return var1;
        }

        if (var12.type == HitResult__Type.BLOCK) {
            int var13 = var12.x;
            int var14 = var12.y;
            int var15 = var12.z;
            if (!var2.canModify(var3, var13, var14, var15)) {
                return var1;
            }

            if (this.liquid == 0) {
                if (!var3.canUseItemOn(var13, var14, var15, var12.face, var1)) {
                    return var1;
                }

                if (var2.getMaterial(var13, var14, var15) == Material.WATER && var2.getBlockMetadata(var13, var14, var15) == 0) {
                    var2.removeBlock(var13, var14, var15);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.size <= 0) {
                        return new ItemStack(Item.WATER_BUCKET);
                    }

                    if (!var3.inventory.addItem(new ItemStack(Item.WATER_BUCKET))) {
                        var3.dropItem(new ItemStack(Item.WATER_BUCKET.id, 1, 0));
                    }

                    return var1;
                }

                if (var2.getMaterial(var13, var14, var15) == Material.LAVA && var2.getBlockMetadata(var13, var14, var15) == 0) {
                    var2.removeBlock(var13, var14, var15);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.size <= 0) {
                        return new ItemStack(Item.LAVA_BUCKET);
                    }

                    if (!var3.inventory.addItem(new ItemStack(Item.LAVA_BUCKET))) {
                        var3.dropItem(new ItemStack(Item.LAVA_BUCKET.id, 1, 0));
                    }

                    return var1;
                }
            } else {
                if (this.liquid < 0) {
                    return new ItemStack(Item.BUCKET);
                }

                if (var12.face == 0) {
                    var14--;
                }

                if (var12.face == 1) {
                    var14++;
                }

                if (var12.face == 2) {
                    var15--;
                }

                if (var12.face == 3) {
                    var15++;
                }

                if (var12.face == 4) {
                    var13--;
                }

                if (var12.face == 5) {
                    var13++;
                }

                if (!var3.canUseItemOn(var13, var14, var15, var12.face, var1)) {
                    return var1;
                }

                if (this.place(var2, var5, var7, var9, var13, var14, var15) && !var3.abilities.creativeMode) {
                    return new ItemStack(Item.BUCKET);
                }
            }
        } else if (this.liquid == 0 && var12.entity instanceof CowEntity) {
            return new ItemStack(Item.MILK_BUCKET);
        }

        return var1;
    }

    public boolean place(World var1, double var2, double var4, double var6, int var8, int var9, int var10) {
        if (this.liquid <= 0) {
            return false;
        }

        if (!var1.isAir(var8, var9, var10) && var1.getMaterial(var8, var9, var10).isSolid()) {
            return false;
        }

        if (var1.dimension.yeetsWater && this.liquid == Block.FLOWING_WATER.id) {
            var1.playSound(var2 + 0.5, var4 + 0.5, var6 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var11 = 0; var11 < 8; var11++) {
                var1.addParticle("largesmoke", var8 + Math.random(), var9 + Math.random(), var10 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            var1.setBlockWithMetadata(var8, var9, var10, this.liquid, 0, 3);
        }

        return true;
    }
}


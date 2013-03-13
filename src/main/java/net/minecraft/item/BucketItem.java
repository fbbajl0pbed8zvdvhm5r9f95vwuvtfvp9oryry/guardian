package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.world.World;

public class BucketItem extends Item {
    private int field_4170;

    public BucketItem(int var1, int var2) {
        super(var1);
        this.maxCount = 1;
        this.field_4170 = var2;
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        float var4 = 1.0F;
        double var5 = var3.prevX + (var3.x - var3.prevX) * var4;
        double var7 = var3.prevY + (var3.y - var3.prevY) * var4 + 1.62 - var3.heightOffset;
        double var9 = var3.prevZ + (var3.z - var3.prevZ) * var4;
        boolean var11 = this.field_4170 == 0;
        BlockHitResult var12 = this.onHit(var2, var3, var11);
        if (var12 == null) {
            return var1;
        }

        if (var12.hitResult == HitResultType.TILE) {
            int var13 = var12.x;
            int var14 = var12.y;
            int var15 = var12.z;
            if (!var2.method_3637(var3, var13, var14, var15)) {
                return var1;
            }

            if (this.field_4170 == 0) {
                if (!var3.method_4570(var13, var14, var15, var12.side, var1)) {
                    return var1;
                }

                if (var2.getMaterial(var13, var14, var15) == Material.WATER && var2.getBlockData(var13, var14, var15) == 0) {
                    var2.method_4722(var13, var14, var15);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.count <= 0) {
                        return new ItemStack(Item.WATER_BUCKET);
                    }

                    if (!var3.inventory.insertStack(new ItemStack(Item.WATER_BUCKET))) {
                        var3.dropStack(new ItemStack(Item.WATER_BUCKET.id, 1, 0));
                    }

                    return var1;
                }

                if (var2.getMaterial(var13, var14, var15) == Material.LAVA && var2.getBlockData(var13, var14, var15) == 0) {
                    var2.method_4722(var13, var14, var15);
                    if (var3.abilities.creativeMode) {
                        return var1;
                    }

                    if (--var1.count <= 0) {
                        return new ItemStack(Item.LAVA_BUCKET);
                    }

                    if (!var3.inventory.insertStack(new ItemStack(Item.LAVA_BUCKET))) {
                        var3.dropStack(new ItemStack(Item.LAVA_BUCKET.id, 1, 0));
                    }

                    return var1;
                }
            } else {
                if (this.field_4170 < 0) {
                    return new ItemStack(Item.BUCKET);
                }

                if (var12.side == 0) {
                    var14--;
                }

                if (var12.side == 1) {
                    var14++;
                }

                if (var12.side == 2) {
                    var15--;
                }

                if (var12.side == 3) {
                    var15++;
                }

                if (var12.side == 4) {
                    var13--;
                }

                if (var12.side == 5) {
                    var13++;
                }

                if (!var3.method_4570(var13, var14, var15, var12.side, var1)) {
                    return var1;
                }

                if (this.method_3312(var2, var5, var7, var9, var13, var14, var15) && !var3.abilities.creativeMode) {
                    return new ItemStack(Item.BUCKET);
                }
            }
        } else if (this.field_4170 == 0 && var12.entity instanceof CowEntity) {
            return new ItemStack(Item.MILK_BUCKET);
        }

        return var1;
    }

    public boolean method_3312(World var1, double var2, double var4, double var6, int var8, int var9, int var10) {
        if (this.field_4170 <= 0) {
            return false;
        }

        if (!var1.isAir(var8, var9, var10) && var1.getMaterial(var8, var9, var10).isSolid()) {
            return false;
        }

        if (var1.dimension.waterVaporizes && this.field_4170 == Block.FLOWING_WATER.id) {
            var1.playSound(var2 + 0.5, var4 + 0.5, var6 + 0.5, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var11 = 0; var11 < 8; var11++) {
                var1.spawnParticle("largesmoke", var8 + Math.random(), var9 + Math.random(), var10 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            var1.method_4721(var8, var9, var10, this.field_4170, 0, 3);
        }

        return true;
    }
}


package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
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
        boolean var4 = this.field_4170 == 0;
        BlockHitResult var5 = this.onHit(var2, var3, var4);
        if (var5 == null) {
            return var1;
        }

        if (var5.hitResult == HitResultType.TILE) {
            int var6 = var5.x;
            int var7 = var5.y;
            int var8 = var5.z;
            if (!var2.method_3637(var3, var6, var7, var8)) {
                return var1;
            }

            if (this.field_4170 == 0) {
                if (!var3.method_4570(var6, var7, var8, var5.side, var1)) {
                    return var1;
                }

                if (var2.getMaterial(var6, var7, var8) == Material.WATER && var2.getBlockData(var6, var7, var8) == 0) {
                    var2.method_4722(var6, var7, var8);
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

                if (var2.getMaterial(var6, var7, var8) == Material.LAVA && var2.getBlockData(var6, var7, var8) == 0) {
                    var2.method_4722(var6, var7, var8);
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

                if (var5.side == 0) {
                    var7--;
                }

                if (var5.side == 1) {
                    var7++;
                }

                if (var5.side == 2) {
                    var8--;
                }

                if (var5.side == 3) {
                    var8++;
                }

                if (var5.side == 4) {
                    var6--;
                }

                if (var5.side == 5) {
                    var6++;
                }

                if (!var3.method_4570(var6, var7, var8, var5.side, var1)) {
                    return var1;
                }

                if (this.method_6320(var2, var6, var7, var8) && !var3.abilities.creativeMode) {
                    return new ItemStack(Item.BUCKET);
                }
            }
        }

        return var1;
    }

    public boolean method_6320(World var1, int var2, int var3, int var4) {
        if (this.field_4170 <= 0) {
            return false;
        }

        boolean var5 = !var1.getMaterial(var2, var3, var4).isSolid();
        if (!var1.isAir(var2, var3, var4) && !var5) {
            return false;
        }

        if (!var1.isClient && var5) {
            var1.method_4715(var2, var3, var4, true);
        }

        if (var1.dimension.waterVaporizes && this.field_4170 == Block.FLOWING_WATER.id) {
            var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var6 = 0; var6 < 8; var6++) {
                var1.spawnParticle("largesmoke", var2 + Math.random(), var3 + Math.random(), var4 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            var1.method_4721(var2, var3, var4, this.field_4170, 0, 3);
        }

        return true;
    }
}


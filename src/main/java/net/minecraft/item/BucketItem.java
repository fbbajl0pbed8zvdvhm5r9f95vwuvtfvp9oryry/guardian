package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.world.World;

public class BucketItem extends Item {
    private Block fluid;

    public BucketItem(Block var1) {
        this.maxCount = 1;
        this.fluid = var1;
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        boolean var4 = this.fluid == Blocks.AIR;
        BlockHitResult var5 = this.onHit(var2, var3, var4);
        if (var5 == null) {
            return var1;
        }

        if (var5.hitResult == HitResultType.BLOCK) {
            int var6 = var5.x;
            int var7 = var5.y;
            int var8 = var5.z;
            if (!var2.method_3637(var3, var6, var7, var8)) {
                return var1;
            }

            if (var4) {
                if (!var3.method_4570(var6, var7, var8, var5.side, var1)) {
                    return var1;
                }

                Material var9 = var2.getBlock(var6, var7, var8).getMaterial();
                int var10 = var2.getBlockData(var6, var7, var8);
                if (var9 == Material.WATER && var10 == 0) {
                    var2.method_4722(var6, var7, var8);
                    return this.fill(var1, var3, Items.WATER_BUCKET);
                }

                if (var9 == Material.LAVA && var10 == 0) {
                    var2.method_4722(var6, var7, var8);
                    return this.fill(var1, var3, Items.LAVA_BUCKET);
                }
            } else {
                if (this.fluid == Blocks.AIR) {
                    return new ItemStack(Items.BUCKET);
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
                    return new ItemStack(Items.BUCKET);
                }
            }
        }

        return var1;
    }

    private ItemStack fill(ItemStack var1, PlayerEntity var2, Item var3) {
        if (var2.abilities.creativeMode) {
            return var1;
        }

        if (--var1.count <= 0) {
            return new ItemStack(var3);
        }

        if (!var2.inventory.insertStack(new ItemStack(var3))) {
            var2.dropItem(new ItemStack(var3, 1, 0), false);
        }

        return var1;
    }

    public boolean method_6320(World var1, int var2, int var3, int var4) {
        if (this.fluid == Blocks.AIR) {
            return false;
        }

        Material var5 = var1.getBlock(var2, var3, var4).getMaterial();
        boolean var6 = !var5.isSolid();
        if (!var1.isAir(var2, var3, var4) && !var6) {
            return false;
        }

        if (var1.dimension.waterVaporizes && this.fluid == Blocks.FLOWING_WATER) {
            var1.playSound(var2 + 0.5F, var3 + 0.5F, var4 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var7 = 0; var7 < 8; var7++) {
                var1.spawnParticle("largesmoke", var2 + Math.random(), var3 + Math.random(), var4 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!var1.isClient && var6 && !var5.isFluid()) {
                var1.method_4715(var2, var3, var4, true);
            }

            var1.setBlock(var2, var3, var4, this.fluid, 0, 3);
        }

        return true;
    }
}


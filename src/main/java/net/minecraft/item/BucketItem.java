package net.minecraft.item;

import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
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
            BlockPos var6 = var5.getBlockPos();
            if (!var2.canPlayerModifyAt(var3, var6)) {
                return var1;
            }

            if (var4) {
                if (!var3.canModify(var6.offset(var5.direction), var5.direction, var1)) {
                    return var1;
                }

                BlockState var7 = var2.getBlockState(var6);
                Material var8 = var7.getBlock().getMaterial();
                if (var8 == Material.WATER && (Integer)var7.get(AbstractFluidBlock.LEVEL) == 0) {
                    var2.setAir(var6);
                    var3.incrementStat(Stats.USED[Item.getRawId(this)]);
                    return this.fill(var1, var3, Items.WATER_BUCKET);
                }

                if (var8 == Material.LAVA && (Integer)var7.get(AbstractFluidBlock.LEVEL) == 0) {
                    var2.setAir(var6);
                    var3.incrementStat(Stats.USED[Item.getRawId(this)]);
                    return this.fill(var1, var3, Items.LAVA_BUCKET);
                }
            } else {
                if (this.fluid == Blocks.AIR) {
                    return new ItemStack(Items.BUCKET);
                }

                BlockPos var9 = var6.offset(var5.direction);
                if (!var3.canModify(var9, var5.direction, var1)) {
                    return var1;
                }

                if (this.empty(var2, var9) && !var3.abilities.creativeMode) {
                    var3.incrementStat(Stats.USED[Item.getRawId(this)]);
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

    public boolean empty(World var1, BlockPos var2) {
        if (this.fluid == Blocks.AIR) {
            return false;
        }

        Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
        boolean var4 = !var3.isSolid();
        if (!var1.isAir(var2) && !var4) {
            return false;
        }

        if (var1.dimension.doesWaterVaporize() && this.fluid == Blocks.FLOWING_WATER) {
            int var5 = var2.getX();
            int var6 = var2.getY();
            int var7 = var2.getZ();
            var1.playSound(var5 + 0.5F, var6 + 0.5F, var7 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var8 = 0; var8 < 8; var8++) {
                var1.addParticle(ParticleType.SMOKE_LARGE, var5 + Math.random(), var6 + Math.random(), var7 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!var1.isClient && var4 && !var3.isFluid()) {
                var1.removeBlock(var2, true);
            }

            var1.setBlockState(var2, this.fluid.getDefaultState(), 3);
        }

        return true;
    }
}


package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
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
            BlockPos var6 = var5.getPos();
            if (!var2.canModify(var3, var6)) {
                return var1;
            }

            if (var4) {
                if (!var3.canUseItemOn(var6.offset(var5.face), var5.face, var1)) {
                    return var1;
                }

                BlockState var7 = var2.getBlockState(var6);
                Material var8 = var7.getBlock().getMaterial();
                if (var8 == Material.WATER && (Integer)var7.get(LiquidBlock.LEVEL) == 0) {
                    var2.removeBlock(var6);
                    var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                    return this.fill(var1, var3, Items.WATER_BUCKET);
                }

                if (var8 == Material.LAVA && (Integer)var7.get(LiquidBlock.LEVEL) == 0) {
                    var2.removeBlock(var6);
                    var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                    return this.fill(var1, var3, Items.LAVA_BUCKET);
                }
            } else {
                if (this.liquid == Blocks.AIR) {
                    return new ItemStack(Items.BUCKET);
                }

                BlockPos var9 = var6.offset(var5.face);
                if (!var3.canUseItemOn(var9, var5.face, var1)) {
                    return var1;
                }

                if (this.place(var2, var9) && !var3.abilities.creativeMode) {
                    var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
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

        if (--var1.size <= 0) {
            return new ItemStack(var3);
        }

        if (!var2.inventory.addItem(new ItemStack(var3))) {
            var2.dropItem(new ItemStack(var3, 1, 0), false);
        }

        return var1;
    }

    public boolean place(World var1, BlockPos var2) {
        if (this.liquid == Blocks.AIR) {
            return false;
        }

        Material var3 = var1.getBlockState(var2).getBlock().getMaterial();
        boolean var4 = !var3.isSolid();
        if (!var1.isAir(var2) && !var4) {
            return false;
        }

        if (var1.dimension.yeetsWater() && this.liquid == Blocks.FLOWING_WATER) {
            int var5 = var2.getX();
            int var6 = var2.getY();
            int var7 = var2.getZ();
            var1.playSound(var5 + 0.5F, var6 + 0.5F, var7 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F);

            for (int var8 = 0; var8 < 8; var8++) {
                var1.addParticle(ParticleType.SMOKE_LARGE, var5 + Math.random(), var6 + Math.random(), var7 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!var1.isClient && var4 && !var3.isLiquid()) {
                var1.breakBlock(var2, true);
            }

            var1.setBlockState(var2, this.liquid.defaultState(), 3);
        }

        return true;
    }
}


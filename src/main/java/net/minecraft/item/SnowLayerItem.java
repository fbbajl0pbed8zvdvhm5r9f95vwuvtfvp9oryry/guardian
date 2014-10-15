package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SnowLayerItem extends BlockItem {
    public SnowLayerItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        BlockPos var11 = var4;
        if ((var5 != Direction.UP || var10 != this.block) && !var10.canBeReplaced(var3, var4)) {
            var11 = var4.offset(var5);
            var9 = var3.getBlockState(var11);
            var10 = var9.getBlock();
        }

        if (var10 == this.block) {
            int var12 = (Integer)var9.get(SnowLayerBlock.LAYERS);
            if (var12 <= 7) {
                BlockState var13 = var9.set(SnowLayerBlock.LAYERS, var12 + 1);
                Box var14 = this.block.getCollisionShape(var3, var11, var13);
                if (var14 != null && var3.isUnobstructed(var14) && var3.setBlockState(var11, var13, 2)) {
                    var3.playSound(
                        var11.getX() + 0.5F,
                        var11.getY() + 0.5F,
                        var11.getZ() + 0.5F,
                        this.block.sounds.getPlacing(),
                        (this.block.sounds.getVolume() + 1.0F) / 2.0F,
                        this.block.sounds.getPitch() * 0.8F
                    );
                    var1.size--;
                    return true;
                }
            }
        }

        return super.useOn(var1, var2, var3, var11, var5, var6, var7, var8);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }
}


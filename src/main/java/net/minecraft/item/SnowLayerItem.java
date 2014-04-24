package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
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

        Block var9 = var3.getBlock(var4);
        if (var9 == Blocks.SNOW_LAYER) {
            int var10 = var3.getBlockMetadata(var4);
            int var11 = var10 & 7;
            if (var11 <= 6 && var3.isUnobstructed(this.block.getCollisionShape(var3, var4)) && var3.setBlockMetadata(var4, var11 + 1 | var10 & -8, 2)) {
                var3.playSound(
                    var4.getX() + 0.5F,
                    var4.getY() + 0.5F,
                    var4.getZ() + 0.5F,
                    this.block.sounds.getPlacing(),
                    (this.block.sounds.getVolume() + 1.0F) / 2.0F,
                    this.block.sounds.getPitch() * 0.8F
                );
                var1.size--;
                return true;
            }
        }

        return super.useOn(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }
}


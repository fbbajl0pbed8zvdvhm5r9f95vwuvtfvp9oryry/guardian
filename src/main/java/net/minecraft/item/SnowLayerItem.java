package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SnowLayerItem extends BlockItem {
    public SnowLayerItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var1.count == 0) {
            return false;
        }

        if (!var2.canModify(var4, var5, var1)) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (var10 != this.block && var5 != Direction.UP) {
            var4 = var4.offset(var5);
            var9 = var3.getBlockState(var4);
            var10 = var9.getBlock();
        }

        if (var10 == this.block) {
            int var11 = (Integer)var9.get(SnowLayerBlock.LAYERS);
            if (var11 <= 7) {
                BlockState var12 = var9.with(SnowLayerBlock.LAYERS, var11 + 1);
                if (var3.hasEntityIn(this.block.getCollisionBox(var3, var4, var12)) && var3.setBlockState(var4, var12, 2)) {
                    var3.playSound(
                        var4.getX() + 0.5F,
                        var4.getY() + 0.5F,
                        var4.getZ() + 0.5F,
                        this.block.soundGroup.getPlaceId(),
                        (this.block.soundGroup.getVolume() + 1.0F) / 2.0F,
                        this.block.soundGroup.getPitch() * 0.8F
                    );
                    var1.count--;
                    return true;
                }
            }
        }

        return super.use(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }
}


package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private Block block;

    public PlaceableItem(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (var10 == Blocks.SNOW_LAYER && (Integer)var9.get(SnowLayerBlock.LAYERS) < 1) {
            var5 = Direction.UP;
        } else if (!var10.canBeReplaced(var3, var4)) {
            var4 = var4.offset(var5);
        }

        if (!var2.canUseItemOn(var4, var5, var1)) {
            return false;
        }

        if (var1.size == 0) {
            return false;
        }

        if (var3.canPlace(this.block, var4, false, var5, null, var1)) {
            BlockState var11 = this.block.getPlacementState(var3, var4, var5, var6, var7, var8, 0, var2);
            if (var3.setBlockState(var4, var11, 3)) {
                var11 = var3.getBlockState(var4);
                if (var11.getBlock() == this.block) {
                    BlockItem.setBlockNbt(var3, var4, var1);
                    var11.getBlock().onPlaced(var3, var4, var11, var2, var1);
                }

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

        return false;
    }
}


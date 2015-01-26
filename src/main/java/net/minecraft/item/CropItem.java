package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CropItem extends FoodItem {
    private Block plant;
    private Block soil;

    public CropItem(int i, float f, Block block, Block block2) {
        super(i, f, false);
        this.plant = block;
        this.soil = block2;
    }

    @Override
    public boolean useOn(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, Direction direction, float f, float g, float h) {
        if (direction != Direction.UP) {
            return false;
        } else if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return false;
        } else if (world.getBlockState(blockPos).getBlock() == this.soil && world.isAir(blockPos.up())) {
            world.setBlockState(blockPos.up(), this.plant.defaultState());
            itemStack.size--;
            return true;
        } else {
            return false;
        }
    }
}


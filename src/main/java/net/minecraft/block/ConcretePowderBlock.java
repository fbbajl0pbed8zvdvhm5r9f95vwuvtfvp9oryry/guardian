package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ConcretePowderBlock extends FallingBlock {
    private final BlockState concrete;

    public ConcretePowderBlock(DyeColor dyeColor, Block block) {
        super(Material.SAND, dyeColor.getMapColor());
        this.concrete = block.defaultState();
    }

    @Override
    public void land(World world, BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (blockState2.getMaterial().isLiquid()) {
            world.setBlockState(blockPos, this.concrete, 3);
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        return !blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos()).getMaterial().isLiquid() && !isNextToLiquid(world, blockPos)
            ? super.getPlacementState(blockPlaceContext)
            : this.concrete;
    }

    private static boolean isNextToLiquid(World world, BlockPos blockPos) {
        boolean bl = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN) {
                mutable.set(blockPos).move(direction);
                if (world.getBlockState(mutable).getMaterial().isLiquid()) {
                    bl = true;
                    break;
                }
            }
        }

        return bl;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return isNextToLiquid(world, blockPos) ? this.concrete : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }
}


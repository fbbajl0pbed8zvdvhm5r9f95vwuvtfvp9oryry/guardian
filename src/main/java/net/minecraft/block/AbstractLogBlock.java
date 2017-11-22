package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AbstractLogBlock extends AxisBlock {
    private final MapColor color;

    public AbstractLogBlock(Material material, MapColor mapColor, MapColor mapColor2) {
        super(material, mapColor);
        this.color = mapColor2;
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            int i = 4;
            int j = 5;
            if (world.isAreaLoaded(blockPos.add(-5, -5, -5), blockPos.add(5, 5, 5))) {
                for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-4, -4, -4), blockPos.add(4, 4, 4))) {
                    BlockState blockState3 = world.getBlockState(blockPos2);
                    if (blockState3.getMaterial() == Material.LEAVES && !blockState3.get(LeavesBlock.CHECK_DECAY)) {
                        world.setBlockState(blockPos2, blockState3.set(LeavesBlock.CHECK_DECAY, true), 4);
                    }
                }
            }
        }
    }

    @Override
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.get(AXIS) == Direction.Axis.Y ? this.color : this.mapColor;
    }
}


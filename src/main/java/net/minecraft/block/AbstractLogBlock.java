package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

public class AbstractLogBlock extends AxisBlock {
    private final MapColor color;

    public AbstractLogBlock(MapColor mapColor, Block.Properties properties) {
        super(properties);
        this.color = mapColor;
    }

    @Override
    public MapColor getMapColor(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(AXIS) == Direction.Axis.Y ? this.color : this.mapColor;
    }
}


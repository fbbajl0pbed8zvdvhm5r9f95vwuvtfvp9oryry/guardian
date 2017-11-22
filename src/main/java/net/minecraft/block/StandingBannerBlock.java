package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StandingBannerBlock extends BannerBlock {
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);
    private static final Map<DyeColor, Block> BLOCKS_BY_COLOR = Maps.newHashMap();
    private static final VoxelShape SHAPE = VoxelShapes.block(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);

    public StandingBannerBlock(DyeColor dyeColor) {
        super(dyeColor);
        this.setDefaultState(this.stateDefinition.any().set(ROTATION, 0));
        BLOCKS_BY_COLOR.put(dyeColor, this);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return world.getBlockState(blockPos.down()).getMaterial().isSolid();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(ROTATION, MathHelper.floor((180.0F + blockPlaceContext.getRotation()) * 16.0F / 360.0F + 0.5) & 15);
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction == Direction.DOWN && !blockState.getOutlineShape(world, blockPos)
            ? Blocks.AIR.defaultState()
            : super.updateShape(blockState, direction, blockState2, world, blockPos, blockPos2);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(ROTATION, blockRotation.apply(blockState.get(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(ROTATION, blockMirror.apply(blockState.get(ROTATION), 16));
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, ROTATION);
    }

    public static Block byColor(DyeColor dyeColor) {
        return BLOCKS_BY_COLOR.getOrDefault(dyeColor, Blocks.WHITE_BANNER);
    }
}


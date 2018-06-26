package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class EndPortalFrameBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty EYE = net.minecraft.state.property.Properties.EYE;
    protected static final VoxelShape SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 13.0, 16.0);
    protected static final VoxelShape EYE_SHAPE = Block.block(4.0, 13.0, 4.0, 12.0, 16.0, 12.0);
    protected static final VoxelShape COMBINED_SHAPE = VoxelShapes.or(SHAPE, EYE_SHAPE);
    private static BlockPattern PORTAL_PATTERN;

    public EndPortalFrameBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(EYE, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.get(EYE) ? COMBINED_SHAPE : SHAPE;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite()).set(EYE, false);
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return blockState.get(EYE) ? 15 : 0;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, EYE);
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    public static BlockPattern getPortalPattern() {
        if (PORTAL_PATTERN == null) {
            PORTAL_PATTERN = BlockPatternBuilder.start()
                .aisle("?vvv?", ">???<", ">???<", ">???<", "?^^^?")
                .with('?', BlockPointer.hasState(BlockStatePredicate.ALWAYS))
                .with(
                    '^',
                    BlockPointer.hasState(
                        BlockStatePredicate.of(Blocks.END_PORTAL_FRAME).with(EYE, Predicates.equalTo(true)).with(FACING, Predicates.equalTo(Direction.SOUTH))
                    )
                )
                .with(
                    '>',
                    BlockPointer.hasState(
                        BlockStatePredicate.of(Blocks.END_PORTAL_FRAME).with(EYE, Predicates.equalTo(true)).with(FACING, Predicates.equalTo(Direction.WEST))
                    )
                )
                .with(
                    'v',
                    BlockPointer.hasState(
                        BlockStatePredicate.of(Blocks.END_PORTAL_FRAME).with(EYE, Predicates.equalTo(true)).with(FACING, Predicates.equalTo(Direction.NORTH))
                    )
                )
                .with(
                    '<',
                    BlockPointer.hasState(
                        BlockStatePredicate.of(Blocks.END_PORTAL_FRAME).with(EYE, Predicates.equalTo(true)).with(FACING, Predicates.equalTo(Direction.EAST))
                    )
                )
                .build();
        }

        return PORTAL_PATTERN;
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}


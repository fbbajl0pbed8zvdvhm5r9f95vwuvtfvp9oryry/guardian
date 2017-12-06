package net.minecraft.block;

import com.google.common.base.Predicates;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class EndPortalFrameBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty EYE = BooleanProperty.of("eye");
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
    protected static final VoxelShape EYE_SHAPE = VoxelShapes.block(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
    protected static final VoxelShape COMBINED_SHAPE = VoxelShapes.or(SHAPE, EYE_SHAPE);
    private static BlockPattern PORTAL_PATTERN;

    public EndPortalFrameBlock() {
        super(Material.STONE, MapColor.GREEN);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(EYE, false));
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, EYE);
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
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? FaceShape.SOLID : FaceShape.UNDEFINED;
    }
}


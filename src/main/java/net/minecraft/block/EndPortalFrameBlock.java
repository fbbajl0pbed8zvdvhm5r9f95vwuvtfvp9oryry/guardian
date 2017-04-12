package net.minecraft.block;

import com.google.common.base.Predicates;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.pattern.BlockPattern;
import net.minecraft.block.pattern.BlockPatternBuilder;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class EndPortalFrameBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty EYE = BooleanProperty.of("eye");
    protected static final Box SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
    protected static final Box EYE_SHAPE = new Box(0.3125, 0.8125, 0.3125, 0.6875, 1.0, 0.6875);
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
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        addCollision(blockPos, box, list, SHAPE);
        if (world.getBlockState(blockPos).get(EYE)) {
            addCollision(blockPos, box, list, EYE_SHAPE);
        }
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, livingEntity.getHorizontalFacing().getOpposite()).set(EYE, false);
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
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(EYE, (i & 4) != 0).set(FACING, Direction.byIdHorizontal(i & 3));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(EYE)) {
            i |= 4;
        }

        return i;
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


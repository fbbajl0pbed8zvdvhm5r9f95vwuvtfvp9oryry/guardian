package net.minecraft.block;

import java.util.Random;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block implements Bucketable, LiquidBlockContainer {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<StairsBlock.Half> HALF = EnumProperty.of("half", StairsBlock.Half.class);
    public static final EnumProperty<StairsBlock.Shape> SHAPE = EnumProperty.of("shape", StairsBlock.Shape.class);
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    protected static final VoxelShape TOP_BASE_SHAPE = SlabBlock.TOP_SHAPE;
    protected static final VoxelShape BOTTOM_BASE_SHAPE = SlabBlock.BOTTOM_SHAPE;
    protected static final VoxelShape TOP_NORTH_WEST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.5, 0.5, 0.5);
    protected static final VoxelShape TOP_SOUTH_WEST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.5, 0.5, 0.5, 1.0);
    protected static final VoxelShape BOTTOM_NORTH_WEST_SHAPE = VoxelShapes.block(0.0, 0.5, 0.0, 0.5, 1.0, 0.5);
    protected static final VoxelShape BOTTOM_SOUTH_WEST_SHAPE = VoxelShapes.block(0.0, 0.5, 0.5, 0.5, 1.0, 1.0);
    protected static final VoxelShape TOP_NORTH_EAST_SHAPE = VoxelShapes.block(0.5, 0.0, 0.0, 1.0, 0.5, 0.5);
    protected static final VoxelShape TOP_SOUTH_EAST_SHAPE = VoxelShapes.block(0.5, 0.0, 0.5, 1.0, 0.5, 1.0);
    protected static final VoxelShape BOTTOM_NORTH_EAST_SHAPE = VoxelShapes.block(0.5, 0.5, 0.0, 1.0, 1.0, 0.5);
    protected static final VoxelShape BOTTOM_SOUTH_EAST_SHAPE = VoxelShapes.block(0.5, 0.5, 0.5, 1.0, 1.0, 1.0);
    protected static final VoxelShape[] TOP_SHAPES = makeShapes(
        TOP_BASE_SHAPE, TOP_NORTH_WEST_SHAPE, TOP_NORTH_EAST_SHAPE, TOP_SOUTH_WEST_SHAPE, TOP_SOUTH_EAST_SHAPE
    );
    protected static final VoxelShape[] BOTTOM_SHAPES = makeShapes(
        BOTTOM_BASE_SHAPE, BOTTOM_NORTH_WEST_SHAPE, BOTTOM_NORTH_EAST_SHAPE, BOTTOM_SOUTH_WEST_SHAPE, BOTTOM_SOUTH_EAST_SHAPE
    );
    private static final int[] SHAPE_INDICES = new int[]{12, 5, 3, 10, 14, 13, 7, 11, 13, 7, 11, 14, 8, 4, 1, 2, 4, 1, 2, 8};
    private final Block baseBlock;
    private final BlockState baseState;

    private static VoxelShape[] makeShapes(
        VoxelShape voxelShape, VoxelShape voxelShape2, VoxelShape voxelShape3, VoxelShape voxelShape4, VoxelShape voxelShape5
    ) {
        return IntStream.range(0, 16).mapToObj(i -> makeShape(i, voxelShape, voxelShape2, voxelShape3, voxelShape4, voxelShape5)).toArray(VoxelShape[]::new);
    }

    private static VoxelShape makeShape(
        int i, VoxelShape voxelShape, VoxelShape voxelShape2, VoxelShape voxelShape3, VoxelShape voxelShape4, VoxelShape voxelShape5
    ) {
        VoxelShape voxelShape6 = voxelShape;
        if ((i & 1) != 0) {
            voxelShape6 = VoxelShapes.or(voxelShape6, voxelShape2);
        }

        if ((i & 2) != 0) {
            voxelShape6 = VoxelShapes.or(voxelShape6, voxelShape3);
        }

        if ((i & 4) != 0) {
            voxelShape6 = VoxelShapes.or(voxelShape6, voxelShape4);
        }

        if ((i & 8) != 0) {
            voxelShape6 = VoxelShapes.or(voxelShape6, voxelShape5);
        }

        return voxelShape6;
    }

    protected StairsBlock(BlockState blockState, Block.Properties properties) {
        super(properties);
        this.setDefaultState(
            this.stateDefinition
                .any()
                .set(FACING, Direction.NORTH)
                .set(HALF, StairsBlock.Half.BOTTOM)
                .set(SHAPE, StairsBlock.Shape.STRAIGHT)
                .set(WATERLOGGED, false)
        );
        this.baseBlock = blockState.getBlock();
        this.baseState = blockState;
    }

    @Override
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockView.getMaxLight();
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return (blockState.get(HALF) == StairsBlock.Half.TOP ? TOP_SHAPES : BOTTOM_SHAPES)[SHAPE_INDICES[this.getShapeIndex(blockState)]];
    }

    private int getShapeIndex(BlockState blockState) {
        return blockState.get(SHAPE).ordinal() * 4 + blockState.get(FACING).getIdHorizontal();
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction == Direction.UP == (blockState.get(HALF) == StairsBlock.Half.TOP) ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }

        StairsBlock.Shape shape = blockState.get(SHAPE);
        if (shape != StairsBlock.Shape.OUTER_LEFT && shape != StairsBlock.Shape.OUTER_RIGHT) {
            Direction direction2 = blockState.get(FACING);
            switch (shape) {
                case STRAIGHT:
                    return direction2 == direction ? FaceShape.SOLID : FaceShape.UNDEFINED;
                case INNER_LEFT:
                    return direction2 != direction && direction2 != direction.clockwiseY() ? FaceShape.UNDEFINED : FaceShape.SOLID;
                case INNER_RIGHT:
                    return direction2 != direction && direction2 != direction.counterClockwiseY() ? FaceShape.UNDEFINED : FaceShape.SOLID;
                default:
                    return FaceShape.UNDEFINED;
            }
        } else {
            return FaceShape.UNDEFINED;
        }
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.baseBlock.randomDisplayTick(blockState, world, blockPos, random);
    }

    @Override
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.baseState.startMining(world, blockPos, playerEntity);
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        this.baseBlock.onBroken(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        return this.baseState.getLightColor(blockLightView, blockPos);
    }

    @Override
    public float getBlastResistance(Entity entity) {
        return this.baseBlock.getBlastResistance(entity);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Override
    public int getTickRate(WorldAccess worldAccess) {
        return this.baseBlock.getTickRate(worldAccess);
    }

    @Override
    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return this.baseBlock.applyMaterialDrag(world, blockPos, entity, vec3d);
    }

    @Override
    public boolean canRayTrace() {
        return this.baseBlock.canRayTrace();
    }

    @Override
    public boolean canRayTrace(BlockState blockState) {
        return this.baseBlock.canRayTrace(blockState);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState.getBlock()) {
            this.baseState.neighborChanged(world, blockPos, Blocks.AIR, blockPos);
            this.baseBlock.onAdded(this.baseState, world, blockPos, blockState2);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            this.baseState.onRemoved(world, blockPos, blockState2);
        }
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        this.baseBlock.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(WATERLOGGED)) {
            this.getFluidState(blockState).m_75674090(world, blockPos);
        }

        this.baseBlock.tick(blockState, world, blockPos, random);
    }

    @Override
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return this.baseState.use(world, blockPos, playerEntity, interactionHand, Direction.DOWN, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
        this.baseBlock.onExploded(world, blockPos, explosion);
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return blockState.get(HALF) == StairsBlock.Half.TOP;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Direction direction = blockPlaceContext.getFace();
        FluidState fluidState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos()).getFluidState();
        BlockState blockState = this.defaultState()
            .set(FACING, blockPlaceContext.getFacing())
            .set(
                HALF,
                direction != Direction.DOWN && (direction == Direction.UP || !(blockPlaceContext.getFaceY() > 0.5))
                    ? StairsBlock.Half.BOTTOM
                    : StairsBlock.Half.TOP
            )
            .set(WATERLOGGED, fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling());
        return blockState.set(SHAPE, getStairShape(blockState, blockPlaceContext.getWorld(), blockPlaceContext.getPos()));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.scheduleTick(blockPos, this, Fluids.EMPTY.getTickRate(worldAccess));
        }

        return direction.getAxis().isHorizontal() ? blockState.set(SHAPE, getStairShape(blockState, worldAccess, blockPos)) : blockState;
    }

    private static StairsBlock.Shape getStairShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        if (isStair(blockState2) && blockState.get(HALF) == blockState2.get(HALF)) {
            Direction direction2 = blockState2.get(FACING);
            if (direction2.getAxis() != blockState.get(FACING).getAxis()
                && isStairSameHalfSameFacing(blockState, worldView, blockPos, direction2.getOpposite())) {
                if (direction2 == direction.counterClockwiseY()) {
                    return StairsBlock.Shape.OUTER_LEFT;
                }

                return StairsBlock.Shape.OUTER_RIGHT;
            }
        }

        BlockState blockState3 = worldView.getBlockState(blockPos.offset(direction.getOpposite()));
        if (isStair(blockState3) && blockState.get(HALF) == blockState3.get(HALF)) {
            Direction direction3 = blockState3.get(FACING);
            if (direction3.getAxis() != blockState.get(FACING).getAxis() && isStairSameHalfSameFacing(blockState, worldView, blockPos, direction3)) {
                if (direction3 == direction.counterClockwiseY()) {
                    return StairsBlock.Shape.INNER_LEFT;
                }

                return StairsBlock.Shape.INNER_RIGHT;
            }
        }

        return StairsBlock.Shape.STRAIGHT;
    }

    private static boolean isStairSameHalfSameFacing(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState2 = worldView.getBlockState(blockPos.offset(direction));
        return !isStair(blockState2) || blockState2.get(FACING) != blockState.get(FACING) || blockState2.get(HALF) != blockState.get(HALF);
    }

    public static boolean isStair(BlockState blockState) {
        return blockState.getBlock() instanceof StairsBlock;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        Direction direction = blockState.get(FACING);
        StairsBlock.Shape shape = blockState.get(SHAPE);
        switch (blockMirror) {
            case LEFT_RIGHT:
                if (direction.getAxis() == Direction.Axis.Z) {
                    switch (shape) {
                        case INNER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        case INNER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case OUTER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                        default:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180);
                    }
                }
                break;
            case FRONT_BACK:
                if (direction.getAxis() == Direction.Axis.X) {
                    switch (shape) {
                        case STRAIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180);
                        case INNER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case INNER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        case OUTER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                    }
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, HALF, SHAPE, WATERLOGGED);
    }

    @Override
    public Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(WATERLOGGED)) {
            worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, false), 3);
            return Fluids.EMPTY;
        } else {
            return Fluids.LAVA;
        }
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return blockState.get(WATERLOGGED) ? Fluids.EMPTY.createState(8, false, true) : super.getFluidState(blockState);
    }

    @Override
    public boolean canPlaceLiquid(WorldView worldView, BlockPos blockPos, BlockState blockState, Fluid fluid) {
        return !blockState.get(WATERLOGGED) && fluid == Fluids.EMPTY;
    }

    @Override
    public boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (!blockState.get(WATERLOGGED) && fluidState.getFluid() == Fluids.EMPTY) {
            if (!worldAccess.isClient()) {
                worldAccess.setBlockState(blockPos, blockState.set(WATERLOGGED, true), 3);
                worldAccess.scheduleTick(blockPos, this, fluidState.getFluid().getTickRate(worldAccess));
            }

            return true;
        } else {
            return false;
        }
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }

    public enum Shape implements StringSerializable {
        STRAIGHT("straight"),
        INNER_LEFT("inner_left"),
        INNER_RIGHT("inner_right"),
        OUTER_LEFT("outer_left"),
        OUTER_RIGHT("outer_right");

        private final String key;

        Shape(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}


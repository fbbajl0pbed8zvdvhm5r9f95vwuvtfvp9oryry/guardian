package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<StairsBlock.Half> HALF = EnumProperty.of("half", StairsBlock.Half.class);
    public static final EnumProperty<StairsBlock.Shape> SHAPE = EnumProperty.of("shape", StairsBlock.Shape.class);
    protected static final Box TOP_BASE_SHAPE = new Box(0.0, 0.5, 0.0, 1.0, 1.0, 1.0);
    protected static final Box BOTTOM_WEST_SHAPE = new Box(0.0, 0.5, 0.0, 0.5, 1.0, 1.0);
    protected static final Box BOTTOM_EAST_SHAPE = new Box(0.5, 0.5, 0.0, 1.0, 1.0, 1.0);
    protected static final Box BOTTOM_NORTH_SHAPE = new Box(0.0, 0.5, 0.0, 1.0, 1.0, 0.5);
    protected static final Box BOTTOM_SOUTH_SHAPE = new Box(0.0, 0.5, 0.5, 1.0, 1.0, 1.0);
    protected static final Box BOTTOM_NORTH_WEST_SHAPE = new Box(0.0, 0.5, 0.0, 0.5, 1.0, 0.5);
    protected static final Box BOTTOM_NORTH_EAST_SHAPE = new Box(0.5, 0.5, 0.0, 1.0, 1.0, 0.5);
    protected static final Box BOTTOM_SOUTH_WEST_SHAPE = new Box(0.0, 0.5, 0.5, 0.5, 1.0, 1.0);
    protected static final Box BOTTOM_SOUTH_EAST_SHAPE = new Box(0.5, 0.5, 0.5, 1.0, 1.0, 1.0);
    protected static final Box BOTTOM_BASE_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected static final Box TOP_WEST_SHAPE = new Box(0.0, 0.0, 0.0, 0.5, 0.5, 1.0);
    protected static final Box TOP_EAST_SHAPE = new Box(0.5, 0.0, 0.0, 1.0, 0.5, 1.0);
    protected static final Box TOP_NORTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.5, 0.5);
    protected static final Box TOP_SOUTH_SHAPE = new Box(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
    protected static final Box TOP_NORTH_WEST_SHAPE = new Box(0.0, 0.0, 0.0, 0.5, 0.5, 0.5);
    protected static final Box TOP_NORTH_EAST_SHAPE = new Box(0.5, 0.0, 0.0, 1.0, 0.5, 0.5);
    protected static final Box TOP_SOUTH_WEST_SHAPE = new Box(0.0, 0.0, 0.5, 0.5, 0.5, 1.0);
    protected static final Box TOP_SOUTH_EAST_SHAPE = new Box(0.5, 0.0, 0.5, 1.0, 0.5, 1.0);
    private final Block baseBlock;
    private final BlockState baseState;

    protected StairsBlock(BlockState blockState) {
        super(blockState.getBlock().material);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(HALF, StairsBlock.Half.BOTTOM).set(SHAPE, StairsBlock.Shape.STRAIGHT));
        this.baseBlock = blockState.getBlock();
        this.baseState = blockState;
        this.setStrength(this.baseBlock.miningTime);
        this.setBlastResistance(this.baseBlock.blastResistance / 3.0F);
        this.setSounds(this.baseBlock.sounds);
        this.setOpacity(255);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity, boolean bl) {
        if (!bl) {
            blockState = this.resolveVirtualProperties(blockState, world, blockPos);
        }

        for (Box box2 : getCollisionShapes(blockState)) {
            addCollision(blockPos, box, list, box2);
        }
    }

    private static List<Box> getCollisionShapes(BlockState blockState) {
        List<Box> list = Lists.newArrayList();
        boolean bl = blockState.get(HALF) == StairsBlock.Half.TOP;
        list.add(bl ? TOP_BASE_SHAPE : BOTTOM_BASE_SHAPE);
        StairsBlock.Shape shape = blockState.get(SHAPE);
        if (shape == StairsBlock.Shape.STRAIGHT || shape == StairsBlock.Shape.INNER_LEFT || shape == StairsBlock.Shape.INNER_RIGHT) {
            list.add(getCollisionShapeForInnerStep(blockState));
        }

        if (shape != StairsBlock.Shape.STRAIGHT) {
            list.add(getCollisionShapeForOuterStep(blockState));
        }

        return list;
    }

    private static Box getCollisionShapeForInnerStep(BlockState blockState) {
        boolean bl = blockState.get(HALF) == StairsBlock.Half.TOP;
        switch ((Direction)blockState.get(FACING)) {
            case NORTH:
            default:
                return bl ? TOP_NORTH_SHAPE : BOTTOM_NORTH_SHAPE;
            case SOUTH:
                return bl ? TOP_SOUTH_SHAPE : BOTTOM_SOUTH_SHAPE;
            case WEST:
                return bl ? TOP_WEST_SHAPE : BOTTOM_WEST_SHAPE;
            case EAST:
                return bl ? TOP_EAST_SHAPE : BOTTOM_EAST_SHAPE;
        }
    }

    private static Box getCollisionShapeForOuterStep(BlockState blockState) {
        Direction direction = blockState.get(FACING);
        Direction direction2;
        switch ((StairsBlock.Shape)blockState.get(SHAPE)) {
            case OUTER_LEFT:
            default:
                direction2 = direction;
                break;
            case OUTER_RIGHT:
                direction2 = direction.clockwiseY();
                break;
            case INNER_RIGHT:
                direction2 = direction.getOpposite();
                break;
            case INNER_LEFT:
                direction2 = direction.counterClockwiseY();
        }

        boolean bl = blockState.get(HALF) == StairsBlock.Half.TOP;
        switch (direction2) {
            case NORTH:
            default:
                return bl ? TOP_NORTH_WEST_SHAPE : BOTTOM_NORTH_WEST_SHAPE;
            case SOUTH:
                return bl ? TOP_SOUTH_EAST_SHAPE : BOTTOM_SOUTH_EAST_SHAPE;
            case WEST:
                return bl ? TOP_SOUTH_WEST_SHAPE : BOTTOM_SOUTH_WEST_SHAPE;
            case EAST:
                return bl ? TOP_NORTH_EAST_SHAPE : BOTTOM_NORTH_EAST_SHAPE;
        }
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        blockState = this.resolveVirtualProperties(blockState, worldView, blockPos);
        if (direction.getAxis() == Direction.Axis.Y) {
            return direction == Direction.UP == (blockState.get(HALF) == StairsBlock.Half.TOP) ? FaceShape.SOLID : FaceShape.UNDEFINED;
        }

        StairsBlock.Shape shape = blockState.get(SHAPE);
        if (shape != StairsBlock.Shape.OUTER_LEFT && shape != StairsBlock.Shape.OUTER_RIGHT) {
            Direction direction2 = blockState.get(FACING);
            switch (shape) {
                case INNER_RIGHT:
                    return direction2 != direction && direction2 != direction.counterClockwiseY() ? FaceShape.UNDEFINED : FaceShape.SOLID;
                case INNER_LEFT:
                    return direction2 != direction && direction2 != direction.clockwiseY() ? FaceShape.UNDEFINED : FaceShape.SOLID;
                case STRAIGHT:
                    return direction2 == direction ? FaceShape.SOLID : FaceShape.UNDEFINED;
                default:
                    return FaceShape.UNDEFINED;
            }
        } else {
            return FaceShape.UNDEFINED;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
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
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.baseBlock.startMining(world, blockPos, playerEntity);
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        this.baseBlock.onBroken(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.baseState.getLightColor(worldView, blockPos);
    }

    @Override
    public float getBlastResistance(Entity entity) {
        return this.baseBlock.getBlastResistance(entity);
    }

    @Override
    public int getTickRate(World world) {
        return this.baseBlock.getTickRate(world);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(BlockState blockState, World world, BlockPos blockPos) {
        return this.baseState.getOutlineShape(world, blockPos);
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
    public boolean canRayTrace(BlockState blockState, boolean bl) {
        return this.baseBlock.canRayTrace(blockState, bl);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return this.baseBlock.canBePlaced(world, blockPos);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.baseState.neighborChanged(world, blockPos, Blocks.AIR, blockPos);
        this.baseBlock.onAdded(world, blockPos, this.baseState);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        this.baseBlock.onRemoved(world, blockPos, this.baseState);
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        this.baseBlock.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.baseBlock.tick(world, blockPos, blockState, random);
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return this.baseBlock.use(world, blockPos, this.baseState, playerEntity, interactionHand, Direction.DOWN, 0.0F, 0.0F, 0.0F);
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
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.baseBlock.getMapColor(this.baseState, worldView, blockPos);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = super.getPlacementState(world, blockPos, direction, f, g, h, i, livingEntity);
        blockState = blockState.set(FACING, livingEntity.getHorizontalFacing()).set(SHAPE, StairsBlock.Shape.STRAIGHT);
        return direction != Direction.DOWN && (direction == Direction.UP || !(g > 0.5))
            ? blockState.set(HALF, StairsBlock.Half.BOTTOM)
            : blockState.set(HALF, StairsBlock.Half.TOP);
    }

    @Nullable
    @Override
    public HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        List<HitResult> list = Lists.newArrayList();

        for (Box box : getCollisionShapes(this.resolveVirtualProperties(blockState, world, blockPos))) {
            list.add(this.rayTrace(blockPos, vec3d, vec3d2, box));
        }

        HitResult hitResult = null;
        double d = 0.0;

        for (HitResult hitResult2 : list) {
            if (hitResult2 != null) {
                double e = hitResult2.facePos.squaredDistanceTo(vec3d2);
                if (e > d) {
                    hitResult = hitResult2;
                    d = e;
                }
            }
        }

        return hitResult;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(HALF, (i & 4) > 0 ? StairsBlock.Half.TOP : StairsBlock.Half.BOTTOM);
        return blockState.set(FACING, Direction.byId(5 - (i & 3)));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(HALF) == StairsBlock.Half.TOP) {
            i |= 4;
        }

        return i | 5 - blockState.get(FACING).getId();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(SHAPE, getStairShape(blockState, worldView, blockPos));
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
                        case OUTER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                        case INNER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case INNER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        default:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180);
                    }
                }
                break;
            case FRONT_BACK:
                if (direction.getAxis() == Direction.Axis.X) {
                    switch (shape) {
                        case OUTER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                        case INNER_RIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        case INNER_LEFT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case STRAIGHT:
                            return blockState.rotate(BlockRotation.CLOCKWISE_180);
                    }
                }
        }

        return super.mirror(blockState, blockMirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, HALF, SHAPE);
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


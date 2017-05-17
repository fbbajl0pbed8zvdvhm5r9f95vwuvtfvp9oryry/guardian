package net.minecraft.block;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class ButtonBlock extends FacingBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    protected static final Box CEILING_SHAPE_Z = new Box(0.3125, 0.875, 0.375, 0.6875, 1.0, 0.625);
    protected static final Box FLOOR_SHAPE_Z = new Box(0.3125, 0.0, 0.375, 0.6875, 0.125, 0.625);
    protected static final Box NORTH_SHAPE = new Box(0.3125, 0.375, 0.875, 0.6875, 0.625, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.3125, 0.375, 0.0, 0.6875, 0.625, 0.125);
    protected static final Box WEST_SHAPE = new Box(0.875, 0.375, 0.3125, 1.0, 0.625, 0.6875);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.375, 0.3125, 0.125, 0.625, 0.6875);
    protected static final Box PRESSED_CEILING_SHAPE_Z = new Box(0.3125, 0.9375, 0.375, 0.6875, 1.0, 0.625);
    protected static final Box PRESSED_FLOOR_SHAPE_Z = new Box(0.3125, 0.0, 0.375, 0.6875, 0.0625, 0.625);
    protected static final Box PRESSED_NORTH_SHAPE = new Box(0.3125, 0.375, 0.9375, 0.6875, 0.625, 1.0);
    protected static final Box PRESSED_SOUTH_SHAPE = new Box(0.3125, 0.375, 0.0, 0.6875, 0.625, 0.0625);
    protected static final Box PRESSED_WEST_SHAPE = new Box(0.9375, 0.375, 0.3125, 1.0, 0.625, 0.6875);
    protected static final Box PRESSED_EAST_SHAPE = new Box(0.0, 0.375, 0.3125, 0.0625, 0.625, 0.6875);
    private final boolean wooden;

    protected ButtonBlock(boolean bl) {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = bl;
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public int getTickRate(World world) {
        return this.wooden ? 30 : 20;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return canSurvive(world, blockPos, direction);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (canSurvive(world, blockPos, direction)) {
                return true;
            }
        }

        return false;
    }

    protected static boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState = world.getBlockState(blockPos2);
        boolean bl = blockState.getFaceShape(world, blockPos2, direction) == FaceShape.SOLID;
        Block block = blockState.getBlock();
        return direction == Direction.UP
            ? block == Blocks.HOPPER || !isExceptionForPlacement(block) && bl
            : !isExceptionForAttachment(block) && bl && !blockState.isSignalSource();
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return canSurvive(world, blockPos, direction)
            ? this.defaultState().set(FACING, direction).set(POWERED, false)
            : this.defaultState().set(FACING, Direction.DOWN).set(POWERED, false);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (this.canSurviveOrBreak(world, blockPos, blockState) && !canSurvive(world, blockPos, blockState.get(FACING))) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (this.canBePlaced(world, blockPos)) {
            return true;
        }

        this.dropItems(world, blockPos, blockState, 0);
        world.removeBlock(blockPos);
        return false;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        boolean bl = blockState.get(POWERED);
        switch (direction) {
            case EAST:
                return bl ? PRESSED_EAST_SHAPE : EAST_SHAPE;
            case WEST:
                return bl ? PRESSED_WEST_SHAPE : WEST_SHAPE;
            case SOUTH:
                return bl ? PRESSED_SOUTH_SHAPE : SOUTH_SHAPE;
            case NORTH:
            default:
                return bl ? PRESSED_NORTH_SHAPE : NORTH_SHAPE;
            case UP:
                return bl ? PRESSED_FLOOR_SHAPE_Z : FLOOR_SHAPE_Z;
            case DOWN:
                return bl ? PRESSED_CEILING_SHAPE_Z : CEILING_SHAPE_Z;
        }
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
        if (blockState.get(POWERED)) {
            return true;
        }

        world.setBlockState(blockPos, blockState.set(POWERED, true), 3);
        world.notifyRegionChanged(blockPos, blockPos);
        this.playPressSound(playerEntity, world, blockPos);
        this.updateNeighbors(world, blockPos, blockState.get(FACING));
        world.scheduleTick(blockPos, this, this.getTickRate(world));
        return true;
    }

    protected abstract void playPressSound(@Nullable PlayerEntity playerEntity, World world, BlockPos blockPos);

    protected abstract void playUnpressSound(World world, BlockPos blockPos);

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.get(POWERED)) {
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
        }

        super.onRemoved(world, blockPos, blockState);
    }

    @Override
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        if (!blockState.get(POWERED)) {
            return 0;
        } else {
            return blockState.get(FACING) == direction ? 15 : 0;
        }
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (blockState.get(POWERED)) {
                if (this.wooden) {
                    this.updatePressed(blockState, world, blockPos);
                } else {
                    world.setBlockState(blockPos, blockState.set(POWERED, false));
                    this.updateNeighbors(world, blockPos, blockState.get(FACING));
                    this.playUnpressSound(world, blockPos);
                    world.notifyRegionChanged(blockPos, blockPos);
                }
            }
        }
    }

    @Override
    public void onEntityCollision(World world, BlockPos blockPos, BlockState blockState, Entity entity) {
        if (!world.isClient) {
            if (this.wooden) {
                if (!blockState.get(POWERED)) {
                    this.updatePressed(blockState, world, blockPos);
                }
            }
        }
    }

    private void updatePressed(BlockState blockState, World world, BlockPos blockPos) {
        List<? extends Entity> list = world.getEntitiesOfType(AbstractArrowEntity.class, blockState.getShape(world, blockPos).move(blockPos));
        boolean bl = !list.isEmpty();
        boolean bl2 = blockState.get(POWERED);
        if (bl && !bl2) {
            world.setBlockState(blockPos, blockState.set(POWERED, true));
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
            world.notifyRegionChanged(blockPos, blockPos);
            this.playPressSound(null, world, blockPos);
        }

        if (!bl && bl2) {
            world.setBlockState(blockPos, blockState.set(POWERED, false));
            this.updateNeighbors(world, blockPos, blockState.get(FACING));
            world.notifyRegionChanged(blockPos, blockPos);
            this.playUnpressSound(world, blockPos);
        }

        if (bl) {
            world.scheduleTick(new BlockPos(blockPos), this, this.getTickRate(world));
        }
    }

    private void updateNeighbors(World world, BlockPos blockPos, Direction direction) {
        world.updateNeighbors(blockPos, this, false);
        world.updateNeighbors(blockPos.offset(direction.getOpposite()), this, false);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        Direction direction;
        switch (i & 7) {
            case 0:
                direction = Direction.DOWN;
                break;
            case 1:
                direction = Direction.EAST;
                break;
            case 2:
                direction = Direction.WEST;
                break;
            case 3:
                direction = Direction.SOUTH;
                break;
            case 4:
                direction = Direction.NORTH;
                break;
            case 5:
            default:
                direction = Direction.UP;
        }

        return this.defaultState().set(FACING, direction).set(POWERED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i;
        switch ((Direction)blockState.get(FACING)) {
            case EAST:
                i = 1;
                break;
            case WEST:
                i = 2;
                break;
            case SOUTH:
                i = 3;
                break;
            case NORTH:
                i = 4;
                break;
            case UP:
            default:
                i = 5;
                break;
            case DOWN:
                i = 0;
        }

        if (blockState.get(POWERED)) {
            i |= 8;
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
        return new StateDefinition(this, FACING, POWERED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


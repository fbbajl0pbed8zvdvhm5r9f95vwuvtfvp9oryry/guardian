package net.minecraft.block;

import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public static final BooleanProperty UP = PipeBlock.UP;
    public static final BooleanProperty NORTH = PipeBlock.NORTH;
    public static final BooleanProperty EAST = PipeBlock.EAST;
    public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
    public static final BooleanProperty WEST = PipeBlock.WEST;
    public static final Map<Direction, BooleanProperty> PROPERTIES = PipeBlock.PROPERTIES_BY_DIRECTION
        .entrySet()
        .stream()
        .filter(entry -> entry.getKey() != Direction.DOWN)
        .collect(Utils.mapCollector());
    protected static final VoxelShape CEILING_SHAPE = Block.block(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
    protected static final VoxelShape EAST_SHAPE = Block.block(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape NORTH_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);

    public VineBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        VoxelShape voxelShape = VoxelShapes.empty();
        if (blockState.get(UP)) {
            voxelShape = VoxelShapes.or(voxelShape, CEILING_SHAPE);
        }

        if (blockState.get(NORTH)) {
            voxelShape = VoxelShapes.or(voxelShape, NORTH_SHAPE);
        }

        if (blockState.get(EAST)) {
            voxelShape = VoxelShapes.or(voxelShape, EAST_SHAPE);
        }

        if (blockState.get(SOUTH)) {
            voxelShape = VoxelShapes.or(voxelShape, SOUTH_SHAPE);
        }

        if (blockState.get(WEST)) {
            voxelShape = VoxelShapes.or(voxelShape, WEST_SHAPE);
        }

        return voxelShape;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.isConnected(this.updateConnections(blockState, worldView, blockPos));
    }

    private boolean isConnected(BlockState blockState) {
        return this.getConnections(blockState) > 0;
    }

    private int getConnections(BlockState blockState) {
        int i = 0;

        for (BooleanProperty booleanProperty : PROPERTIES.values()) {
            if (blockState.get(booleanProperty)) {
                i++;
            }
        }

        return i;
    }

    private boolean canSurvive(BlockView blockView, BlockPos blockPos, Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        }

        BlockPos blockPos2 = blockPos.offset(direction);
        if (this.canGrowOn(blockView, blockPos2, direction)) {
            return true;
        }

        if (direction.getAxis() == Direction.Axis.Y) {
            return false;
        }

        BooleanProperty booleanProperty = PROPERTIES.get(direction);
        BlockState blockState = blockView.getBlockState(blockPos.up());
        return blockState.getBlock() == this && blockState.get(booleanProperty);
    }

    private boolean canGrowOn(BlockView blockView, BlockPos blockPos, Direction direction) {
        BlockState blockState = blockView.getBlockState(blockPos);
        return blockState.getFaceShape(blockView, blockPos, direction.getOpposite()) == FaceShape.SOLID && !canGrowOn(blockState.getBlock());
    }

    protected static boolean canGrowOn(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof StainedGlassBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLASS
            || block == Blocks.PISTON
            || block == Blocks.STICKY_PISTON
            || block == Blocks.PISTON_HEAD
            || block.is(BlockTags.WOODEN_TRAPDOORS);
    }

    private BlockState updateConnections(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        if (blockState.get(UP)) {
            blockState = blockState.set(UP, this.canGrowOn(blockView, blockPos2, Direction.DOWN));
        }

        BlockState blockState2 = null;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty booleanProperty = getPropertyForDirection(direction);
            if (blockState.get(booleanProperty)) {
                boolean bl = this.canSurvive(blockView, blockPos, direction);
                if (!bl) {
                    if (blockState2 == null) {
                        blockState2 = blockView.getBlockState(blockPos2);
                    }

                    bl = blockState2.getBlock() == this && blockState2.get(booleanProperty);
                }

                blockState = blockState.set(booleanProperty, bl);
            }
        }

        return blockState;
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        if (direction == Direction.DOWN) {
            return super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
        }

        BlockState blockState3 = this.updateConnections(blockState, worldAccess, blockPos);
        return !this.isConnected(blockState3) ? Blocks.AIR.defaultState() : blockState3;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            BlockState blockState2 = this.updateConnections(blockState, world, blockPos);
            if (blockState2 != blockState) {
                if (this.isConnected(blockState2)) {
                    world.setBlockState(blockPos, blockState2, 2);
                } else {
                    blockState.dropItems(world, blockPos, 0);
                    world.removeBlock(blockPos);
                }
            } else if (world.random.nextInt(4) == 0) {
                Direction direction = Direction.pick(random);
                BlockPos blockPos2 = blockPos.up();
                if (direction.getAxis().isHorizontal() && !blockState.get(getPropertyForDirection(direction))) {
                    if (this.hasConnections(world, blockPos)) {
                        BlockPos blockPos3 = blockPos.offset(direction);
                        BlockState blockState3 = world.getBlockState(blockPos3);
                        if (blockState3.isAir()) {
                            Direction direction2 = direction.clockwiseY();
                            Direction direction3 = direction.counterClockwiseY();
                            boolean bl = blockState.get(getPropertyForDirection(direction2));
                            boolean bl2 = blockState.get(getPropertyForDirection(direction3));
                            BlockPos blockPos4 = blockPos3.offset(direction2);
                            BlockPos blockPos5 = blockPos3.offset(direction3);
                            if (bl && this.canGrowOn(world, blockPos4, direction2)) {
                                world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction2), true), 2);
                            } else if (bl2 && this.canGrowOn(world, blockPos5, direction3)) {
                                world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction3), true), 2);
                            } else {
                                Direction direction4 = direction.getOpposite();
                                if (bl && world.isAir(blockPos4) && this.canGrowOn(world, blockPos.offset(direction2), direction4)) {
                                    world.setBlockState(blockPos4, this.defaultState().set(getPropertyForDirection(direction4), true), 2);
                                } else if (bl2 && world.isAir(blockPos5) && this.canGrowOn(world, blockPos.offset(direction3), direction4)) {
                                    world.setBlockState(blockPos5, this.defaultState().set(getPropertyForDirection(direction4), true), 2);
                                } else if (world.random.nextFloat() < 0.05 && this.canGrowOn(world, blockPos3.up(), Direction.UP)) {
                                    world.setBlockState(blockPos3, this.defaultState().set(UP, true), 2);
                                }
                            }
                        } else if (this.canGrowOn(world, blockPos3, direction)) {
                            world.setBlockState(blockPos, blockState.set(getPropertyForDirection(direction), true), 2);
                        }
                    }
                } else {
                    if (direction == Direction.UP && blockPos.getY() < 255) {
                        if (this.canSurvive(world, blockPos, direction)) {
                            world.setBlockState(blockPos, blockState.set(UP, true), 2);
                            return;
                        }

                        if (world.isAir(blockPos2)) {
                            if (!this.hasConnections(world, blockPos)) {
                                return;
                            }

                            BlockState blockState4 = blockState;

                            for (Direction direction5 : Direction.Plane.HORIZONTAL) {
                                if (random.nextBoolean() || !this.canGrowOn(world, blockPos2.offset(direction5), Direction.UP)) {
                                    blockState4 = blockState4.set(getPropertyForDirection(direction5), false);
                                }
                            }

                            if (this.hasHorizontalConnection(blockState4)) {
                                world.setBlockState(blockPos2, blockState4, 2);
                            }

                            return;
                        }
                    }

                    if (blockPos.getY() > 0) {
                        BlockPos blockPos6 = blockPos.down();
                        BlockState blockState5 = world.getBlockState(blockPos6);
                        if (blockState5.isAir() || blockState5.getBlock() == this) {
                            BlockState blockState6 = blockState5.isAir() ? this.defaultState() : blockState5;
                            BlockState blockState7 = this.copyRandomConnections(blockState, blockState6, random);
                            if (blockState6 != blockState7 && this.hasHorizontalConnection(blockState7)) {
                                world.setBlockState(blockPos6, blockState7, 2);
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockState copyRandomConnections(BlockState blockState, BlockState blockState2, Random random) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) {
                BooleanProperty booleanProperty = getPropertyForDirection(direction);
                if (blockState.get(booleanProperty)) {
                    blockState2 = blockState2.set(booleanProperty, true);
                }
            }
        }

        return blockState2;
    }

    private boolean hasHorizontalConnection(BlockState blockState) {
        return blockState.get(NORTH) || blockState.get(EAST) || blockState.get(SOUTH) || blockState.get(WEST);
    }

    private boolean hasConnections(BlockView blockView, BlockPos blockPos) {
        int i = 4;
        Iterable<BlockPos.Mutable> iterable = BlockPos.Mutable.iterateRegionMutable(
            blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4, blockPos.getX() + 4, blockPos.getY() + 1, blockPos.getZ() + 4
        );
        int j = 5;

        for (BlockPos blockPos2 : iterable) {
            if (blockView.getBlockState(blockPos2).getBlock() == this && --j <= 0) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        BlockState blockState2 = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        return blockState2.getBlock() == this ? this.getConnections(blockState2) < PROPERTIES.size() : super.canBeReplaced(blockState, blockPlaceContext);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
        boolean bl = blockState.getBlock() == this;
        BlockState blockState2 = bl ? blockState : this.defaultState();

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction != Direction.DOWN) {
                BooleanProperty booleanProperty = getPropertyForDirection(direction);
                boolean bl2 = bl && blockState.get(booleanProperty);
                if (!bl2 && this.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos(), direction)) {
                    return blockState2.set(booleanProperty, true);
                }
            }
        }

        return bl ? blockState2 : null;
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            playerEntity.addFatigue(0.005F);
            dropItem(world, blockPos, new ItemStack(Blocks.VINE));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(UP, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case CLOCKWISE_180:
                return blockState.set(NORTH, blockState.get(SOUTH))
                    .set(EAST, blockState.get(WEST))
                    .set(SOUTH, blockState.get(NORTH))
                    .set(WEST, blockState.get(EAST));
            case COUNTERCLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(EAST))
                    .set(EAST, blockState.get(SOUTH))
                    .set(SOUTH, blockState.get(WEST))
                    .set(WEST, blockState.get(NORTH));
            case CLOCKWISE_90:
                return blockState.set(NORTH, blockState.get(WEST))
                    .set(EAST, blockState.get(NORTH))
                    .set(SOUTH, blockState.get(EAST))
                    .set(WEST, blockState.get(SOUTH));
            default:
                return blockState;
        }
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        switch (blockMirror) {
            case LEFT_RIGHT:
                return blockState.set(NORTH, blockState.get(SOUTH)).set(SOUTH, blockState.get(NORTH));
            case FRONT_BACK:
                return blockState.set(EAST, blockState.get(WEST)).set(WEST, blockState.get(EAST));
            default:
                return super.mirror(blockState, blockMirror);
        }
    }

    public static BooleanProperty getPropertyForDirection(Direction direction) {
        return PROPERTIES.get(direction);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


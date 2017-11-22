package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final Map<Direction, BooleanProperty> PROPERTIES = Maps.newEnumMap(Direction.class);
    protected static final VoxelShape CEILING_SHAPE = VoxelShapes.block(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 0.0625, 1.0, 1.0);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.9375, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 0.0625);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.0, 0.0, 0.9375, 1.0, 1.0, 1.0);

    public VineBlock() {
        super(Material.REPLACEABLE_PLANT, false);
        this.setDefaultState(this.stateDefinition.any().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        return this.isConnected(this.updateConnections(blockState, world, blockPos));
    }

    private boolean isConnected(BlockState blockState) {
        for (BooleanProperty booleanProperty : PROPERTIES.values()) {
            if (blockState.get(booleanProperty)) {
                return true;
            }
        }

        return false;
    }

    private boolean canSurvive(WorldView worldView, BlockPos blockPos, Direction direction) {
        if (direction == Direction.DOWN) {
            return false;
        }

        BlockPos blockPos2 = blockPos.offset(direction);
        if (this.canGrowOn(worldView, blockPos2, direction)) {
            return true;
        }

        if (direction.getAxis() == Direction.Axis.Y) {
            return false;
        }

        BooleanProperty booleanProperty = PROPERTIES.get(direction);
        BlockState blockState = worldView.getBlockState(blockPos.up());
        return blockState.getBlock() == this && blockState.get(booleanProperty);
    }

    private boolean canGrowOn(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        return blockState.getFaceShape(worldView, blockPos, direction.getOpposite()) == FaceShape.SOLID && !canGrowOn(blockState.getBlock());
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
            || block == Blocks.OAK_TRAPDOOR;
    }

    private BlockState updateConnections(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        if (blockState.get(UP)) {
            blockState = blockState.set(UP, this.canGrowOn(worldView, blockPos2, Direction.DOWN));
        }

        BlockState blockState2 = null;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty booleanProperty = getPropertyForDirection(direction);
            if (blockState.get(booleanProperty)) {
                boolean bl = this.canSurvive(worldView, blockPos, direction);
                if (!bl) {
                    if (blockState2 == null) {
                        blockState2 = worldView.getBlockState(blockPos2);
                    }

                    bl = blockState2.getBlock() == this && blockState2.get(booleanProperty);
                }

                blockState = blockState.set(booleanProperty, bl);
            }
        }

        return blockState;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        if (direction == Direction.DOWN) {
            return blockState;
        }

        BlockState blockState3 = this.updateConnections(blockState, world, blockPos);
        return !this.isConnected(blockState3) ? Blocks.AIR.defaultState() : blockState3;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (!world.isClient) {
            BlockState blockState2 = this.updateConnections(blockState, world, blockPos);
            if (blockState2 != blockState) {
                if (!this.isConnected(blockState2)) {
                    blockState.dropItems(world, blockPos, 0);
                    world.removeBlock(blockPos);
                } else {
                    world.setBlockState(blockPos, blockState2, 2);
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

    private boolean hasConnections(World world, BlockPos blockPos) {
        int i = 4;
        Iterable<BlockPos.Mutable> iterable = BlockPos.Mutable.iterateRegionMutable(
            blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4, blockPos.getX() + 4, blockPos.getY() + 1, blockPos.getZ() + 4
        );
        int j = 5;

        for (BlockPos blockPos2 : iterable) {
            if (world.getBlockState(blockPos2).getBlock() == this && --j <= 0) {
                return false;
            }
        }

        return true;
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
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            dropItem(world, blockPos, new ItemStack(Blocks.VINE));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, UP, NORTH, EAST, SOUTH, WEST);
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
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }

    static {
        PROPERTIES.put(Direction.UP, UP);
        PROPERTIES.put(Direction.NORTH, NORTH);
        PROPERTIES.put(Direction.EAST, EAST);
        PROPERTIES.put(Direction.SOUTH, SOUTH);
        PROPERTIES.put(Direction.WEST, WEST);
    }
}


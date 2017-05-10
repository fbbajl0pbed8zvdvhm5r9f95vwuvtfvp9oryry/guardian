package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final BooleanProperty[] PROPERTIES = new BooleanProperty[]{UP, NORTH, SOUTH, WEST, EAST};
    protected static final Box CEILING_SHAPE = new Box(0.0, 0.9375, 0.0, 1.0, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.0, 0.0, 0.0, 0.0625, 1.0, 1.0);
    protected static final Box EAST_SHAPE = new Box(0.9375, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.0625);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.9375, 1.0, 1.0, 1.0);

    public VineBlock() {
        super(Material.REPLACEABLE_PLANT);
        this.setDefaultState(this.stateDefinition.any().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        blockState = blockState.resolveVirtualProperties(worldView, blockPos);
        int i = 0;
        Box box = FULL_BLOCK_SHAPE;
        if (blockState.get(UP)) {
            box = CEILING_SHAPE;
            i++;
        }

        if (blockState.get(NORTH)) {
            box = NORTH_SHAPE;
            i++;
        }

        if (blockState.get(EAST)) {
            box = EAST_SHAPE;
            i++;
        }

        if (blockState.get(SOUTH)) {
            box = SOUTH_SHAPE;
            i++;
        }

        if (blockState.get(WEST)) {
            box = WEST_SHAPE;
            i++;
        }

        return i == 1 ? box : FULL_BLOCK_SHAPE;
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return blockState.set(UP, worldView.getBlockState(blockPos2).getFaceShape(worldView, blockPos2, Direction.DOWN) == FaceShape.SOLID);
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
    public boolean canBeReplaced(WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos, Direction direction) {
        return direction != Direction.DOWN && direction != Direction.UP && this.canSurvive(world, blockPos, direction);
    }

    public boolean canSurvive(World world, BlockPos blockPos, Direction direction) {
        Block block = world.getBlockState(blockPos.up()).getBlock();
        return this.canGrowOn(world, blockPos.offset(direction.getOpposite()), direction)
            && (block == Blocks.AIR || block == Blocks.VINE || this.canGrowOn(world, blockPos.up(), Direction.UP));
    }

    private boolean canGrowOn(World world, BlockPos blockPos, Direction direction) {
        BlockState blockState = world.getBlockState(blockPos);
        return blockState.getFaceShape(world, blockPos, direction) == FaceShape.SOLID && !canGrowOn(blockState.getBlock());
    }

    protected static boolean canGrowOn(Block block) {
        return block instanceof ShulkerBoxBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLASS
            || block == Blocks.STAINED_GLASS
            || block == Blocks.PISTON
            || block == Blocks.STICKY_PISTON
            || block == Blocks.PISTON_HEAD
            || block == Blocks.TRAPDOOR;
    }

    private boolean hasConnections(World world, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = blockState;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BooleanProperty booleanProperty = getPropertyForDirection(direction);
            if (blockState.get(booleanProperty) && !this.canSurvive(world, blockPos, direction.getOpposite())) {
                BlockState blockState3 = world.getBlockState(blockPos.up());
                if (blockState3.getBlock() != this || !blockState3.get(booleanProperty)) {
                    blockState = blockState.set(booleanProperty, false);
                }
            }
        }

        if (getConnectionCount(blockState) == 0) {
            return false;
        }

        if (blockState2 != blockState) {
            world.setBlockState(blockPos, blockState, 2);
        }

        return true;
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient && !this.hasConnections(world, blockPos, blockState)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (world.random.nextInt(4) == 0) {
                int i = 4;
                int j = 5;
                boolean bl = false;

                label187:
                for (int k = -4; k <= 4; k++) {
                    for (int l = -4; l <= 4; l++) {
                        for (int m = -1; m <= 1; m++) {
                            if (world.getBlockState(blockPos.add(k, m, l)).getBlock() == this && --j <= 0) {
                                bl = true;
                                break label187;
                            }
                        }
                    }
                }

                Direction direction = Direction.pick(random);
                BlockPos blockPos2 = blockPos.up();
                if (direction == Direction.UP && blockPos.getY() < 255 && world.isAir(blockPos2)) {
                    if (!bl) {
                        BlockState blockState2 = blockState;

                        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                            if (random.nextBoolean() || !this.canSurvive(world, blockPos2, direction2.getOpposite())) {
                                blockState2 = blockState2.set(getPropertyForDirection(direction2), false);
                            }
                        }

                        if (blockState2.get(NORTH) || blockState2.get(EAST) || blockState2.get(SOUTH) || blockState2.get(WEST)) {
                            world.setBlockState(blockPos2, blockState2, 2);
                        }
                    }
                } else if (!direction.getAxis().isHorizontal() || blockState.get(getPropertyForDirection(direction))) {
                    if (blockPos.getY() > 1) {
                        BlockPos blockPos6 = blockPos.down();
                        BlockState blockState4 = world.getBlockState(blockPos6);
                        Block block2 = blockState4.getBlock();
                        if (block2.material == Material.AIR) {
                            BlockState blockState5 = blockState;

                            for (Direction direction5 : Direction.Plane.HORIZONTAL) {
                                if (random.nextBoolean()) {
                                    blockState5 = blockState5.set(getPropertyForDirection(direction5), false);
                                }
                            }

                            if (blockState5.get(NORTH) || blockState5.get(EAST) || blockState5.get(SOUTH) || blockState5.get(WEST)) {
                                world.setBlockState(blockPos6, blockState5, 2);
                            }
                        } else if (block2 == this) {
                            BlockState blockState6 = blockState4;

                            for (Direction direction6 : Direction.Plane.HORIZONTAL) {
                                BooleanProperty booleanProperty = getPropertyForDirection(direction6);
                                if (random.nextBoolean() && blockState.get(booleanProperty)) {
                                    blockState6 = blockState6.set(booleanProperty, true);
                                }
                            }

                            if (blockState6.get(NORTH) || blockState6.get(EAST) || blockState6.get(SOUTH) || blockState6.get(WEST)) {
                                world.setBlockState(blockPos6, blockState6, 2);
                            }
                        }
                    }
                } else if (!bl) {
                    BlockPos blockPos3 = blockPos.offset(direction);
                    BlockState blockState3 = world.getBlockState(blockPos3);
                    Block block = blockState3.getBlock();
                    if (block.material == Material.AIR) {
                        Direction direction3 = direction.clockwiseY();
                        Direction direction4 = direction.counterClockwiseY();
                        boolean bl2 = blockState.get(getPropertyForDirection(direction3));
                        boolean bl3 = blockState.get(getPropertyForDirection(direction4));
                        BlockPos blockPos4 = blockPos3.offset(direction3);
                        BlockPos blockPos5 = blockPos3.offset(direction4);
                        if (bl2 && this.canSurvive(world, blockPos4.offset(direction3), direction3)) {
                            world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction3), true), 2);
                        } else if (bl3 && this.canSurvive(world, blockPos5.offset(direction4), direction4)) {
                            world.setBlockState(blockPos3, this.defaultState().set(getPropertyForDirection(direction4), true), 2);
                        } else if (bl2 && world.isAir(blockPos4) && this.canSurvive(world, blockPos4, direction)) {
                            world.setBlockState(blockPos4, this.defaultState().set(getPropertyForDirection(direction.getOpposite()), true), 2);
                        } else if (bl3 && world.isAir(blockPos5) && this.canSurvive(world, blockPos5, direction)) {
                            world.setBlockState(blockPos5, this.defaultState().set(getPropertyForDirection(direction.getOpposite()), true), 2);
                        } else if (this.canSurvive(world, blockPos3.up(), Direction.DOWN)) {
                            world.setBlockState(blockPos3, this.defaultState(), 2);
                        }
                    } else if (blockState3.getFaceShape(world, blockPos3, direction) == FaceShape.SOLID) {
                        world.setBlockState(blockPos, blockState.set(getPropertyForDirection(direction), true), 2);
                    }
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState().set(UP, false).set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false);
        return direction.getAxis().isHorizontal() ? blockState.set(getPropertyForDirection(direction.getOpposite()), true) : blockState;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.blockMined(this));
            dropItem(world, blockPos, new ItemStack(Blocks.VINE, 1, 0));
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
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(SOUTH, (i & 1) > 0).set(WEST, (i & 2) > 0).set(NORTH, (i & 4) > 0).set(EAST, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(SOUTH)) {
            i |= 1;
        }

        if (blockState.get(WEST)) {
            i |= 2;
        }

        if (blockState.get(NORTH)) {
            i |= 4;
        }

        if (blockState.get(EAST)) {
            i |= 8;
        }

        return i;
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
        switch (direction) {
            case UP:
                return UP;
            case NORTH:
                return NORTH;
            case SOUTH:
                return SOUTH;
            case WEST:
                return WEST;
            case EAST:
                return EAST;
            default:
                throw new IllegalArgumentException(direction + " is an invalid choice");
        }
    }

    public static int getConnectionCount(BlockState blockState) {
        int i = 0;

        for (BooleanProperty booleanProperty : PROPERTIES) {
            if (blockState.get(booleanProperty)) {
                i++;
            }
        }

        return i;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.piston.PistonMoveStructureResolver;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PistonBaseBlock extends FacingBlock {
    public static final BooleanProperty EXTENDED = net.minecraft.state.property.Properties.EXTENDED;
    protected static final VoxelShape EAST_SHAPE = Block.block(0.0, 0.0, 0.0, 12.0, 16.0, 16.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(4.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 16.0, 12.0);
    protected static final VoxelShape NORTH_SHAPE = Block.block(0.0, 0.0, 4.0, 16.0, 16.0, 16.0);
    protected static final VoxelShape UP_SHAPE = Block.block(0.0, 0.0, 0.0, 16.0, 12.0, 16.0);
    protected static final VoxelShape DOWN_SHAPE = Block.block(0.0, 4.0, 0.0, 16.0, 16.0, 16.0);
    private final boolean sticky;

    public PistonBaseBlock(boolean bl, Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(EXTENDED, false));
        this.sticky = bl;
    }

    @Override
    public boolean m_20883305(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !blockState.get(EXTENDED);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.get(EXTENDED)) {
            switch ((Direction)blockState.get(FACING)) {
                case DOWN:
                    return DOWN_SHAPE;
                case UP:
                default:
                    return UP_SHAPE;
                case NORTH:
                    return NORTH_SHAPE;
                case SOUTH:
                    return SOUTH_SHAPE;
                case WEST:
                    return WEST_SHAPE;
                case EAST:
                    return EAST_SHAPE;
            }
        } else {
            return VoxelShapes.block();
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !blockState.get(EXTENDED) || blockState.get(FACING) == Direction.DOWN;
    }

    @Override
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        if (!world.isClient) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!world.isClient) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            if (!world.isClient && world.getBlockEntity(blockPos) == null) {
                this.checkExtended(world, blockPos, blockState);
            }
        }
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getNearestLookingDirection().getOpposite()).set(EXTENDED, false);
    }

    private void checkExtended(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        boolean bl = this.shouldExtend(world, blockPos, direction);
        if (bl && !blockState.get(EXTENDED)) {
            if (new PistonMoveStructureResolver(world, blockPos, direction, true).resolve()) {
                world.addBlockEvent(blockPos, this, 0, direction.getId());
            }
        } else if (!bl && blockState.get(EXTENDED)) {
            BlockPos blockPos2 = blockPos.offset(direction, 2);
            BlockState blockState2 = world.getBlockState(blockPos2);
            int i = 1;
            if (blockState2.getBlock() == Blocks.MOVING_BLOCK && blockState2.get(FACING) == direction) {
                BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                if (blockEntity instanceof MovingBlockEntity) {
                    MovingBlockEntity movingBlockEntity = (MovingBlockEntity)blockEntity;
                    if (movingBlockEntity.isExtending()
                        && (
                            movingBlockEntity.getProgress(0.0F) < 0.5F
                                || world.getTime() == movingBlockEntity.getLastTickTime()
                                || ((ServerWorld)world).isTicking()
                        )) {
                        i = 2;
                    }
                }
            }

            world.addBlockEvent(blockPos, this, i, direction.getId());
        }
    }

    private boolean shouldExtend(World world, BlockPos blockPos, Direction direction) {
        for (Direction direction2 : Direction.values()) {
            if (direction2 != direction && world.hasSignal(blockPos.offset(direction2), direction2)) {
                return true;
            }
        }

        if (world.hasSignal(blockPos, Direction.DOWN)) {
            return true;
        }

        BlockPos blockPos2 = blockPos.up();

        for (Direction direction3 : Direction.values()) {
            if (direction3 != Direction.DOWN && world.hasSignal(blockPos2.offset(direction3), direction3)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        Direction direction = blockState.get(FACING);
        if (!world.isClient) {
            boolean bl = this.shouldExtend(world, blockPos, direction);
            if (bl && (i == 1 || i == 2)) {
                world.setBlockState(blockPos, blockState.set(EXTENDED, true), 2);
                return false;
            }

            if (!bl && i == 0) {
                return false;
            }
        }

        if (i == 0) {
            if (!this.move(world, blockPos, direction, true)) {
                return false;
            }

            world.setBlockState(blockPos, blockState.set(EXTENDED, true), 67);
            world.playSound(null, blockPos, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.BLOCKS, 0.5F, world.random.nextFloat() * 0.25F + 0.6F);
        } else if (i == 1 || i == 2) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos.offset(direction));
            if (blockEntity instanceof MovingBlockEntity) {
                ((MovingBlockEntity)blockEntity).finish();
            }

            world.setBlockState(
                blockPos,
                Blocks.MOVING_BLOCK
                    .defaultState()
                    .set(MovingBlock.FACING, direction)
                    .set(MovingBlock.TYPE, this.sticky ? PistonType.STICKY : PistonType.NORMAL),
                3
            );
            world.setBlockEntity(blockPos, MovingBlock.createMovingBlockEntity(this.defaultState().set(FACING, Direction.byId(j & 7)), direction, false, true));
            if (this.sticky) {
                BlockPos blockPos2 = blockPos.add(direction.getOffsetX() * 2, direction.getOffsetY() * 2, direction.getOffsetZ() * 2);
                BlockState blockState2 = world.getBlockState(blockPos2);
                Block block = blockState2.getBlock();
                boolean bl2 = false;
                if (block == Blocks.MOVING_BLOCK) {
                    BlockEntity blockEntity2 = world.getBlockEntity(blockPos2);
                    if (blockEntity2 instanceof MovingBlockEntity) {
                        MovingBlockEntity movingBlockEntity = (MovingBlockEntity)blockEntity2;
                        if (movingBlockEntity.getFacing() == direction && movingBlockEntity.isExtending()) {
                            movingBlockEntity.finish();
                            bl2 = true;
                        }
                    }
                }

                if (!bl2) {
                    if (i != 1
                        || blockState2.isAir()
                        || !canMoveBlock(blockState2, world, blockPos2, direction.getOpposite(), false, direction)
                        || blockState2.getPistonMoveBehavior() != PistonMoveBehavior.NORMAL && block != Blocks.PISTON && block != Blocks.STICKY_PISTON) {
                        world.removeBlock(blockPos.offset(direction));
                    } else {
                        this.move(world, blockPos, direction, false);
                    }
                }
            } else {
                world.removeBlock(blockPos.offset(direction));
            }

            world.playSound(null, blockPos, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.BLOCKS, 0.5F, world.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    public static boolean canMoveBlock(BlockState blockState, World world, BlockPos blockPos, Direction direction, boolean bl, Direction direction2) {
        Block block = blockState.getBlock();
        if (block == Blocks.OBSIDIAN) {
            return false;
        }

        if (!world.getWorldBorder().contains(blockPos)) {
            return false;
        }

        if (blockPos.getY() >= 0 && (direction != Direction.DOWN || blockPos.getY() != 0)) {
            if (blockPos.getY() <= world.getHeight() - 1 && (direction != Direction.UP || blockPos.getY() != world.getHeight() - 1)) {
                if (block != Blocks.PISTON && block != Blocks.STICKY_PISTON) {
                    if (blockState.getMiningSpeed(world, blockPos) == -1.0F) {
                        return false;
                    }

                    switch (blockState.getPistonMoveBehavior()) {
                        case BLOCK:
                            return false;
                        case DESTROY:
                            return bl;
                        case PUSH_ONLY:
                            return direction == direction2;
                    }
                } else if (blockState.get(EXTENDED)) {
                    return false;
                }

                return !block.hasBlockEntity();
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    private boolean move(World world, BlockPos blockPos, Direction direction, boolean bl) {
        BlockPos blockPos2 = blockPos.offset(direction);
        if (!bl && world.getBlockState(blockPos2).getBlock() == Blocks.PISTON_HEAD) {
            world.setBlockState(blockPos2, Blocks.AIR.defaultState(), 20);
        }

        PistonMoveStructureResolver pistonMoveStructureResolver = new PistonMoveStructureResolver(world, blockPos, direction, bl);
        if (!pistonMoveStructureResolver.resolve()) {
            return false;
        }

        List<BlockPos> list = pistonMoveStructureResolver.getToMove();
        List<BlockState> list2 = Lists.newArrayList();

        for (int i = 0; i < list.size(); i++) {
            BlockPos blockPos3 = list.get(i);
            list2.add(world.getBlockState(blockPos3));
        }

        List<BlockPos> list3 = pistonMoveStructureResolver.getToBreak();
        int j = list.size() + list3.size();
        BlockState[] blockStates = new BlockState[j];
        Direction direction2 = bl ? direction : direction.getOpposite();
        Set<BlockPos> set = Sets.newHashSet(list);

        for (int k = list3.size() - 1; k >= 0; k--) {
            BlockPos blockPos4 = list3.get(k);
            BlockState blockState = world.getBlockState(blockPos4);
            BlockEntity blockEntity = blockState.getBlock().hasBlockEntity() ? world.getBlockEntity(blockPos4) : null;
            dropItems(blockState, world, blockPos4, blockEntity);
            world.setBlockState(blockPos4, Blocks.AIR.defaultState(), 18);
            blockStates[--j] = blockState;
        }

        for (int l = list.size() - 1; l >= 0; l--) {
            BlockPos blockPos5 = list.get(l);
            BlockState blockState2 = world.getBlockState(blockPos5);
            blockPos5 = blockPos5.offset(direction2);
            set.remove(blockPos5);
            world.setBlockState(blockPos5, Blocks.MOVING_BLOCK.defaultState().set(FACING, direction), 68);
            world.setBlockEntity(blockPos5, MovingBlock.createMovingBlockEntity(list2.get(l), direction, bl, false));
            blockStates[--j] = blockState2;
        }

        if (bl) {
            PistonType pistonType = this.sticky ? PistonType.STICKY : PistonType.NORMAL;
            BlockState blockState3 = Blocks.PISTON_HEAD.defaultState().set(PistonHeadBlock.FACING, direction).set(PistonHeadBlock.TYPE, pistonType);
            BlockState blockState4 = Blocks.MOVING_BLOCK
                .defaultState()
                .set(MovingBlock.FACING, direction)
                .set(MovingBlock.TYPE, this.sticky ? PistonType.STICKY : PistonType.NORMAL);
            set.remove(blockPos2);
            world.setBlockState(blockPos2, blockState4, 68);
            world.setBlockEntity(blockPos2, MovingBlock.createMovingBlockEntity(blockState3, direction, true, true));
        }

        for (BlockPos blockPos6 : set) {
            world.setBlockState(blockPos6, Blocks.AIR.defaultState(), 66);
        }

        for (int m = list3.size() - 1; m >= 0; m--) {
            BlockState blockState5 = blockStates[j++];
            BlockPos blockPos7 = list3.get(m);
            blockState5.updateIndirectNeighborShapes(world, blockPos7, 2);
            world.updateNeighbors(blockPos7, blockState5.getBlock());
        }

        for (int n = list.size() - 1; n >= 0; n--) {
            world.updateNeighbors(list.get(n), blockStates[j++].getBlock());
        }

        if (bl) {
            world.updateNeighbors(blockPos2, Blocks.PISTON_HEAD);
        }

        return true;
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
        builder.add(FACING, EXTENDED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return blockState.get(FACING) != direction.getOpposite() && blockState.get(EXTENDED) ? FaceShape.UNDEFINED : FaceShape.SOLID;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return blockState.get(EXTENDED);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }
}


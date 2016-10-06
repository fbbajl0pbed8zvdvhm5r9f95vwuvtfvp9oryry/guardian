package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.piston.PistonMoveStructureResolver;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonBaseBlock extends FacingBlock {
    public static final BooleanProperty EXTENDED = BooleanProperty.of("extended");
    protected static final Box EAST_SHAPE = new Box(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
    protected static final Box WEST_SHAPE = new Box(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
    protected static final Box NORTH_SHAPE = new Box(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
    protected static final Box UP_SHAPE = new Box(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
    protected static final Box DOWN_SHAPE = new Box(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
    private final boolean sticky;

    public PistonBaseBlock(boolean bl) {
        super(Material.PISTON);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(EXTENDED, false));
        this.sticky = bl;
        this.setSounds(BlockSounds.STONE);
        this.setStrength(0.5F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean isViewBlocking() {
        return true;
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
            return FULL_BLOCK_SHAPE;
        }
    }

    @Override
    public boolean isFullBlock(BlockState blockState) {
        return !blockState.get(EXTENDED) || blockState.get(FACING) == Direction.DOWN;
    }

    @Override
    public void addCollisions(BlockState blockState, World world, BlockPos blockPos, Box box, List<Box> list, @Nullable Entity entity) {
        addCollision(blockPos, box, list, blockState.getShape(world, blockPos));
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        world.setBlockState(blockPos, blockState.set(FACING, getFacingForPlacement(blockPos, livingEntity)), 2);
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
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        if (!world.isClient && world.getBlockEntity(blockPos) == null) {
            this.checkExtended(world, blockPos, blockState);
        }
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        return this.defaultState().set(FACING, getFacingForPlacement(blockPos, livingEntity)).set(EXTENDED, false);
    }

    private void checkExtended(World world, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.get(FACING);
        boolean bl = this.shouldExtend(world, blockPos, direction);
        if (bl && !blockState.get(EXTENDED)) {
            if (new PistonMoveStructureResolver(world, blockPos, direction, true).resolve()) {
                world.addBlockEvent(blockPos, this, 0, direction.getId());
            }
        } else if (!bl && blockState.get(EXTENDED)) {
            world.addBlockEvent(blockPos, this, 1, direction.getId());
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
            if (bl && i == 1) {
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

            world.setBlockState(blockPos, blockState.set(EXTENDED, true), 2);
            world.playSound(null, blockPos, SoundEvents.BLOCK_PISTON_EXTEND, SoundCategory.BLOCKS, 0.5F, world.random.nextFloat() * 0.25F + 0.6F);
        } else if (i == 1) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos.offset(direction));
            if (blockEntity instanceof MovingBlockEntity) {
                ((MovingBlockEntity)blockEntity).finish();
            }

            world.setBlockState(
                blockPos,
                Blocks.MOVING_BLOCK
                    .defaultState()
                    .set(MovingBlock.FACING, direction)
                    .set(MovingBlock.TYPE, this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT),
                3
            );
            world.setBlockEntity(blockPos, MovingBlock.createMovingBlockEntity(this.getStateFromMetadata(j), direction, false, true));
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

                if (!bl2
                    && blockState2.getMaterial() != Material.AIR
                    && canMoveBlock(blockState2, world, blockPos2, direction.getOpposite(), false)
                    && (blockState2.getPistonMoveBehavior() == PistonMoveBehavior.NORMAL || block == Blocks.PISTON || block == Blocks.STICKY_PISTON)) {
                    this.move(world, blockPos, direction, false);
                }
            } else {
                world.removeBlock(blockPos.offset(direction));
            }

            world.playSound(null, blockPos, SoundEvents.BLOCK_PISTON_CONTRACT, SoundCategory.BLOCKS, 0.5F, world.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Nullable
    public static Direction getFacing(int i) {
        int j = i & 7;
        return j > 5 ? null : Direction.byId(j);
    }

    public static Direction getFacingForPlacement(BlockPos blockPos, LivingEntity livingEntity) {
        if (Math.abs(livingEntity.x - blockPos.getX()) < 2.0 && Math.abs(livingEntity.z - blockPos.getZ()) < 2.0) {
            double d = livingEntity.y + livingEntity.getEyeHeight();
            if (d - blockPos.getY() > 2.0) {
                return Direction.UP;
            }

            if (blockPos.getY() - d > 0.0) {
                return Direction.DOWN;
            }
        }

        return livingEntity.getHorizontalFacing().getOpposite();
    }

    public static boolean canMoveBlock(BlockState blockState, World world, BlockPos blockPos, Direction direction, boolean bl) {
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

                    if (blockState.getPistonMoveBehavior() == PistonMoveBehavior.BLOCK) {
                        return false;
                    }

                    if (blockState.getPistonMoveBehavior() == PistonMoveBehavior.DESTROY) {
                        return bl;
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
        if (!bl) {
            world.removeBlock(blockPos.offset(direction));
        }

        PistonMoveStructureResolver pistonMoveStructureResolver = new PistonMoveStructureResolver(world, blockPos, direction, bl);
        if (!pistonMoveStructureResolver.resolve()) {
            return false;
        }

        List<BlockPos> list = pistonMoveStructureResolver.getToMove();
        List<BlockState> list2 = Lists.newArrayList();

        for (int i = 0; i < list.size(); i++) {
            BlockPos blockPos2 = list.get(i);
            list2.add(world.getBlockState(blockPos2).resolveVirtualProperties(world, blockPos2));
        }

        List<BlockPos> list3 = pistonMoveStructureResolver.getToBreak();
        int j = list.size() + list3.size();
        BlockState[] blockStates = new BlockState[j];
        Direction direction2 = bl ? direction : direction.getOpposite();

        for (int k = list3.size() - 1; k >= 0; k--) {
            BlockPos blockPos3 = list3.get(k);
            BlockState blockState = world.getBlockState(blockPos3);
            blockState.getBlock().dropItems(world, blockPos3, blockState, 0);
            world.removeBlock(blockPos3);
            blockStates[--j] = blockState;
        }

        for (int l = list.size() - 1; l >= 0; l--) {
            BlockPos blockPos4 = list.get(l);
            BlockState blockState2 = world.getBlockState(blockPos4);
            world.setBlockState(blockPos4, Blocks.AIR.defaultState(), 2);
            blockPos4 = blockPos4.offset(direction2);
            world.setBlockState(blockPos4, Blocks.MOVING_BLOCK.defaultState().set(FACING, direction), 4);
            world.setBlockEntity(blockPos4, MovingBlock.createMovingBlockEntity(list2.get(l), direction, bl, false));
            blockStates[--j] = blockState2;
        }

        BlockPos blockPos5 = blockPos.offset(direction);
        if (bl) {
            PistonHeadBlock.Type type = this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT;
            BlockState blockState3 = Blocks.PISTON_HEAD.defaultState().set(PistonHeadBlock.FACING, direction).set(PistonHeadBlock.TYPE, type);
            BlockState blockState4 = Blocks.MOVING_BLOCK
                .defaultState()
                .set(MovingBlock.FACING, direction)
                .set(MovingBlock.TYPE, this.sticky ? PistonHeadBlock.Type.STICKY : PistonHeadBlock.Type.DEFAULT);
            world.setBlockState(blockPos5, blockState4, 4);
            world.setBlockEntity(blockPos5, MovingBlock.createMovingBlockEntity(blockState3, direction, true, true));
        }

        for (int m = list3.size() - 1; m >= 0; m--) {
            world.updateNeighbors(list3.get(m), blockStates[j++].getBlock());
        }

        for (int n = list.size() - 1; n >= 0; n--) {
            world.updateNeighbors(list.get(n), blockStates[j++].getBlock());
        }

        if (bl) {
            world.updateNeighbors(blockPos5, Blocks.PISTON_HEAD);
            world.updateNeighbors(blockPos, this);
        }

        return true;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, getFacing(i)).set(EXTENDED, (i & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getId();
        if (blockState.get(EXTENDED)) {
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
        return new StateDefinition(this, FACING, EXTENDED);
    }
}


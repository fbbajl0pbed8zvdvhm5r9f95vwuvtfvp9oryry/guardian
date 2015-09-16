package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireHookBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty SUSPENDED = BooleanProperty.of("suspended");
    protected static final Box NORTH_SHAPE = new Box(0.3125, 0.2F, 0.625, 0.6875, 0.8F, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.3125, 0.2F, 0.0, 0.6875, 0.8F, 0.375);
    protected static final Box WEST_SHAPE = new Box(0.625, 0.2F, 0.3125, 1.0, 0.8F, 0.6875);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.2F, 0.3125, 0.375, 0.8F, 0.6875);

    public TripwireHookBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(ATTACHED, false).set(SUSPENDED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case EAST:
            default:
                return EAST_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
        }
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.set(SUSPENDED, !World.hasSolidTop(worldView, blockPos.down()));
    }

    @Override
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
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
        return direction.getAxis().isHorizontal() && world.getBlockState(blockPos.offset(direction.getOpposite())).isSolid();
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (world.getBlockState(blockPos.offset(direction)).isSolid()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = this.defaultState().set(POWERED, false).set(ATTACHED, false).set(SUSPENDED, false);
        if (direction.getAxis().isHorizontal()) {
            blockState = blockState.set(FACING, direction);
        }

        return blockState;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        this.updateState(world, blockPos, blockState, false, false, -1, null);
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
        if (block != this) {
            if (this.canSurviveOrBreak(world, blockPos, blockState)) {
                Direction direction = blockState.get(FACING);
                if (!world.getBlockState(blockPos.offset(direction.getOpposite())).isSolid()) {
                    this.dropItems(world, blockPos, blockState, 0);
                    world.removeBlock(blockPos);
                }
            }
        }
    }

    public void updateState(World world, BlockPos blockPos, BlockState blockState, boolean bl, boolean bl2, int i, BlockState blockState2) {
        Direction direction = blockState.get(FACING);
        boolean bl3 = blockState.get(ATTACHED);
        boolean bl4 = blockState.get(POWERED);
        boolean bl5 = !World.hasSolidTop(world, blockPos.down());
        boolean bl6 = !bl;
        boolean bl7 = false;
        int j = 0;
        BlockState[] blockStates = new BlockState[42];

        for (int k = 1; k < 42; k++) {
            BlockPos blockPos2 = blockPos.offset(direction, k);
            BlockState blockState3 = world.getBlockState(blockPos2);
            if (blockState3.getBlock() == Blocks.TRIPWIRE_HOOK) {
                if (blockState3.get(FACING) == direction.getOpposite()) {
                    j = k;
                }
                break;
            }

            if (blockState3.getBlock() != Blocks.TRIPWIRE && k != i) {
                blockStates[k] = null;
                bl6 = false;
            } else {
                if (k == i) {
                    blockState3 = (BlockState)Objects.firstNonNull(blockState2, blockState3);
                }

                boolean bl8 = !blockState3.get(TripwireBlock.DISARMED);
                boolean bl9 = blockState3.get(TripwireBlock.POWERED);
                boolean bl10 = blockState3.get(TripwireBlock.SUSPENDED);
                bl6 &= bl10 == bl5;
                bl7 |= bl8 && bl9;
                blockStates[k] = blockState3;
                if (k == i) {
                    world.scheduleTick(blockPos, this, this.getTickRate(world));
                    bl6 &= bl8;
                }
            }
        }

        bl6 &= j > 1;
        bl7 &= bl6;
        BlockState blockState4 = this.defaultState().set(ATTACHED, bl6).set(POWERED, bl7);
        if (j > 0) {
            BlockPos blockPos3 = blockPos.offset(direction, j);
            Direction direction2 = direction.getOpposite();
            world.setBlockState(blockPos3, blockState4.set(FACING, direction2), 3);
            this.updateNeighbors(world, blockPos3, direction2);
            this.playClickSound(world, blockPos3, bl6, bl7, bl3, bl4);
        }

        this.playClickSound(world, blockPos, bl6, bl7, bl3, bl4);
        if (!bl) {
            world.setBlockState(blockPos, blockState4.set(FACING, direction), 3);
            if (bl2) {
                this.updateNeighbors(world, blockPos, direction);
            }
        }

        if (bl3 != bl6) {
            for (int l = 1; l < j; l++) {
                BlockPos blockPos4 = blockPos.offset(direction, l);
                BlockState blockState5 = blockStates[l];
                if (blockState5 != null && world.getBlockState(blockPos4).getBlock() != Blocks.AIR) {
                    world.setBlockState(blockPos4, blockState5.set(ATTACHED, bl6), 3);
                }
            }
        }
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.updateState(world, blockPos, blockState, false, true, -1, null);
    }

    private void playClickSound(World world, BlockPos blockPos, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl2 && !bl4) {
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.6F);
        } else if (!bl2 && bl4) {
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.5F);
        } else if (bl && !bl3) {
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.click", 0.4F, 0.7F);
        } else if (!bl && bl3) {
            world.playSound(
                blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (world.random.nextFloat() * 0.2F + 0.9F)
            );
        }
    }

    private void updateNeighbors(World world, BlockPos blockPos, Direction direction) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.offset(direction.getOpposite()), this);
    }

    private boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canBePlaced(world, blockPos)) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        boolean bl = blockState.get(ATTACHED);
        boolean bl2 = blockState.get(POWERED);
        if (bl || bl2) {
            this.updateState(world, blockPos, blockState, true, false, -1, null);
        }

        if (bl2) {
            world.updateNeighbors(blockPos, this);
            world.updateNeighbors(blockPos.offset(blockState.get(FACING).getOpposite()), this);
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(i & 3)).set(POWERED, (i & 8) > 0).set(ATTACHED, (i & 4) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        i |= blockState.get(FACING).getIdHorizontal();
        if (blockState.get(POWERED)) {
            i |= 8;
        }

        if (blockState.get(ATTACHED)) {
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
        return new StateDefinition(this, FACING, POWERED, ATTACHED, SUSPENDED);
    }
}


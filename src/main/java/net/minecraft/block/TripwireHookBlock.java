package net.minecraft.block;

import com.google.common.base.MoreObjects;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireHookBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.3125, 0.0, 0.625, 0.6875, 0.625, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.3125, 0.0, 0.0, 0.6875, 0.625, 0.375);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.625, 0.0, 0.3125, 1.0, 0.625, 0.6875);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.0, 0.3125, 0.375, 0.625, 0.6875);

    public TripwireHookBlock() {
        super(Material.DECORATION, false);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(ATTACHED, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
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
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState2 = world.getBlockState(blockPos2);
        boolean bl = isExceptionForAttachment(blockState2.getBlock());
        return !bl
            && direction.getAxis().isHorizontal()
            && blockState2.getFaceShape(world, blockPos2, direction) == FaceShape.SOLID
            && !blockState2.isSignalSource();
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        return direction.getOpposite() == blockState.get(FACING) && !blockState.getOutlineShape(world, blockPos) ? Blocks.AIR.defaultState() : blockState;
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.defaultState().set(POWERED, false).set(ATTACHED, false);
        World world = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();
        Direction[] directions = blockPlaceContext.getNearestLookingDirections();

        for (Direction direction : directions) {
            if (direction.getAxis().isHorizontal()) {
                Direction direction2 = direction.getOpposite();
                blockState = blockState.set(FACING, direction2);
                if (blockState.getOutlineShape(world, blockPos)) {
                    return blockState;
                }
            }
        }

        return null;
    }

    @Override
    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, LivingEntity livingEntity, ItemStack itemStack) {
        this.updateState(world, blockPos, blockState, false, false, -1, null);
    }

    public void updateState(World world, BlockPos blockPos, BlockState blockState, boolean bl, boolean bl2, int i, @Nullable BlockState blockState2) {
        Direction direction = blockState.get(FACING);
        boolean bl3 = blockState.get(ATTACHED);
        boolean bl4 = blockState.get(POWERED);
        boolean bl5 = !bl;
        boolean bl6 = false;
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
                bl5 = false;
            } else {
                if (k == i) {
                    blockState3 = MoreObjects.firstNonNull(blockState2, blockState3);
                }

                boolean bl7 = !blockState3.get(TripwireBlock.DISARMED);
                boolean bl8 = blockState3.get(TripwireBlock.POWERED);
                bl6 |= bl7 && bl8;
                blockStates[k] = blockState3;
                if (k == i) {
                    world.scheduleTick(blockPos, this, this.getTickRate(world));
                    bl5 &= bl7;
                }
            }
        }

        bl5 &= j > 1;
        bl6 &= bl5;
        BlockState blockState4 = this.defaultState().set(ATTACHED, bl5).set(POWERED, bl6);
        if (j > 0) {
            BlockPos blockPos3 = blockPos.offset(direction, j);
            Direction direction2 = direction.getOpposite();
            world.setBlockState(blockPos3, blockState4.set(FACING, direction2), 3);
            this.updateNeighbors(world, blockPos3, direction2);
            this.playClickSound(world, blockPos3, bl5, bl6, bl3, bl4);
        }

        this.playClickSound(world, blockPos, bl5, bl6, bl3, bl4);
        if (!bl) {
            world.setBlockState(blockPos, blockState4.set(FACING, direction), 3);
            if (bl2) {
                this.updateNeighbors(world, blockPos, direction);
            }
        }

        if (bl3 != bl5) {
            for (int l = 1; l < j; l++) {
                BlockPos blockPos4 = blockPos.offset(direction, l);
                BlockState blockState5 = blockStates[l];
                if (blockState5 != null) {
                    world.setBlockState(blockPos4, blockState5.set(ATTACHED, bl5), 3);
                    if (!world.getBlockState(blockPos4).isAir()) {
                    }
                }
            }
        }
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.updateState(world, blockPos, blockState, false, true, -1, null);
    }

    private void playClickSound(World world, BlockPos blockPos, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl2 && !bl4) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_TRIPWIRE_CLICK_ON, SoundCategory.BLOCKS, 0.4F, 0.6F);
        } else if (!bl2 && bl4) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_TRIPWIRE_CLICK_OFF, SoundCategory.BLOCKS, 0.4F, 0.5F);
        } else if (bl && !bl3) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_TRIPWIRE_ATTACH, SoundCategory.BLOCKS, 0.4F, 0.7F);
        } else if (!bl && bl3) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_TRIPWIRE_DETACH, SoundCategory.BLOCKS, 0.4F, 1.2F / (world.random.nextFloat() * 0.2F + 0.9F));
        }
    }

    private void updateNeighbors(World world, BlockPos blockPos, Direction direction) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.offset(direction.getOpposite()), this);
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            boolean bl = blockState.get(ATTACHED);
            boolean bl2 = blockState.get(POWERED);
            if (bl || bl2) {
                this.updateState(world, blockPos, blockState, true, false, -1, null);
            }

            if (bl2) {
                world.updateNeighbors(blockPos, this);
                world.updateNeighbors(blockPos.offset(blockState.get(FACING).getOpposite()), this);
            }

            super.onRemoved(blockState, world, blockPos, blockState2);
        }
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
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, POWERED, ATTACHED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


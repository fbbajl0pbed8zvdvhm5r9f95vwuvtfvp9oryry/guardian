package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class LeverBlock extends FaceAttachedHorizontalFacingBlock {
    public static final BooleanProperty POWERED = net.minecraft.state.property.Properties.POWERED;
    protected static final VoxelShape NORTH_SHAPE = Block.block(5.0, 4.0, 10.0, 11.0, 12.0, 16.0);
    protected static final VoxelShape SOUTH_SHAPE = Block.block(5.0, 4.0, 0.0, 11.0, 12.0, 6.0);
    protected static final VoxelShape WEST_SHAPE = Block.block(10.0, 4.0, 5.0, 16.0, 12.0, 11.0);
    protected static final VoxelShape EAST_SHAPE = Block.block(0.0, 4.0, 5.0, 6.0, 12.0, 11.0);
    protected static final VoxelShape FLOOR_SHAPE_Z = Block.block(5.0, 0.0, 4.0, 11.0, 6.0, 12.0);
    protected static final VoxelShape FLOOR_SHAPE_X = Block.block(4.0, 0.0, 5.0, 12.0, 6.0, 11.0);
    protected static final VoxelShape CEILING_SHAPE_Z = Block.block(5.0, 10.0, 4.0, 11.0, 16.0, 12.0);
    protected static final VoxelShape CEILING_SHAPE_X = Block.block(4.0, 10.0, 5.0, 12.0, 16.0, 11.0);

    protected LeverBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(FACE, AttachFace.WALL));
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        switch ((AttachFace)blockState.get(FACE)) {
            case FLOOR:
                switch (blockState.get(FACING).getAxis()) {
                    case X:
                        return FLOOR_SHAPE_X;
                    case Z:
                    default:
                        return FLOOR_SHAPE_Z;
                }
            case WALL:
                switch ((Direction)blockState.get(FACING)) {
                    case EAST:
                        return EAST_SHAPE;
                    case WEST:
                        return WEST_SHAPE;
                    case SOUTH:
                        return SOUTH_SHAPE;
                    case NORTH:
                    default:
                        return NORTH_SHAPE;
                }
            case CEILING:
            default:
                switch (blockState.get(FACING).getAxis()) {
                    case X:
                        return CEILING_SHAPE_X;
                    case Z:
                    default:
                        return CEILING_SHAPE_Z;
                }
        }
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
        blockState = blockState.m_70434050(POWERED);
        boolean bl = blockState.get(POWERED);
        if (world.isClient) {
            if (bl) {
                spawnParticle(blockState, world, blockPos, 1.0F);
            }

            return true;
        } else {
            world.setBlockState(blockPos, blockState, 3);
            float i = bl ? 0.6F : 0.5F;
            world.playSound(null, blockPos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.3F, i);
            this.updateNeighbors(blockState, world, blockPos);
            return true;
        }
    }

    private static void spawnParticle(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, float f) {
        Direction direction = blockState.get(FACING).getOpposite();
        Direction direction2 = getFacing(blockState).getOpposite();
        double d = blockPos.getX() + 0.5 + 0.1 * direction.getOffsetX() + 0.2 * direction2.getOffsetX();
        double e = blockPos.getY() + 0.5 + 0.1 * direction.getOffsetY() + 0.2 * direction2.getOffsetY();
        double g = blockPos.getZ() + 0.5 + 0.1 * direction.getOffsetZ() + 0.2 * direction2.getOffsetZ();
        worldAccess.addParticle(new DustParticleOptions(1.0F, 0.0F, 0.0F, f), d, e, g, 0.0, 0.0, 0.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(POWERED) && random.nextFloat() < 0.25F) {
            spawnParticle(blockState, world, blockPos, 0.5F);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl && blockState.getBlock() != blockState2.getBlock()) {
            if (blockState.get(POWERED)) {
                this.updateNeighbors(blockState, world, blockPos);
            }

            super.onRemoved(blockState, world, blockPos, blockState2, bl);
        }
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(POWERED) && getFacing(blockState) == direction ? 15 : 0;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    private void updateNeighbors(BlockState blockState, World world, BlockPos blockPos) {
        world.updateNeighbors(blockPos, this);
        world.updateNeighbors(blockPos.offset(getFacing(blockState).getOpposite()), this);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACE, FACING, POWERED);
    }

    @Override
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


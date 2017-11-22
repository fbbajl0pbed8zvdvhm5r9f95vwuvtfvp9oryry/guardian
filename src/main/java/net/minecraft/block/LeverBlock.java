package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeverBlock extends FaceAttachedHorizontalFacingBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    protected static final VoxelShape NORTH_SHAPE = VoxelShapes.block(0.3125, 0.2F, 0.625, 0.6875, 0.8F, 1.0);
    protected static final VoxelShape SOUTH_SHAPE = VoxelShapes.block(0.3125, 0.2F, 0.0, 0.6875, 0.8F, 0.375);
    protected static final VoxelShape WEST_SHAPE = VoxelShapes.block(0.625, 0.2F, 0.3125, 1.0, 0.8F, 0.6875);
    protected static final VoxelShape EAST_SHAPE = VoxelShapes.block(0.0, 0.2F, 0.3125, 0.375, 0.8F, 0.6875);
    protected static final VoxelShape CEILING_SHAPE = VoxelShapes.block(0.25, 0.0, 0.25, 0.75, 0.6F, 0.75);
    protected static final VoxelShape FLOOR_SHAPE = VoxelShapes.block(0.25, 0.4F, 0.25, 0.75, 1.0, 0.75);

    protected LeverBlock() {
        super(Material.DECORATION, Material.DECORATION.getColor(), false);
        this.setDefaultState(
            this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(FACE, FaceAttachedHorizontalFacingBlock.AttachmentFace.WALL)
        );
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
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
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((FaceAttachedHorizontalFacingBlock.AttachmentFace)blockState.get(FACE)) {
            case FLOOR:
                return CEILING_SHAPE;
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
                return FLOOR_SHAPE;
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
        blockState = blockState.next(POWERED);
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

    private static void spawnParticle(BlockState blockState, World world, BlockPos blockPos, float f) {
        Direction direction = blockState.get(FACING).getOpposite();
        Direction direction2 = getFacing(blockState).getOpposite();
        double d = blockPos.getX() + 0.5 + 0.1 * direction.getOffsetX() + 0.2 * direction2.getOffsetX();
        double e = blockPos.getY() + 0.5 + 0.1 * direction.getOffsetY() + 0.2 * direction2.getOffsetY();
        double g = blockPos.getZ() + 0.5 + 0.1 * direction.getOffsetZ() + 0.2 * direction2.getOffsetZ();
        world.addParticle(new DustParticleOptions(1.0F, 0.0F, 0.0F, f), d, e, g, 0.0, 0.0, 0.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(POWERED) && random.nextFloat() < 0.25F) {
            spawnParticle(blockState, world, blockPos, 0.5F);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
            if (blockState.get(POWERED)) {
                this.updateNeighbors(blockState, world, blockPos);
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
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACE, FACING, POWERED);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}


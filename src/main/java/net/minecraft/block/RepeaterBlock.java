package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class RepeaterBlock extends DiodeBlock {
    public static final BooleanProperty LOCKED = net.minecraft.state.property.Properties.LOCKED;
    public static final IntegerProperty DELAY = net.minecraft.state.property.Properties.DELAY;

    protected RepeaterBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(DELAY, 1).set(LOCKED, false).set(POWERED, false));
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
        if (!playerEntity.abilities.canModifyWorld) {
            return false;
        }

        world.setBlockState(blockPos, blockState.m_70434050(DELAY), 3);
        return true;
    }

    @Override
    protected int getDelay(BlockState blockState) {
        return blockState.get(DELAY) * 2;
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = super.getPlacementState(blockPlaceContext);
        return blockState.set(LOCKED, this.isLocked(blockPlaceContext.getWorld(), blockPlaceContext.getPos(), blockState));
    }

    @Override
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return !worldAccess.isClient() && direction.getAxis() != blockState.get(FACING).getAxis()
            ? blockState.set(LOCKED, this.isLocked(worldAccess, blockPos, blockState))
            : super.updateShape(blockState, direction, blockState2, worldAccess, blockPos, blockPos2);
    }

    @Override
    public boolean isLocked(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        return this.getInputSignalFromSides(worldView, blockPos, blockState) > 0;
    }

    @Override
    protected boolean isValidSideInput(BlockState blockState) {
        return isDiode(blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(POWERED)) {
            Direction direction = blockState.get(FACING);
            double d = blockPos.getX() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
            double e = blockPos.getY() + 0.4F + (random.nextFloat() - 0.5F) * 0.2;
            double f = blockPos.getZ() + 0.5F + (random.nextFloat() - 0.5F) * 0.2;
            float g = -5.0F;
            if (random.nextBoolean()) {
                g = blockState.get(DELAY) * 2 - 1;
            }

            g /= 16.0F;
            double h = g * direction.getOffsetX();
            double i = g * direction.getOffsetZ();
            world.addParticle(DustParticleOptions.REDSTONE, d + h, e, f + i, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, DELAY, LOCKED, POWERED);
    }
}


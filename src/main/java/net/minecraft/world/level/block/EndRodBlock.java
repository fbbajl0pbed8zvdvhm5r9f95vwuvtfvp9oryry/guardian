package net.minecraft.world.level.block;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;

public class EndRodBlock extends RodBlock {
    protected EndRodBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace();
        BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().relative(direction.getOpposite()));
        return blockState.is(this) && blockState.getValue(FACING) == direction
            ? this.defaultBlockState().setValue(FACING, direction.getOpposite())
            : this.defaultBlockState().setValue(FACING, direction);
    }

    /**
     * Called periodically clientside on blocks near the player to show effects (like furnace fire particles). Note that this method is unrelated to {@link randomTick} and {@link #needsRandomTick}, and will always be called regardless of whether the block can receive random update ticks
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, Random rand) {
        Direction direction = state.getValue(FACING);
        double d = pos.getX() + 0.55 - rand.nextFloat() * 0.1F;
        double e = pos.getY() + 0.55 - rand.nextFloat() * 0.1F;
        double f = pos.getZ() + 0.55 - rand.nextFloat() * 0.1F;
        double g = 0.4F - (rand.nextFloat() + rand.nextFloat()) * 0.4F;
        if (rand.nextInt(5) == 0) {
            level.addParticle(
                ParticleTypes.END_ROD,
                d + direction.getStepX() * g,
                e + direction.getStepY() * g,
                f + direction.getStepZ() * g,
                rand.nextGaussian() * 0.005,
                rand.nextGaussian() * 0.005,
                rand.nextGaussian() * 0.005
            );
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    /**
     * @deprecated call via {@link IBlockState#getMobilityFlag()} whenever possible. Implementing/overriding is fine.
     */
    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }
}


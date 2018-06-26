package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.DustParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneTorchBlock extends TorchBlock {
    public static final BooleanProperty LIT = net.minecraft.state.property.Properties.LIT;
    private static final Map<BlockView, List<RedstoneTorchBlock.ToggleEntry>> RECENT_TOGGLES = Maps.newHashMap();

    protected RedstoneTorchBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LIT, true));
    }

    @Override
    public int getTickRate(WorldView worldView) {
        return 2;
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        for (Direction direction : Direction.values()) {
            world.updateNeighbors(blockPos.offset(direction), this);
        }
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl) {
            for (Direction direction : Direction.values()) {
                world.updateNeighbors(blockPos.offset(direction), this);
            }
        }
    }

    @Override
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return blockState.get(LIT) && Direction.UP != direction ? 15 : 0;
    }

    protected boolean hasNeighborSignal(World world, BlockPos blockPos, BlockState blockState) {
        return world.hasSignal(blockPos.down(), Direction.DOWN);
    }

    @Override
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        doTick(blockState, world, blockPos, random, this.hasNeighborSignal(world, blockPos, blockState));
    }

    public static void doTick(BlockState blockState, World world, BlockPos blockPos, Random random, boolean bl) {
        List<RedstoneTorchBlock.ToggleEntry> list = RECENT_TOGGLES.get(world);

        while (list != null && !list.isEmpty() && world.getTime() - list.get(0).time > 60L) {
            list.remove(0);
        }

        if (blockState.get(LIT)) {
            if (bl) {
                world.setBlockState(blockPos, blockState.set(LIT, false), 3);
                if (shouldBurnOut(world, blockPos, true)) {
                    world.playSound(
                        null,
                        blockPos,
                        SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT,
                        SoundCategory.BLOCKS,
                        0.5F,
                        2.6F + (world.random.nextFloat() - world.random.nextFloat()) * 0.8F
                    );

                    for (int i = 0; i < 5; i++) {
                        double d = blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                        double e = blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                        double f = blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                        world.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
                    }

                    world.getBlockTicks().scheduleTick(blockPos, world.getBlockState(blockPos).getBlock(), 160);
                }
            }
        } else if (!bl && !shouldBurnOut(world, blockPos, false)) {
            world.setBlockState(blockPos, blockState.set(LIT, true), 3);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (blockState.get(LIT) == this.hasNeighborSignal(world, blockPos, blockState) && !world.getBlockTicks().willTickThisTick(blockPos, this)) {
            world.getBlockTicks().scheduleTick(blockPos, this, this.getTickRate(world));
        }
    }

    @Override
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? blockState.getSignal(blockView, blockPos, direction) : 0;
    }

    @Override
    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LIT)) {
            double d = blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double e = blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            double f = blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            world.addParticle(DustParticleOptions.REDSTONE, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public int getLight(BlockState blockState) {
        return blockState.get(LIT) ? super.getLight(blockState) : 0;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    private static boolean shouldBurnOut(World world, BlockPos blockPos, boolean bl) {
        List<RedstoneTorchBlock.ToggleEntry> list = RECENT_TOGGLES.get(world);
        if (list == null) {
            list = Lists.newArrayList();
            RECENT_TOGGLES.put(world, list);
        }

        if (bl) {
            list.add(new RedstoneTorchBlock.ToggleEntry(blockPos.immutable(), world.getTime()));
        }

        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            RedstoneTorchBlock.ToggleEntry toggleEntry = list.get(j);
            if (toggleEntry.pos.equals(blockPos) && ++i >= 8) {
                return true;
            }
        }

        return false;
    }

    public static class ToggleEntry {
        private final BlockPos pos;
        private final long time;

        public ToggleEntry(BlockPos blockPos, long l) {
            this.pos = blockPos;
            this.time = l;
        }
    }
}


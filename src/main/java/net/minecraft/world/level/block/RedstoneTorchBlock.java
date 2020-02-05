package net.minecraft.world.level.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class RedstoneTorchBlock extends TorchBlock {
    public static final BooleanProperty LIT;
    private static final Map<BlockGetter, List<Toggle>> RECENT_TOGGLES;

    protected RedstoneTorchBlock(Block.Properties properties) {
        super(properties, DustParticleOptions.REDSTONE);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(LIT, true));
    }

    public int getTickDelay(LevelReader levelReader) {
        return 2;
    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        Direction[] var6 = Direction.values();
        int var7 = var6.length;

        for(int var8 = 0; var8 < var7; ++var8) {
            Direction direction = var6[var8];
            level.updateNeighborsAt(blockPos.relative(direction), this);
        }

    }

    public void onRemove(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!bl) {
            Direction[] var6 = Direction.values();
            int var7 = var6.length;

            for(int var8 = 0; var8 < var7; ++var8) {
                Direction direction = var6[var8];
                level.updateNeighborsAt(blockPos.relative(direction), this);
            }

        }
    }

    public int getSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return (Boolean)blockState.getValue(LIT) && Direction.UP != direction ? 15 : 0;
    }

    protected boolean hasNeighborSignal(Level level, BlockPos blockPos, BlockState blockState) {
        return level.hasSignal(blockPos.below(), Direction.DOWN);
    }

    public void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, Random random) {
        handleTick(blockState, serverLevel, blockPos, random, this.hasNeighborSignal(serverLevel, blockPos, blockState));
    }

    public static void handleTick(BlockState blockState, Level level, BlockPos blockPos, Random random, boolean bl) {
        List<Toggle> list = (List)RECENT_TOGGLES.get(level);

        while(list != null && !list.isEmpty() && level.getGameTime() - ((Toggle)list.get(0)).when > 60L) {
            list.remove(0);
        }

        if ((Boolean)blockState.getValue(LIT)) {
            if (bl) {
                level.setBlock(blockPos, (BlockState)blockState.setValue(LIT, false), 3);
                if (isToggledTooFrequently(level, blockPos, true)) {
                    level.levelEvent(1502, blockPos, 0);
                    level.getBlockTicks().scheduleTick(blockPos, level.getBlockState(blockPos).getBlock(), 160);
                }
            }
        } else if (!bl && !isToggledTooFrequently(level, blockPos, false)) {
            level.setBlock(blockPos, (BlockState)blockState.setValue(LIT, true), 3);
        }

    }

    public void neighborChanged(BlockState blockState, Level level, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if ((Boolean)blockState.getValue(LIT) == this.hasNeighborSignal(level, blockPos, blockState) && !level.getBlockTicks().willTickThisTick(blockPos, this)) {
            level.getBlockTicks().scheduleTick(blockPos, this, this.getTickDelay(level));
        }

    }

    public int getDirectSignal(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, Direction direction) {
        return direction == Direction.DOWN ? blockState.getSignal(blockGetter, blockPos, direction) : 0;
    }

    public boolean isSignalSource(BlockState blockState) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, Random random) {
        if ((Boolean)blockState.getValue(LIT)) {
            double d = (double)blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double e = (double)blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            double f = (double)blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            level.addParticle(this.flameParticle, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    public int getLightEmission(BlockState blockState) {
        return (Boolean)blockState.getValue(LIT) ? super.getLightEmission(blockState) : 0;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    private static boolean isToggledTooFrequently(Level level, BlockPos blockPos, boolean bl) {
        List<Toggle> list = (List)RECENT_TOGGLES.computeIfAbsent(level, (blockGetter) -> {
            return Lists.newArrayList();
        });
        if (bl) {
            list.add(new Toggle(blockPos.immutable(), level.getGameTime()));
        }

        int i = 0;

        for(int j = 0; j < list.size(); ++j) {
            Toggle toggle = (Toggle)list.get(j);
            if (toggle.pos.equals(blockPos)) {
                ++i;
                if (i >= 8) {
                    return true;
                }
            }
        }

        return false;
    }

    static {
        LIT = BlockStateProperties.LIT;
        RECENT_TOGGLES = new WeakHashMap();
    }

    public static class Toggle {
        private final BlockPos pos;
        private final long when;

        public Toggle(BlockPos blockPos, long l) {
            this.pos = blockPos;
            this.when = l;
        }
    }
}


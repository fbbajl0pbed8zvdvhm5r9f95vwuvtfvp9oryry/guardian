package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class SimpleStateProvider extends BlockStateProvider {
    public static final Codec<SimpleStateProvider> CODEC;
    private final BlockState state;

    protected SimpleStateProvider(BlockState blockState) {
        this.state = blockState;
    }

    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.SIMPLE_STATE_PROVIDER;
    }

    public BlockState getState(Random random, BlockPos blockPos) {
        return this.state;
    }

    static {
        CODEC = BlockState.CODEC.fieldOf("state").xmap(SimpleStateProvider::new, (simpleStateProvider) -> {
            return simpleStateProvider.state;
        }).codec();
    }
}


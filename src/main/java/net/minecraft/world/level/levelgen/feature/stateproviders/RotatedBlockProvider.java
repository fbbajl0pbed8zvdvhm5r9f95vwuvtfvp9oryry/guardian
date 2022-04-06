package net.minecraft.world.level.levelgen.feature.stateproviders;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class RotatedBlockProvider extends BlockStateProvider {
    public static final Codec<RotatedBlockProvider> CODEC;
    private final Block block;

    public RotatedBlockProvider(Block block) {
        this.block = block;
    }

    protected BlockStateProviderType<?> type() {
        return BlockStateProviderType.ROTATED_BLOCK_PROVIDER;
    }

    public BlockState getState(RandomSource randomSource, BlockPos blockPos) {
        Direction.Axis axis = Direction.Axis.getRandom(randomSource);
        return (BlockState)this.block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    static {
        CODEC = BlockState.CODEC.fieldOf("state").xmap(BlockBehaviour.BlockStateBase::getBlock, Block::defaultBlockState).xmap(RotatedBlockProvider::new, (rotatedBlockProvider) -> {
            return rotatedBlockProvider.block;
        }).codec();
    }
}


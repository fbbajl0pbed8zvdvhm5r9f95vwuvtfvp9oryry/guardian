package net.minecraft.world.level.block.grower;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public abstract class AbstractTreeGrower {
    /**
     * @return the key of this tree
     */
    @Nullable
    protected abstract ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers);

    public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
        ResourceKey<ConfiguredFeature<?, ?>> resourceKey = this.getConfiguredFeature(random, this.hasFlowers(level, pos));
        if (resourceKey == null) {
            return false;
        }

        Holder<ConfiguredFeature<?, ?>> holder = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(resourceKey).orElse(null);
        if (holder == null) {
            return false;
        }

        ConfiguredFeature<?, ?> configuredFeature = holder.value();
        BlockState blockState = level.getFluidState(pos).createLegacyBlock();
        level.setBlock(pos, blockState, 4);
        if (configuredFeature.place(level, generator, random, pos)) {
            if (level.getBlockState(pos) == blockState) {
                level.sendBlockUpdated(pos, state, blockState, 2);
            }

            return true;
        } else {
            level.setBlock(pos, state, 4);
            return false;
        }
    }

    private boolean hasFlowers(LevelAccessor level, BlockPos pos) {
        for (BlockPos blockPos : BlockPos.MutableBlockPos.betweenClosed(pos.below().north(2).west(2), pos.above().south(2).east(2))) {
            if (level.getBlockState(blockPos).is(BlockTags.FLOWERS)) {
                return true;
            }
        }

        return false;
    }
}


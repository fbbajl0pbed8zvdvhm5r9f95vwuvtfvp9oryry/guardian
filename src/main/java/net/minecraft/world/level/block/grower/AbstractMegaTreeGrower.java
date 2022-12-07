package net.minecraft.world.level.block.grower;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public abstract class AbstractMegaTreeGrower extends AbstractTreeGrower {
    @Override
    public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random) {
        for (int i = 0; i >= -1; i--) {
            for (int j = 0; j >= -1; j--) {
                if (isTwoByTwoSapling(state, level, pos, i, j)) {
                    return this.placeMega(level, generator, pos, state, random, i, j);
                }
            }
        }

        return super.growTree(level, generator, pos, state, random);
    }

    /**
     * @return the key of the huge variant of this tree
     */
    @Nullable
    protected abstract ResourceKey<ConfiguredFeature<?, ?>> getConfiguredMegaFeature(RandomSource random);

    public boolean placeMega(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, RandomSource random, int branchX, int branchY) {
        ResourceKey<ConfiguredFeature<?, ?>> resourceKey = this.getConfiguredMegaFeature(random);
        if (resourceKey == null) {
            return false;
        }

        Holder<ConfiguredFeature<?, ?>> holder = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(resourceKey).orElse(null);
        if (holder == null) {
            return false;
        }

        ConfiguredFeature<?, ?> configuredFeature = holder.value();
        BlockState blockState = Blocks.AIR.defaultBlockState();
        level.setBlock(pos.offset(branchX, 0, branchY), blockState, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY), blockState, 4);
        level.setBlock(pos.offset(branchX, 0, branchY + 1), blockState, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY + 1), blockState, 4);
        if (configuredFeature.place(level, generator, random, pos.offset(branchX, 0, branchY))) {
            return true;
        }

        level.setBlock(pos.offset(branchX, 0, branchY), state, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY), state, 4);
        level.setBlock(pos.offset(branchX, 0, branchY + 1), state, 4);
        level.setBlock(pos.offset(branchX + 1, 0, branchY + 1), state, 4);
        return false;
    }

    public static boolean isTwoByTwoSapling(BlockState blockUnder, BlockGetter level, BlockPos pos, int xOffset, int zOffset) {
        Block block = blockUnder.getBlock();
        return level.getBlockState(pos.offset(xOffset, 0, zOffset)).is(block)
            && level.getBlockState(pos.offset(xOffset + 1, 0, zOffset)).is(block)
            && level.getBlockState(pos.offset(xOffset, 0, zOffset + 1)).is(block)
            && level.getBlockState(pos.offset(xOffset + 1, 0, zOffset + 1)).is(block);
    }
}


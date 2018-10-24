package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public abstract class AbstractTreeFeature<T extends Configuration> extends Feature<T> {
    public AbstractTreeFeature(Function<Dynamic<?>, ? extends T> function, boolean bl) {
        super(function, bl);
    }

    protected boolean canReplace(Block block) {
        BlockState blockState = block.defaultState();
        return blockState.isAir()
            || blockState.is(BlockTags.LEAVES)
            || block == Blocks.GRASS_BLOCK
            || Block.isDirt(block)
            || block.is(BlockTags.LOGS)
            || block.is(BlockTags.SAPLINGS)
            || block == Blocks.VINE;
    }

    protected void placeDirt(WorldAccess worldAccess, BlockPos blockPos) {
        if (!Block.isDirt(worldAccess.getBlockState(blockPos).getBlock())) {
            this.setBlockState(worldAccess, blockPos, Blocks.DIRT.defaultState());
        }
    }

    @Override
    protected void setBlockState(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        this.doSetBlockState(worldAccess, blockPos, blockState);
    }

    protected final void setBlockState(Set<BlockPos> set, WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        this.doSetBlockState(worldAccess, blockPos, blockState);
        if (BlockTags.LOGS.contains(blockState.getBlock())) {
            set.add(blockPos.immutable());
        }
    }

    private void doSetBlockState(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        if (this.notifyNeighbors) {
            worldAccess.setBlockState(blockPos, blockState, 19);
        } else {
            worldAccess.setBlockState(blockPos, blockState, 18);
        }
    }

    @Override
    public final boolean place(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, T configuration
    ) {
        Set<BlockPos> set = Sets.newHashSet();
        boolean bl = this.doPlace(set, worldAccess, random, blockPos);
        List<Set<BlockPos>> list = Lists.newArrayList();
        int i = 6;

        for (int j = 0; j < 6; j++) {
            list.add(Sets.newHashSet());
        }

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            if (bl && !set.isEmpty()) {
                for (BlockPos blockPos2 : Lists.newArrayList(set)) {
                    for (Direction direction : Direction.values()) {
                        pooledMutable.set(blockPos2).move(direction);
                        if (!set.contains(pooledMutable)) {
                            BlockState blockState = worldAccess.getBlockState(pooledMutable);
                            if (blockState.m_32529332(Properties.DISTANCE)) {
                                list.get(0).add(pooledMutable.immutable());
                                this.doSetBlockState(worldAccess, pooledMutable, blockState.set(Properties.DISTANCE, 1));
                            }
                        }
                    }
                }
            }

            for (int k = 1; k < 6; k++) {
                Set<BlockPos> set2 = list.get(k - 1);
                Set<BlockPos> set3 = list.get(k);

                for (BlockPos blockPos3 : set2) {
                    for (Direction direction2 : Direction.values()) {
                        pooledMutable.set(blockPos3).move(direction2);
                        if (!set2.contains(pooledMutable) && !set3.contains(pooledMutable)) {
                            BlockState blockState2 = worldAccess.getBlockState(pooledMutable);
                            if (blockState2.m_32529332(Properties.DISTANCE)) {
                                int l = blockState2.get(Properties.DISTANCE);
                                if (l > k + 1) {
                                    BlockState blockState3 = blockState2.set(Properties.DISTANCE, k + 1);
                                    this.doSetBlockState(worldAccess, pooledMutable, blockState3);
                                    set3.add(pooledMutable.immutable());
                                }
                            }
                        }
                    }
                }
            }
        }

        return bl;
    }

    protected abstract boolean doPlace(Set<BlockPos> set, WorldAccess worldAccess, Random random, BlockPos blockPos);
}


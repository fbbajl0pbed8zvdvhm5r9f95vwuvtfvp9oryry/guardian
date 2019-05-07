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
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.BitSetVoxelSet;
import net.minecraft.block.shape.VoxelSet;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.BlockTags;
import net.minecraft.unmapped.C_14120560;
import net.minecraft.unmapped.C_97772630;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableWorld;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public abstract class AbstractTreeFeature<T extends Configuration> extends Feature<T> {
    public AbstractTreeFeature(Function<Dynamic<?>, ? extends T> function, boolean bl) {
        super(function, bl);
    }

    protected static boolean m_11495834(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(
            blockPos,
            blockState -> {
                Block block = blockState.getBlock();
                return blockState.isAir()
                    || blockState.is(BlockTags.LEAVES)
                    || block == Blocks.GRASS_BLOCK
                    || Block.isDirt(block)
                    || block.is(BlockTags.LOGS)
                    || block.is(BlockTags.SAPLINGS)
                    || block == Blocks.VINE;
            }
        );
    }

    protected static boolean m_65628508(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, BlockState::isAir);
    }

    protected static boolean m_65825978(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> Block.isDirt(blockState.getBlock()));
    }

    protected static boolean m_32107685(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> blockState.getBlock() == Blocks.WATER);
    }

    protected static boolean m_57648954(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> blockState.is(BlockTags.LEAVES));
    }

    protected static boolean m_97620912(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> blockState.isAir() || blockState.is(BlockTags.LEAVES));
    }

    protected static boolean m_59136815(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> {
            Block block = blockState.getBlock();
            return Block.isDirt(block) || block == Blocks.GRASS_BLOCK;
        });
    }

    protected static boolean m_81421218(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> {
            Block block = blockState.getBlock();
            return Block.isDirt(block) || block == Blocks.GRASS_BLOCK || block == Blocks.FARMLAND;
        });
    }

    protected static boolean m_14290139(C_14120560 c_14120560, BlockPos blockPos) {
        return c_14120560.m_75931367(blockPos, blockState -> {
            Material material = blockState.getMaterial();
            return material == Material.REPLACEABLE_PLANT;
        });
    }

    protected void m_15780585(C_97772630 c_97772630, BlockPos blockPos) {
        if (!m_65825978(c_97772630, blockPos)) {
            this.setBlockState(c_97772630, blockPos, Blocks.DIRT.defaultState());
        }
    }

    @Override
    protected void setBlockState(ModifiableWorld modifiableWorld, BlockPos blockPos, BlockState blockState) {
        this.doSetBlockState(modifiableWorld, blockPos, blockState);
    }

    protected final void setBlockState(Set<BlockPos> set, ModifiableWorld modifiableWorld, BlockPos blockPos, BlockState blockState, StructureBox structureBox) {
        this.doSetBlockState(modifiableWorld, blockPos, blockState);
        structureBox.union(new StructureBox(blockPos, blockPos));
        if (BlockTags.LOGS.contains(blockState.getBlock())) {
            set.add(blockPos.immutable());
        }
    }

    private void doSetBlockState(ModifiableWorld modifiableWorld, BlockPos blockPos, BlockState blockState) {
        if (this.notifyNeighbors) {
            modifiableWorld.setBlockState(blockPos, blockState, 19);
        } else {
            modifiableWorld.setBlockState(blockPos, blockState, 18);
        }
    }

    @Override
    public final boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        T configuration
    ) {
        Set<BlockPos> set = Sets.newHashSet();
        StructureBox structureBox = StructureBox.infinite();
        boolean bl = this.doPlace(set, worldAccess, random, blockPos, structureBox);
        if (structureBox.minX > structureBox.maxX) {
            return false;
        }

        List<Set<BlockPos>> list = Lists.newArrayList();
        int i = 6;

        for (int j = 0; j < 6; j++) {
            list.add(Sets.newHashSet());
        }

        VoxelSet voxelSet = new BitSetVoxelSet(structureBox.getSpanX(), structureBox.getSpanY(), structureBox.getSpanZ());

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            if (bl && !set.isEmpty()) {
                for (BlockPos blockPos2 : Lists.newArrayList(set)) {
                    if (structureBox.contains(blockPos2)) {
                        voxelSet.set(
                            blockPos2.getX() - structureBox.minX, blockPos2.getY() - structureBox.minY, blockPos2.getZ() - structureBox.minZ, true, true
                        );
                    }

                    for (Direction direction : Direction.values()) {
                        pooledMutable.set(blockPos2).move(direction);
                        if (!set.contains(pooledMutable)) {
                            BlockState blockState = worldAccess.getBlockState(pooledMutable);
                            if (blockState.m_32529332(Properties.DISTANCE)) {
                                list.get(0).add(pooledMutable.immutable());
                                this.doSetBlockState(worldAccess, pooledMutable, blockState.set(Properties.DISTANCE, 1));
                                if (structureBox.contains(pooledMutable)) {
                                    voxelSet.set(
                                        pooledMutable.getX() - structureBox.minX,
                                        pooledMutable.getY() - structureBox.minY,
                                        pooledMutable.getZ() - structureBox.minZ,
                                        true,
                                        true
                                    );
                                }
                            }
                        }
                    }
                }
            }

            for (int k = 1; k < 6; k++) {
                Set<BlockPos> set2 = list.get(k - 1);
                Set<BlockPos> set3 = list.get(k);

                for (BlockPos blockPos3 : set2) {
                    if (structureBox.contains(blockPos3)) {
                        voxelSet.set(
                            blockPos3.getX() - structureBox.minX, blockPos3.getY() - structureBox.minY, blockPos3.getZ() - structureBox.minZ, true, true
                        );
                    }

                    for (Direction direction2 : Direction.values()) {
                        pooledMutable.set(blockPos3).move(direction2);
                        if (!set2.contains(pooledMutable) && !set3.contains(pooledMutable)) {
                            BlockState blockState2 = worldAccess.getBlockState(pooledMutable);
                            if (blockState2.m_32529332(Properties.DISTANCE)) {
                                int l = blockState2.get(Properties.DISTANCE);
                                if (l > k + 1) {
                                    BlockState blockState3 = blockState2.set(Properties.DISTANCE, k + 1);
                                    this.doSetBlockState(worldAccess, pooledMutable, blockState3);
                                    if (structureBox.contains(pooledMutable)) {
                                        voxelSet.set(
                                            pooledMutable.getX() - structureBox.minX,
                                            pooledMutable.getY() - structureBox.minY,
                                            pooledMutable.getZ() - structureBox.minZ,
                                            true,
                                            true
                                        );
                                    }

                                    set3.add(pooledMutable.immutable());
                                }
                            }
                        }
                    }
                }
            }
        }

        StructureTemplate.m_45089684(worldAccess, 3, voxelSet, structureBox.minX, structureBox.minY, structureBox.minZ);
        return bl;
    }

    protected abstract boolean doPlace(Set<BlockPos> set, C_97772630 c_97772630, Random random, BlockPos blockPos, StructureBox structureBox);
}


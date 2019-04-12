package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class VoidStartPlatformFeature extends Feature<FlowerConfiguration> {
    private static final BlockPos f_9992469 = new BlockPos(8, 3, 8);
    private static final ChunkPos f_4954255 = new ChunkPos(f_9992469);

    public VoidStartPlatformFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    private static int m_9463281(int i, int j, int k, int l) {
        return Math.max(Math.abs(i - k), Math.abs(j - l));
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        ChunkPos chunkPos = new ChunkPos(blockPos);
        if (m_9463281(chunkPos.x, chunkPos.z, f_4954255.x, f_4954255.z) > 1) {
            return true;
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = chunkPos.getMinBlockPosZ(); i <= chunkPos.getMaxBlockPosZ(); i++) {
            for (int j = chunkPos.getMinBlockPosX(); j <= chunkPos.getMaxBlockPosX(); j++) {
                if (m_9463281(f_9992469.getX(), f_9992469.getZ(), j, i) <= 16) {
                    mutable.set(j, f_9992469.getY(), i);
                    if (mutable.equals(f_9992469)) {
                        worldAccess.setBlockState(mutable, Blocks.COBBLESTONE.defaultState(), 2);
                    } else {
                        worldAccess.setBlockState(mutable, Blocks.STONE.defaultState(), 2);
                    }
                }
            }
        }

        return true;
    }
}


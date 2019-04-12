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
    private static final BlockPos f_70507709 = new BlockPos(8, 3, 8);
    private static final ChunkPos f_77025176 = new ChunkPos(f_70507709);

    public VoidStartPlatformFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    private static int m_55733978(int i, int j, int k, int l) {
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
        if (m_55733978(chunkPos.x, chunkPos.z, f_77025176.x, f_77025176.z) > 1) {
            return true;
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = chunkPos.getMinBlockPosZ(); i <= chunkPos.getMaxBlockPosZ(); i++) {
            for (int j = chunkPos.getMinBlockPosX(); j <= chunkPos.getMaxBlockPosX(); j++) {
                if (m_55733978(f_70507709.getX(), f_70507709.getZ(), j, i) <= 16) {
                    mutable.set(j, f_70507709.getY(), i);
                    if (mutable.equals(f_70507709)) {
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


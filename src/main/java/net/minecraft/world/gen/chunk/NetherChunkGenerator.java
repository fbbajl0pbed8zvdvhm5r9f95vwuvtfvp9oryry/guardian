package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_8737174;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.chunk.settings.NetherGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class NetherChunkGenerator extends C_8737174<NetherGeneratorSettings> {
    private final double[] f_3481635 = this.m_7212722();

    public NetherChunkGenerator(World world, BiomeSource biomeSource, NetherGeneratorSettings netherGeneratorSettings) {
        super(world, biomeSource, 4, 8, 128, netherGeneratorSettings, false);
    }

    @Override
    protected void m_6318238(ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 256; k++) {
                    mutable.set(i, k, j);
                    if (bitSet.get(i | j << 4 | k << 8)) {
                        chunkAccess.setBlockState(mutable, this.f_7860996, false);
                    } else if (k < this.world.getSeaLevel() / 2 + 1) {
                        chunkAccess.setBlockState(mutable, this.f_2634872, false);
                    }
                }
            }
        }
    }

    @Override
    protected void m_0245893(double[] ds, int i, int j, int k) {
        double d = 684.412;
        double e = 2053.236;
        double f = 8.555150000000001;
        double g = 34.2206;
        int l = -10;
        int m = 3;
        this.m_9321027(ds, i, j, k, 684.412, 2053.236, 8.555150000000001, 34.2206, 3, -10);
    }

    @Override
    protected double[] m_8210015(int i, int j) {
        return new double[]{0.0, 0.0};
    }

    @Override
    protected double m_7755795(double d, double e, int i) {
        return this.f_3481635[i];
    }

    private double[] m_7212722() {
        double[] ds = new double[this.m_6373832()];

        for (int i = 0; i < this.m_6373832(); i++) {
            ds[i] = Math.cos(i * Math.PI * 6.0 / this.m_6373832()) * 2.0;
            double d = i;
            if (i > this.m_6373832() / 2) {
                d = this.m_6373832() - 1 - i;
            }

            if (d < 4.0) {
                d = 4.0 - d;
                ds[i] -= d * d * d * 10.0;
            }
        }

        return ds;
    }

    @Override
    public List<Biome.SpawnEntry> m_6970926(MobCategory mobCategory, BlockPos blockPos) {
        if (mobCategory == MobCategory.MONSTER) {
            if (Feature.FORTRESS.isValid(this.world, blockPos)) {
                return Feature.FORTRESS.getSpawnEntries();
            }

            if (Feature.FORTRESS.isInsideBounds(this.world, blockPos) && this.world.getBlockState(blockPos.down()).getBlock() == Blocks.NETHER_BRICKS) {
                return Feature.FORTRESS.getSpawnEntries();
            }
        }

        return super.m_6970926(mobCategory, blockPos);
    }

    @Override
    public int m_8170306() {
        return this.world.getSeaLevel() + 1;
    }

    @Override
    public int m_2127799() {
        return 128;
    }

    @Override
    public int m_6907383(WorldView worldView) {
        return 32;
    }
}


package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import net.minecraft.unmapped.C_8737174;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.chunk.settings.TheEndGeneratorSettings;

public class TheEndChunkGenerator extends C_8737174<TheEndGeneratorSettings> {
    private final BlockPos spawnPoint;

    public TheEndChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, TheEndGeneratorSettings theEndGeneratorSettings) {
        super(worldAccess, biomeSource, 8, 4, 128, theEndGeneratorSettings, true);
        this.spawnPoint = theEndGeneratorSettings.getSpawnPoint();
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
                    }
                }
            }
        }
    }

    @Override
    protected void m_0245893(double[] ds, int i, int j, int k) {
        double d = 1368.824;
        double e = 684.412;
        double f = 17.110300000000002;
        double g = 4.277575000000001;
        int l = 64;
        int m = -3000;
        this.m_9321027(ds, i, j, k, 1368.824, 684.412, 17.110300000000002, 4.277575000000001, 64, -3000);
    }

    @Override
    protected double[] m_8210015(int i, int j) {
        return new double[]{this.biomeSource.getHeight(i, j), 0.0};
    }

    @Override
    protected double m_7755795(double d, double e, int i) {
        return 8.0 - d;
    }

    @Override
    protected double m_5701211() {
        return (int)super.m_5701211() / 2;
    }

    @Override
    protected double m_9377039() {
        return 8.0;
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
    }

    @Override
    public int m_8170306() {
        return 50;
    }

    @Override
    public int m_6907383(WorldView worldView) {
        return 0;
    }
}


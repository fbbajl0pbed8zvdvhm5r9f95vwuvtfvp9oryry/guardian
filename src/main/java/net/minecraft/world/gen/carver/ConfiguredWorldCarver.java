package net.minecraft.world.gen.carver;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.unmapped.C_94348168;
import net.minecraft.world.chunk.ChunkAccess;

public class ConfiguredWorldCarver<WC extends C_94348168> {
    public final AbstractWorldCarver<WC> carver;
    public final WC config;

    public ConfiguredWorldCarver(AbstractWorldCarver<WC> abstractWorldCarver, WC c_94348168) {
        this.carver = abstractWorldCarver;
        this.config = c_94348168;
    }

    public boolean m_90392728(Random random, int i, int j) {
        return this.carver.m_01875942(random, i, j, this.config);
    }

    public boolean m_19206700(ChunkAccess chunkAccess, Random random, int i, int j, int k, int l, int m, BitSet bitSet) {
        return this.carver.m_54961021(chunkAccess, random, i, j, k, l, m, bitSet, this.config);
    }
}


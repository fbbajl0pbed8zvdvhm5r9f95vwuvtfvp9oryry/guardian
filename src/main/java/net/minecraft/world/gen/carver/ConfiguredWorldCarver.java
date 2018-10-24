package net.minecraft.world.gen.carver;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.unmapped.C_9291716;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class ConfiguredWorldCarver<WC extends C_9291716> {
    public final AbstractWorldCarver<WC> carver;
    public final WC config;

    public ConfiguredWorldCarver(AbstractWorldCarver<WC> abstractWorldCarver, WC c_9291716) {
        this.carver = abstractWorldCarver;
        this.config = c_9291716;
    }

    public boolean m_7393265(BlockView blockView, Random random, int i, int j) {
        return this.carver.m_5339150(blockView, random, i, j, this.config);
    }

    public boolean m_6117100(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet) {
        return this.carver.m_9952818(worldAccess, random, i, j, k, l, bitSet, this.config);
    }
}


package net.minecraft.world.gen.carver;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.unmapped.C_94348168;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class ConfiguredWorldCarver<WC extends C_94348168> {
    public final AbstractWorldCarver<WC> carver;
    public final WC config;

    public ConfiguredWorldCarver(AbstractWorldCarver<WC> abstractWorldCarver, WC c_94348168) {
        this.carver = abstractWorldCarver;
        this.config = c_94348168;
    }

    public boolean m_90392728(BlockView blockView, Random random, int i, int j) {
        return this.carver.m_01875942(blockView, random, i, j, this.config);
    }

    public boolean m_19206700(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet) {
        return this.carver.m_54961021(worldAccess, random, i, j, k, l, bitSet, this.config);
    }
}


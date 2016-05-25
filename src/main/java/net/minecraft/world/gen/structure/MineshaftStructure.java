package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MesaBiome;

public class MineshaftStructure extends StructureFeature {
    private double spawnChance = 0.004;

    public MineshaftStructure() {
    }

    @Override
    public String getName() {
        return "Mineshaft";
    }

    public MineshaftStructure(Map<String, String> map) {
        for (Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("chance")) {
                this.spawnChance = MathHelper.parseDouble(entry.getValue(), this.spawnChance);
            }
        }
    }

    @Override
    protected boolean isFeatureChunk(int i, int j) {
        return this.random.nextDouble() < this.spawnChance && this.random.nextInt(80) < Math.max(Math.abs(i), Math.abs(j));
    }

    @Override
    protected StructureStart createStructure(int i, int j) {
        Biome biome = this.world.getBiome(new BlockPos((i << 4) + 8, 64, (j << 4) + 8));
        MineshaftStructure.Variant variant = biome instanceof MesaBiome ? MineshaftStructure.Variant.MESA : MineshaftStructure.Variant.NORMAL;
        return new MineshaftStart(this.world, this.random, i, j, variant);
    }

    public enum Variant {
        NORMAL,
        MESA;

        public static MineshaftStructure.Variant byIndex(int i) {
            return i >= 0 && i < values().length ? values()[i] : NORMAL;
        }
    }
}


package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.math.MathHelper;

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
        return new MineshaftStart(this.world, this.random, i, j);
    }
}


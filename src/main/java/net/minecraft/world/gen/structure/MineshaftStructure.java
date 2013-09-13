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

    public MineshaftStructure(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("chance")) {
                this.spawnChance = MathHelper.parseDouble((String)var3.getValue(), this.spawnChance);
            }
        }
    }

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        return this.random.nextDouble() < this.spawnChance && this.random.nextInt(80) < Math.max(Math.abs(var1), Math.abs(var2));
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        return new MineshaftStart(this.world, this.random, var1, var2);
    }
}


package net.minecraft.structure;

import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.MineshaftGeneratorConfig;

public class MineshaftStructure extends StructureFeature {
    private double chance = 0.004;

    public MineshaftStructure() {
    }

    @Override
    public String getName() {
        return "Mineshaft";
    }

    public MineshaftStructure(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            if (((String)var3.getKey()).equals("chance")) {
                this.chance = MathHelper.parseDouble((String)var3.getValue(), this.chance);
            }
        }
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
        return this.random.nextDouble() < this.chance && this.random.nextInt(80) < Math.max(Math.abs(var1), Math.abs(var2));
    }

    @Override
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        return new MineshaftGeneratorConfig(this.world, this.random, var1, var2);
    }
}


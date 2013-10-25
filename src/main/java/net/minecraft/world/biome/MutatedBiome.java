package net.minecraft.world.biome;

import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.FoliageFeature;

public class MutatedBiome extends Biome {
    protected Biome original;

    public MutatedBiome(int var1, Biome var2) {
        super(var1);
        this.original = var2;
        this.seedModifier(var2.field_4661, true);
        this.name = var2.name + " M";
        this.field_7204 = var2.field_7204;
        this.field_7206 = var2.field_7206;
        this.field_4619 = var2.field_4619;
        this.depth = var2.depth;
        this.variationModifier = var2.variationModifier;
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.waterColor = var2.waterColor;
        this.mutated = var2.mutated;
        this.field_4635 = var2.field_4635;
        this.passiveEntries = new ArrayList(var2.passiveEntries);
        this.monsterEntries = new ArrayList(var2.monsterEntries);
        this.flyingEntries = new ArrayList(var2.flyingEntries);
        this.waterEntries = new ArrayList(var2.waterEntries);
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.depth = var2.depth + 0.1F;
        this.variationModifier = var2.variationModifier + 0.2F;
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        this.original.biomeDecorator.method_3848(var1, var2, this, var3, var4);
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        this.original.method_6420(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public float getMaxSpawnLimit() {
        return this.original.getMaxSpawnLimit();
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return this.original.method_3822(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6427(int var1, int var2, int var3) {
        return this.original.method_6427(var1, var2, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6425(int var1, int var2, int var3) {
        return this.original.method_6425(var1, var2, var2);
    }

    @Override
    public Class asClass() {
        return this.original.asClass();
    }

    @Override
    public boolean method_6421(Biome var1) {
        return this.original.method_6421(var1);
    }

    @Override
    public class_1743 method_6432() {
        return this.original.method_6432();
    }
}


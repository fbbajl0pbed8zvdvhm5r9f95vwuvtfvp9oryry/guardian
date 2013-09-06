package net.minecraft.world.biome;

import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class MutatedBiome extends Biome {
    protected Biome original;

    public MutatedBiome(int var1, Biome var2) {
        super(var1);
        this.original = var2;
        this.setColor(var2.biomeColor, true);
        this.name = var2.name + " M";
        this.surfaceBlock = var2.surfaceBlock;
        this.subsurfaceBlock = var2.subsurfaceBlock;
        this.mutatedColor = var2.mutatedColor;
        this.baseHeight = var2.baseHeight;
        this.heightVariation = var2.heightVariation;
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.waterFogColor = var2.waterFogColor;
        this.snowy = var2.snowy;
        this.rainy = var2.rainy;
        this.passiveEntries = new ArrayList(var2.passiveEntries);
        this.monsterEntries = new ArrayList(var2.monsterEntries);
        this.ambientEntries = new ArrayList(var2.ambientEntries);
        this.waterEntries = new ArrayList(var2.waterEntries);
        this.temperature = var2.temperature;
        this.downfall = var2.downfall;
        this.baseHeight = var2.baseHeight + 0.1F;
        this.heightVariation = var2.heightVariation + 0.2F;
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        this.original.decorator.decorate(var1, var2, this, var3, var4);
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        this.original.prepareAndBuildSurfaces(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public float getAnimalSpawnChance() {
        return this.original.getAnimalSpawnChance();
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return this.original.pickTree(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(int var1, int var2, int var3) {
        return this.original.getFoliageColor(var1, var2, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(int var1, int var2, int var3) {
        return this.original.getGrassColor(var1, var2, var2);
    }

    @Override
    public Class getType() {
        return this.original.getType();
    }

    @Override
    public boolean is(Biome var1) {
        return this.original.is(var1);
    }

    @Override
    public Biome__TemperatureCategory getTemperatureCategory() {
        return this.original.getTemperatureCategory();
    }
}


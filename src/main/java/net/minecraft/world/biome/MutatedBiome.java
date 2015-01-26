package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class MutatedBiome extends Biome {
    protected Biome original;

    public MutatedBiome(int i, Biome biome) {
        super(i);
        this.original = biome;
        this.setColor(biome.biomeColor, true);
        this.name = biome.name + " M";
        this.surfaceBlock = biome.surfaceBlock;
        this.subsurfaceBlock = biome.subsurfaceBlock;
        this.mutatedColor = biome.mutatedColor;
        this.baseHeight = biome.baseHeight;
        this.heightVariation = biome.heightVariation;
        this.temperature = biome.temperature;
        this.downfall = biome.downfall;
        this.waterFogColor = biome.waterFogColor;
        this.snowy = biome.snowy;
        this.rainy = biome.rainy;
        this.passiveEntries = Lists.newArrayList(biome.passiveEntries);
        this.monsterEntries = Lists.newArrayList(biome.monsterEntries);
        this.ambientEntries = Lists.newArrayList(biome.ambientEntries);
        this.waterEntries = Lists.newArrayList(biome.waterEntries);
        this.temperature = biome.temperature;
        this.downfall = biome.downfall;
        this.baseHeight = biome.baseHeight + 0.1F;
        this.heightVariation = biome.heightVariation + 0.2F;
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        this.original.decorator.decorate(world, random, this, blockPos);
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        this.original.prepareAndBuildSurfaces(world, random, blockStateStorage, i, j, d);
    }

    @Override
    public float getAnimalSpawnChance() {
        return this.original.getAnimalSpawnChance();
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return this.original.pickTree(random);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos blockPos) {
        return this.original.getFoliageColor(blockPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        return this.original.getGrassColor(blockPos);
    }

    @Override
    public Class<? extends Biome> getType() {
        return this.original.getType();
    }

    @Override
    public boolean is(Biome biome) {
        return this.original.is(biome);
    }

    @Override
    public Biome.TemperatureCategory getTemperatureCategory() {
        return this.original.getTemperatureCategory();
    }
}


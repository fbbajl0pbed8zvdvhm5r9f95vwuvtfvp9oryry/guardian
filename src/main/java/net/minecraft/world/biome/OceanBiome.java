package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;

public class OceanBiome extends Biome {
    public OceanBiome(Biome.Settings settings) {
        super(settings);
        this.passiveEntries.clear();
    }

    @Override
    public Biome.TemperatureCategory getTemperatureCategory() {
        return Biome.TemperatureCategory.OCEAN;
    }

    @Override
    public void prepareAndBuildSurfaces(World world, Random random, BlockStateStorage blockStateStorage, int i, int j, double d) {
        super.prepareAndBuildSurfaces(world, random, blockStateStorage, i, j, d);
    }
}


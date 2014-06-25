package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;

public class OceanBiome extends Biome {
    public OceanBiome(int var1) {
        super(var1);
        this.passiveEntries.clear();
    }

    @Override
    public Biome__TemperatureCategory getTemperatureCategory() {
        return Biome__TemperatureCategory.OCEAN;
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, BlockStateStorage var3, int var4, int var5, double var6) {
        super.prepareAndBuildSurfaces(var1, var2, var3, var4, var5, var6);
    }
}


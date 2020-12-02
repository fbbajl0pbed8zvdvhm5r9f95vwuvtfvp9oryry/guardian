package net.minecraft;

import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BuiltinBiomes;
import net.minecraft.world.biome.source.BiomeArray;

class class_2812$class_5706 extends BiomeArray {
    private static final Biome[] field_28128 = new Biome[0];

    public class_2812$class_5706(World world) {
        super(world.getRegistryManager().get(Registry.BIOME_KEY), world, field_28128);
    }

    @Override
    public int[] toIntArray() {
        throw new UnsupportedOperationException("Can not write biomes of an empty chunk");
    }

    @Override
    public Biome getBiomeForNoiseGen(int biomeX, int biomeY, int biomeZ) {
        return BuiltinBiomes.PLAINS;
    }
}


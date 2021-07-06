package net.minecraft.world.level.newbiome.layer;

import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.biome.Biomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.area.LazyArea;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Layer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LazyArea area;

    public Layer(AreaFactory<LazyArea> area) {
        this.area = area.make();
    }

    public Biome get(Registry<Biome> biomeRegistry, int x, int z) {
        int i = this.area.get(x, z);
        ResourceKey<Biome> resourceKey = Biomes.byId(i);
        if (resourceKey == null) {
            throw new IllegalStateException("Unknown biome id emitted by layers: " + i);
        } else {
            Biome biome = biomeRegistry.get(resourceKey);
            if (biome == null) {
                Util.logAndPauseIfInIde("Unknown biome id: " + i);
                return biomeRegistry.get(Biomes.byId(0));
            } else {
                return biome;
            }
        }
    }
}


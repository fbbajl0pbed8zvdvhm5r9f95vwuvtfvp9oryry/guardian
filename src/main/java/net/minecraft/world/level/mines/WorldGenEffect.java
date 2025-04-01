package net.minecraft.world.level.mines;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

@FunctionalInterface
public interface WorldGenEffect extends WorldEffectComponent {
    void modifyWorld(WorldGenBuilder worldGenBuilder);

    record AddBiome(List<ResourceKey<Biome>> biomes) implements WorldGenEffect {
        @SafeVarargs
        public AddBiome(ResourceKey<Biome>... resourceKeys) {
            this(List.of(resourceKeys));
        }

        @Override
        public void modifyWorld(WorldGenBuilder worldGenBuilder) {
            this.biomes.forEach(worldGenBuilder::addBiome);
        }
    }
}


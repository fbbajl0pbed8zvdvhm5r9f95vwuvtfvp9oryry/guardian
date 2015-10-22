package net.minecraft.world.biome;

import net.minecraft.world.gen.feature.decorator.VoidPlatformDecorator;

public class VoidBiome extends Biome {
    public VoidBiome(int i) {
        super(i);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.ambientEntries.clear();
        this.decorator = new VoidPlatformDecorator();
    }

    @Override
    public boolean isValidSpawnBiome() {
        return true;
    }
}


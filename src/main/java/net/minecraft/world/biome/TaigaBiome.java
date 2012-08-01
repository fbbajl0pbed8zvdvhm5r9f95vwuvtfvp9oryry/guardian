package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PineTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class TaigaBiome extends Biome {
    public TaigaBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new SpawnEntry(WolfEntity.class, 8, 4, 4));
        this.biomeDecorator.treesPerChunk = 10;
        this.biomeDecorator.grassPerChunk = 1;
    }

    @Override
    public Feature method_3822(Random var1) {
        return var1.nextInt(3) == 0 ? new PineTreeFeature() : new SpruceTreeFeature(false);
    }
}


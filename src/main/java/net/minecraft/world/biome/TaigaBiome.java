package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.PineTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class TaigaBiome extends Biome {
    public TaigaBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new Biome__SpawnEntry(WolfEntity.class, 8, 4, 4));
        this.decorator.treeAttempts = 10;
        this.decorator.grassAttempts = 1;
    }

    @Override
    public Feature pickTree(Random var1) {
        return var1.nextInt(3) == 0 ? new PineTreeFeature() : new SpruceTreeFeature(false);
    }
}


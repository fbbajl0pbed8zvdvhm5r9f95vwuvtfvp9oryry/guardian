package net.minecraft.world.biome;

import net.minecraft.entity.EntityType;
import net.minecraft.world.gen.feature.decorator.NoneDecorator;

public class HellBiome extends Biome {
    public HellBiome(Biome.Settings settings) {
        super(settings);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.ambientEntries.clear();
        this.monsterEntries.add(new Biome.SpawnEntry(EntityType.GHAST, 50, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EntityType.ZOMBIE_PIGMAN, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EntityType.MAGMA_CUBE, 2, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EntityType.ENDERMAN, 1, 4, 4));
        this.decorator = new NoneDecorator();
    }
}


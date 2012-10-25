package net.minecraft.world.biome;

import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;

public class NetherBiome extends Biome {
    public NetherBiome(int var1) {
        super(var1);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.flyingEntries.clear();
        this.monsterEntries.add(new SpawnEntry(GhastEntity.class, 50, 4, 4));
        this.monsterEntries.add(new SpawnEntry(ZombiePigmanEntity.class, 100, 4, 4));
        this.monsterEntries.add(new SpawnEntry(MagmaCubeEntity.class, 1, 4, 4));
    }
}


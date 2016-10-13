package net.minecraft.world.biome;

import java.util.Iterator;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.WitherSkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.world.gen.feature.decorator.NoneDecorator;

public class HellBiome extends Biome {
    public HellBiome(Biome.Settings settings) {
        super(settings);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.ambientEntries.clear();
        Iterator<Biome.SpawnEntry> iterator = this.monsterEntries.iterator();

        while (iterator.hasNext()) {
            Biome.SpawnEntry spawnEntry = iterator.next();
            if (spawnEntry.type == SkeletonEntity.class) {
                iterator.remove();
            }
        }

        this.monsterEntries.add(new Biome.SpawnEntry(GhastEntity.class, 50, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(ZombiePigmanEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(MagmaCubeEntity.class, 2, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EndermanEntity.class, 1, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(WitherSkeletonEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(SkeletonEntity.class, 100, 1, 1));
        this.decorator = new NoneDecorator();
    }
}


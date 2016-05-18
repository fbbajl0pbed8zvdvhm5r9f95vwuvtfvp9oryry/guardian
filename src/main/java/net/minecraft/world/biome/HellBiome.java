package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.decorator.NoneDecorator;

public class HellBiome extends Biome {
    public HellBiome(Biome.Settings settings) {
        super(settings);
        this.monsterEntries.clear();
        this.passiveEntries.clear();
        this.waterEntries.clear();
        this.ambientEntries.clear();
        this.monsterEntries.add(new Biome.SpawnEntry(GhastEntity.class, 50, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(ZombiePigmanEntity.class, 100, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(MagmaCubeEntity.class, 2, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(EndermanEntity.class, 1, 4, 4));
        this.decorator = new NoneDecorator();
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
    }
}


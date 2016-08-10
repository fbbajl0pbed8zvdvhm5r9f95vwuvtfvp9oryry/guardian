package net.minecraft.world.biome;

import java.util.Iterator;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.IcePatchFeature;
import net.minecraft.world.gen.feature.IceSpikeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class IceBiome extends Biome {
    private final boolean spikes;
    private final IceSpikeFeature iceSpike = new IceSpikeFeature();
    private final IcePatchFeature icePatch = new IcePatchFeature(4);

    public IceBiome(boolean bl, Biome.Settings settings) {
        super(settings);
        this.spikes = bl;
        if (bl) {
            this.surfaceBlock = Blocks.SNOW.defaultState();
        }

        this.passiveEntries.clear();
        this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 10, 2, 3));
        this.passiveEntries.add(new Biome.SpawnEntry(PolarBearEntity.class, 1, 1, 2));
        Iterator<Biome.SpawnEntry> iterator = this.monsterEntries.iterator();

        while (iterator.hasNext()) {
            Biome.SpawnEntry spawnEntry = iterator.next();
            if (spawnEntry.type == SkeletonEntity.class) {
                iterator.remove();
            }
        }

        this.monsterEntries.add(new Biome.SpawnEntry(SkeletonEntity.class, 25, 4, 4));
        this.monsterEntries.add(new Biome.SpawnEntry(StrayEntity.class, 100, 4, 4));
    }

    @Override
    public float getAnimalSpawnChance() {
        return 0.07F;
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        if (this.spikes) {
            for (int i = 0; i < 3; i++) {
                int j = random.nextInt(16) + 8;
                int k = random.nextInt(16) + 8;
                this.iceSpike.place(world, random, world.getHeight(blockPos.add(j, 0, k)));
            }

            for (int l = 0; l < 2; l++) {
                int m = random.nextInt(16) + 8;
                int n = random.nextInt(16) + 8;
                this.icePatch.place(world, random, world.getHeight(blockPos.add(m, 0, n)));
            }
        }

        super.decorate(world, random, blockPos);
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return new SpruceTreeFeature(false);
    }
}


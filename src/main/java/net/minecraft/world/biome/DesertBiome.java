package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.DesertWellFeature;
import net.minecraft.world.gen.feature.FossilFeature;

public class DesertBiome extends Biome {
    public DesertBiome(Biome.Settings settings) {
        super(settings);
        this.passiveEntries.clear();
        this.surfaceBlock = Blocks.SAND.defaultState();
        this.subsurfaceBlock = Blocks.SAND.defaultState();
        this.decorator.treeAttempts = -999;
        this.decorator.deadBushAttempts = 2;
        this.decorator.sugarcaneAttempts = 50;
        this.decorator.cactusAttempts = 10;
        this.passiveEntries.clear();
        this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 4, 2, 3));
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        super.decorate(world, random, blockPos);
        if (random.nextInt(1000) == 0) {
            int i = random.nextInt(16) + 8;
            int j = random.nextInt(16) + 8;
            BlockPos blockPos2 = world.getHeight(blockPos.add(i, 0, j)).up();
            new DesertWellFeature().place(world, random, blockPos2);
        }

        if (random.nextInt(64) == 0) {
            new FossilFeature().place(world, random, blockPos);
        }
    }
}


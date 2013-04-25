package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BushFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantTreeFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.VineFeature;

public class JungleBiome extends Biome {
    public JungleBiome(int var1) {
        super(var1);
        this.decorator.treeAttempts = 50;
        this.decorator.grassAttempts = 25;
        this.decorator.flowerAttempts = 4;
        this.monsterEntries.add(new Biome__SpawnEntry(OcelotEntity.class, 2, 1, 1));
        this.passiveEntries.add(new Biome__SpawnEntry(ChickenEntity.class, 10, 4, 4));
    }

    @Override
    public Feature pickTree(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.largeTree;
        } else if (var1.nextInt(2) == 0) {
            return new BushFeature(3, 0);
        } else {
            return var1.nextInt(3) == 0 ? new GiantTreeFeature(false, 10 + var1.nextInt(20), 3, 3) : new TreeFeature(false, 4 + var1.nextInt(7), 3, 3, true);
        }
    }

    @Override
    public Feature pickPlant(Random var1) {
        return var1.nextInt(4) == 0 ? new TallPlantFeature(Block.TALLGRASS.id, 2) : new TallPlantFeature(Block.TALLGRASS.id, 1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        VineFeature var5 = new VineFeature();

        for (int var6 = 0; var6 < 50; var6++) {
            int var7 = var3 + var2.nextInt(16) + 8;
            byte var8 = 64;
            int var9 = var4 + var2.nextInt(16) + 8;
            var5.place(var1, var2, var7, var8, var9);
        }
    }
}


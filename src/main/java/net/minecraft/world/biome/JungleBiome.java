package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BushFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.MelonPatchFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.feature.VineFeature;

public class JungleBiome extends Biome {
    private boolean edge;

    public JungleBiome(int var1, boolean var2) {
        super(var1);
        this.edge = var2;
        if (var2) {
            this.decorator.treeAttempts = 2;
        } else {
            this.decorator.treeAttempts = 50;
        }

        this.decorator.grassAttempts = 25;
        this.decorator.flowerAttempts = 4;
        if (!var2) {
            this.monsterEntries.add(new Biome__SpawnEntry(OcelotEntity.class, 2, 1, 1));
        }

        this.passiveEntries.add(new Biome__SpawnEntry(ChickenEntity.class, 10, 4, 4));
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.largeTree;
        } else if (var1.nextInt(2) == 0) {
            return new BushFeature(3, 0);
        } else {
            return !this.edge && var1.nextInt(3) == 0
                ? new GiantJungleTreeFeature(false, 10, 20, 3, 3)
                : new TreeFeature(false, 4 + var1.nextInt(7), 3, 3, true);
        }
    }

    @Override
    public Feature pickPlant(Random var1) {
        return var1.nextInt(4) == 0 ? new TallPlantFeature(Blocks.TALLGRASS, 2) : new TallPlantFeature(Blocks.TALLGRASS, 1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        int var5 = var3 + var2.nextInt(16) + 8;
        int var6 = var4 + var2.nextInt(16) + 8;
        int var7 = var2.nextInt(var1.getHeight(var5, var6) * 2);
        new MelonPatchFeature().place(var1, var2, var5, var7, var6);
        VineFeature var10 = new VineFeature();

        for (int var11 = 0; var11 < 50; var11++) {
            var7 = var3 + var2.nextInt(16) + 8;
            short var8 = 128;
            int var9 = var4 + var2.nextInt(16) + 8;
            var10.place(var1, var2, var7, var8, var9);
        }
    }
}


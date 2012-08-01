package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractGiantTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.JungleBushFeature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.TallGrassFeature;
import net.minecraft.world.gen.feature.VineFeature;

public class JungleBiome extends Biome {
    public JungleBiome(int var1) {
        super(var1);
        this.biomeDecorator.treesPerChunk = 50;
        this.biomeDecorator.grassPerChunk = 25;
        this.biomeDecorator.flowersPerChunk = 4;
        this.monsterEntries.add(new SpawnEntry(OcelotEntity.class, 2, 1, 1));
        this.passiveEntries.add(new SpawnEntry(ChickenEntity.class, 10, 4, 4));
    }

    @Override
    public Feature method_3822(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.field_4631;
        } else if (var1.nextInt(2) == 0) {
            return new JungleBushFeature(3, 0);
        } else {
            return var1.nextInt(3) == 0
                ? new AbstractGiantTreeFeature(false, 10 + var1.nextInt(20), 3, 3)
                : new JungleTreeFeature(false, 4 + var1.nextInt(7), 3, 3, true);
        }
    }

    @Override
    public Feature method_3828(Random var1) {
        return var1.nextInt(4) == 0 ? new TallGrassFeature(Block.TALLGRASS.id, 2) : new TallGrassFeature(Block.TALLGRASS.id, 1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        VineFeature var5 = new VineFeature();

        for (int var6 = 0; var6 < 50; var6++) {
            int var7 = var3 + var2.nextInt(16) + 8;
            byte var8 = 64;
            int var9 = var4 + var2.nextInt(16) + 8;
            var5.method_4028(var1, var2, var7, var8, var9);
        }
    }
}


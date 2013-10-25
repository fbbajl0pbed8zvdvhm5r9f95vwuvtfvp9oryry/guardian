package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.GiantJungleTreeFeature;
import net.minecraft.world.gen.feature.JungleBushFeature;
import net.minecraft.world.gen.feature.JungleTreeFeature;
import net.minecraft.world.gen.feature.MelonFeature;
import net.minecraft.world.gen.feature.TallGrassFeature;
import net.minecraft.world.gen.feature.VineFeature;

public class JungleBiome extends Biome {
    private boolean field_7243;

    public JungleBiome(int var1, boolean var2) {
        super(var1);
        this.field_7243 = var2;
        if (var2) {
            this.biomeDecorator.treesPerChunk = 2;
        } else {
            this.biomeDecorator.treesPerChunk = 50;
        }

        this.biomeDecorator.grassPerChunk = 25;
        this.biomeDecorator.flowersPerChunk = 4;
        if (!var2) {
            this.monsterEntries.add(new SpawnEntry(OcelotEntity.class, 2, 1, 1));
        }

        this.passiveEntries.add(new SpawnEntry(ChickenEntity.class, 10, 4, 4));
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        if (var1.nextInt(10) == 0) {
            return this.field_4631;
        } else if (var1.nextInt(2) == 0) {
            return new JungleBushFeature(3, 0);
        } else {
            return !this.field_7243 && var1.nextInt(3) == 0
                ? new GiantJungleTreeFeature(false, 10, 20, 3, 3)
                : new JungleTreeFeature(false, 4 + var1.nextInt(7), 3, 3, true);
        }
    }

    @Override
    public Feature method_3828(Random var1) {
        return var1.nextInt(4) == 0 ? new TallGrassFeature(Blocks.TALLGRASS, 2) : new TallGrassFeature(Blocks.TALLGRASS, 1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        int var5 = var3 + var2.nextInt(16) + 8;
        int var6 = var4 + var2.nextInt(16) + 8;
        int var7 = var2.nextInt(var1.getHighestBlockY(var5, var6) * 2);
        new MelonFeature().method_4028(var1, var2, var5, var7, var6);
        VineFeature var10 = new VineFeature();

        for (int var11 = 0; var11 < 50; var11++) {
            var7 = var3 + var2.nextInt(16) + 8;
            short var8 = 128;
            int var9 = var4 + var2.nextInt(16) + 8;
            var10.method_4028(var1, var2, var7, var8, var9);
        }
    }
}


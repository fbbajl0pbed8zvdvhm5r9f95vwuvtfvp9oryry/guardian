package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2202;
import net.minecraft.class_2220;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.util.math.BlockPos;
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
            return new JungleBushFeature(class_2202.JUNGLE.method_8842(), class_2202.OAK.method_8842());
        } else {
            return !this.field_7243 && var1.nextInt(3) == 0
                ? new GiantJungleTreeFeature(false, 10, 20, class_2202.JUNGLE.method_8842(), class_2202.JUNGLE.method_8842())
                : new JungleTreeFeature(false, 4 + var1.nextInt(7), class_2202.JUNGLE.method_8842(), class_2202.JUNGLE.method_8842(), true);
        }
    }

    @Override
    public Feature method_3828(Random var1) {
        return var1.nextInt(4) == 0 ? new TallGrassFeature(class_2220.FERN) : new TallGrassFeature(class_2220.GRASS);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
        int var4 = var2.nextInt(16) + 8;
        int var5 = var2.nextInt(16) + 8;
        int var6 = var2.nextInt(var1.getHighestBlock(var3.add(var4, 0, var5)).getY() * 2);
        new MelonFeature().generate(var1, var2, var3.add(var4, var6, var5));
        VineFeature var9 = new VineFeature();

        for (int var10 = 0; var10 < 50; var10++) {
            var6 = var2.nextInt(16) + 8;
            short var7 = 128;
            int var8 = var2.nextInt(16) + 8;
            var9.generate(var1, var2, var3.add(var6, 128, var8));
        }
    }
}


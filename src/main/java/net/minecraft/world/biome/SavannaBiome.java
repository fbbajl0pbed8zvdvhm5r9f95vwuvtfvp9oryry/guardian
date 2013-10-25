package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;
import net.minecraft.world.gen.feature.FoliageFeature;

public class SavannaBiome extends Biome {
    private static final AcaciaTreeFeature field_7253 = new AcaciaTreeFeature(false);

    protected SavannaBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new SpawnEntry(HorseBaseEntity.class, 1, 2, 6));
        this.biomeDecorator.treesPerChunk = 1;
        this.biomeDecorator.flowersPerChunk = 4;
        this.biomeDecorator.grassPerChunk = 20;
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return var1.nextInt(5) > 0 ? field_7253 : this.JUNGLE_TREE_FEATURE;
    }

    @Override
    protected Biome getMutatedVariant() {
        ShatteredSavannaBiome var1 = new ShatteredSavannaBiome(this.id + 128, this);
        var1.temperature = (this.temperature + 1.0F) * 0.5F;
        var1.depth = this.depth * 0.5F + 0.3F;
        var1.variationModifier = this.variationModifier * 0.5F + 1.2F;
        return var1;
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        DOUBLE_PLANT_FEATURE.method_6550(2);

        for (int var5 = 0; var5 < 7; var5++) {
            int var6 = var3 + var2.nextInt(16) + 8;
            int var7 = var4 + var2.nextInt(16) + 8;
            int var8 = var2.nextInt(var1.getHighestBlockY(var6, var7) + 32);
            DOUBLE_PLANT_FEATURE.method_4028(var1, var2, var6, var8, var7);
        }

        super.decorate(var1, var2, var3, var4);
    }
}


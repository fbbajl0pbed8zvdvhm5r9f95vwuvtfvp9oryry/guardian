package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2184;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.util.math.BlockPos;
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
    protected Biome getMutatedVariant(int var1) {
        ShatteredSavannaBiome var2 = new ShatteredSavannaBiome(var1, this);
        var2.temperature = (this.temperature + 1.0F) * 0.5F;
        var2.depth = this.depth * 0.5F + 0.3F;
        var2.variationModifier = this.variationModifier * 0.5F + 1.2F;
        return var2;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        DOUBLE_PLANT_FEATURE.method_9207(class_2184.GRASS);

        for (int var4 = 0; var4 < 7; var4++) {
            int var5 = var2.nextInt(16) + 8;
            int var6 = var2.nextInt(16) + 8;
            int var7 = var2.nextInt(var1.getHighestBlock(var3.add(var5, 0, var6)).getY() + 32);
            DOUBLE_PLANT_FEATURE.generate(var1, var2, var3.add(var5, var7, var6));
        }

        super.decorate(var1, var2, var3);
    }
}


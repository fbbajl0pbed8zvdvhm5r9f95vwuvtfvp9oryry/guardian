package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;

public class SavannaBiome extends Biome {
    private static final AcaciaTreeFeature ACACIA_TREE = new AcaciaTreeFeature(false);

    protected SavannaBiome(int var1) {
        super(var1);
        this.passiveEntries.add(new Biome__SpawnEntry(HorseBaseEntity.class, 1, 2, 6));
        this.decorator.treeAttempts = 1;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 20;
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return var1.nextInt(5) > 0 ? ACACIA_TREE : this.tree;
    }

    @Override
    protected Biome mutate(int var1) {
        SavannaBiome__ShatteredSavannaBiome var2 = new SavannaBiome__ShatteredSavannaBiome(var1, this);
        var2.temperature = (this.temperature + 1.0F) * 0.5F;
        var2.baseHeight = this.baseHeight * 0.5F + 0.3F;
        var2.heightVariation = this.heightVariation * 0.5F + 1.2F;
        return var2;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.GRASS);

        for (int var4 = 0; var4 < 7; var4++) {
            int var5 = var2.nextInt(16) + 8;
            int var6 = var2.nextInt(16) + 8;
            int var7 = var2.nextInt(var1.getHeight(var3.add(var5, 0, var6)).getY() + 32);
            DOUBLE_PLANT.place(var1, var2, var3.add(var5, var7, var6));
        }

        super.decorate(var1, var2, var3);
    }
}


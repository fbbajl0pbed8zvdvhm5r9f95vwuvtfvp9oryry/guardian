package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.AcaciaTreeFeature;

public class SavannaBiome extends Biome {
    private static final AcaciaTreeFeature ACACIA_TREE = new AcaciaTreeFeature(false);

    protected SavannaBiome(Biome.Settings settings) {
        super(settings);
        this.passiveEntries.add(new Biome.SpawnEntry(HorseEntity.class, 1, 2, 6));
        this.passiveEntries.add(new Biome.SpawnEntry(DonkeyEntity.class, 1, 1, 1));
        if (this.getDepth() > 1.1F) {
            this.passiveEntries.add(new Biome.SpawnEntry(LlamaEntity.class, 8, 4, 4));
        }

        this.decorator.treeAttempts = 1;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 20;
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return random.nextInt(5) > 0 ? ACACIA_TREE : TREE;
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.GRASS);

        for (int i = 0; i < 7; i++) {
            int j = random.nextInt(16) + 8;
            int k = random.nextInt(16) + 8;
            int l = random.nextInt(world.getHeight(blockPos.add(j, 0, k)).getY() + 32);
            DOUBLE_PLANT.place(world, random, blockPos.add(j, l, k));
        }

        super.decorate(world, random, blockPos);
    }

    @Override
    public Class<? extends Biome> getType() {
        return SavannaBiome.class;
    }
}


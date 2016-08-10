package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;

public class PlainsBiome extends Biome {
    protected boolean mutated;

    protected PlainsBiome(boolean bl, Biome.Settings settings) {
        super(settings);
        this.mutated = bl;
        this.passiveEntries.add(new Biome.SpawnEntry(HorseEntity.class, 5, 2, 6));
        this.passiveEntries.add(new Biome.SpawnEntry(DonkeyEntity.class, 1, 1, 3));
        this.decorator.treeAttempts = 0;
        this.decorator.extraTreeChance = 0.05F;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 10;
    }

    @Override
    public FlowerBlock.Type getRandomFlower(Random random, BlockPos blockPos) {
        double d = FOLIAGE_NOISE.getValue(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
        if (d < -0.8) {
            int i = random.nextInt(4);
            switch (i) {
                case 0:
                    return FlowerBlock.Type.ORANGE_TULIP;
                case 1:
                    return FlowerBlock.Type.RED_TULIP;
                case 2:
                    return FlowerBlock.Type.PINK_TULIP;
                case 3:
                default:
                    return FlowerBlock.Type.WHITE_TULIP;
            }
        } else if (random.nextInt(3) > 0) {
            int j = random.nextInt(3);
            if (j == 0) {
                return FlowerBlock.Type.POPPY;
            } else {
                return j == 1 ? FlowerBlock.Type.HOUSTONIA : FlowerBlock.Type.OXEY_DAISY;
            }
        } else {
            return FlowerBlock.Type.DANDELION;
        }
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        double d = FOLIAGE_NOISE.getValue((blockPos.getX() + 8) / 200.0, (blockPos.getZ() + 8) / 200.0);
        if (d < -0.8) {
            this.decorator.flowerAttempts = 15;
            this.decorator.grassAttempts = 5;
        } else {
            this.decorator.flowerAttempts = 4;
            this.decorator.grassAttempts = 10;
            DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.GRASS);

            for (int i = 0; i < 7; i++) {
                int j = random.nextInt(16) + 8;
                int k = random.nextInt(16) + 8;
                int l = random.nextInt(world.getHeight(blockPos.add(j, 0, k)).getY() + 32);
                DOUBLE_PLANT.place(world, random, blockPos.add(j, l, k));
            }
        }

        if (this.mutated) {
            DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.SUNFLOWER);

            for (int m = 0; m < 10; m++) {
                int n = random.nextInt(16) + 8;
                int o = random.nextInt(16) + 8;
                int p = random.nextInt(world.getHeight(blockPos.add(n, 0, o)).getY() + 32);
                DOUBLE_PLANT.place(world, random, blockPos.add(n, p, o));
            }
        }

        super.decorate(world, random, blockPos);
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return random.nextInt(3) == 0 ? LARGE_TREE : TREE;
    }
}


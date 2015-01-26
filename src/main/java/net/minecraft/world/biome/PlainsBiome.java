package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlainsBiome extends Biome {
    protected boolean mutated;

    protected PlainsBiome(int i) {
        super(i);
        this.setTemperatureAndDownfall(0.8F, 0.4F);
        this.setHeight(PLAINS_HEIGHT);
        this.passiveEntries.add(new Biome.SpawnEntry(HorseBaseEntity.class, 5, 2, 6));
        this.decorator.treeAttempts = -999;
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
    protected Biome mutate(int i) {
        PlainsBiome plainsBiome = new PlainsBiome(i);
        plainsBiome.setName("Sunflower Plains");
        plainsBiome.mutated = true;
        plainsBiome.setColor(9286496);
        plainsBiome.baseColor = 14273354;
        return plainsBiome;
    }
}


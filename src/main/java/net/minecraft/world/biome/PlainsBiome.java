package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlainsBiome extends Biome {
    protected boolean mutated;

    protected PlainsBiome(int var1) {
        super(var1);
        this.setTemperatureAndDownfall(0.8F, 0.4F);
        this.setHeight(PLAINS_HEIGHT);
        this.passiveEntries.add(new Biome__SpawnEntry(HorseBaseEntity.class, 5, 2, 6));
        this.decorator.treeAttempts = -999;
        this.decorator.flowerAttempts = 4;
        this.decorator.grassAttempts = 10;
    }

    @Override
    public String getRandomFlower(Random var1, BlockPos var2) {
        double var3 = FOLIAGE_NOISE.getValue(var2.getX() / 200.0, var2.getZ() / 200.0);
        if (var3 < -0.8) {
            int var6 = var1.nextInt(4);
            return FlowerBlock.RED_TYPES[4 + var6];
        }

        if (var1.nextInt(3) > 0) {
            int var5 = var1.nextInt(3);
            if (var5 == 0) {
                return FlowerBlock.RED_TYPES[0];
            } else {
                return var5 == 1 ? FlowerBlock.RED_TYPES[3] : FlowerBlock.RED_TYPES[8];
            }
        } else {
            return FlowerBlock.YELLOW_TYPES[0];
        }
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        double var4 = FOLIAGE_NOISE.getValue((var3.getX() + 8) / 200.0, (var3.getZ() + 8) / 200.0);
        if (var4 < -0.8) {
            this.decorator.flowerAttempts = 15;
            this.decorator.grassAttempts = 5;
        } else {
            this.decorator.flowerAttempts = 4;
            this.decorator.grassAttempts = 10;
            DOUBLE_PLANT.setVariant(2);

            for (int var6 = 0; var6 < 7; var6++) {
                int var7 = var2.nextInt(16) + 8;
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(var1.getHeight(var3.add(var7, 0, var8)).getY() + 32);
                DOUBLE_PLANT.place(var1, var2, var3.add(var7, var9, var8));
            }
        }

        if (this.mutated) {
            DOUBLE_PLANT.setVariant(0);

            for (int var10 = 0; var10 < 10; var10++) {
                int var11 = var2.nextInt(16) + 8;
                int var12 = var2.nextInt(16) + 8;
                int var13 = var2.nextInt(var1.getHeight(var3.add(var11, 0, var12)).getY() + 32);
                DOUBLE_PLANT.place(var1, var2, var3.add(var11, var13, var12));
            }
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    protected Biome mutate() {
        PlainsBiome var1 = new PlainsBiome(this.id + 128);
        var1.setName("Sunflower Plains");
        var1.mutated = true;
        var1.setColor(9286496);
        var1.baseColor = 14273354;
        return var1;
    }
}


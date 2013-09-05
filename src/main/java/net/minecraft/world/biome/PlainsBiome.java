package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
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
    public String getRandomFlower(Random var1, int var2, int var3, int var4) {
        double var5 = FOLIAGE_NOISE.getValue(var2 / 200.0, var4 / 200.0);
        if (var5 < -0.8) {
            int var8 = var1.nextInt(4);
            return FlowerBlock.RED_TYPES[4 + var8];
        }

        if (var1.nextInt(3) > 0) {
            int var7 = var1.nextInt(3);
            if (var7 == 0) {
                return FlowerBlock.RED_TYPES[0];
            } else {
                return var7 == 1 ? FlowerBlock.RED_TYPES[3] : FlowerBlock.RED_TYPES[8];
            }
        } else {
            return FlowerBlock.YELLOW_TYPES[0];
        }
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        double var5 = FOLIAGE_NOISE.getValue((var3 + 8) / 200.0, (var4 + 8) / 200.0);
        if (var5 < -0.8) {
            this.decorator.flowerAttempts = 15;
            this.decorator.grassAttempts = 5;
        } else {
            this.decorator.flowerAttempts = 4;
            this.decorator.grassAttempts = 10;
            DOUBLE_PLANT.setVariant(2);

            for (int var7 = 0; var7 < 7; var7++) {
                int var8 = var3 + var2.nextInt(16) + 8;
                int var9 = var4 + var2.nextInt(16) + 8;
                int var10 = var2.nextInt(var1.getHeight(var8, var9) + 32);
                DOUBLE_PLANT.place(var1, var2, var8, var10, var9);
            }
        }

        if (this.mutated) {
            DOUBLE_PLANT.setVariant(0);

            for (int var11 = 0; var11 < 10; var11++) {
                int var12 = var3 + var2.nextInt(16) + 8;
                int var13 = var4 + var2.nextInt(16) + 8;
                int var14 = var2.nextInt(var1.getHeight(var12, var13) + 32);
                DOUBLE_PLANT.place(var1, var2, var12, var14, var13);
            }
        }

        super.decorate(var1, var2, var3, var4);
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


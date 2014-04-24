package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.block.FlowerBlock__Type;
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
    public FlowerBlock__Type getRandomFlower(Random var1, BlockPos var2) {
        double var3 = FOLIAGE_NOISE.getValue(var2.getX() / 200.0, var2.getZ() / 200.0);
        if (var3 < -0.8) {
            int var6 = var1.nextInt(4);
            switch (var6) {
                case 0:
                    return FlowerBlock__Type.ORANGE_TULIP;
                case 1:
                    return FlowerBlock__Type.RED_TULIP;
                case 2:
                    return FlowerBlock__Type.PINK_TULIP;
                case 3:
                default:
                    return FlowerBlock__Type.WHITE_TULIP;
            }
        } else if (var1.nextInt(3) > 0) {
            int var5 = var1.nextInt(3);
            if (var5 == 0) {
                return FlowerBlock__Type.POPPY;
            } else {
                return var5 == 1 ? FlowerBlock__Type.HOUSTONIA : FlowerBlock__Type.OXEY_DAISY;
            }
        } else {
            return FlowerBlock__Type.DANDELION;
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
            DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.GRASS);

            for (int var6 = 0; var6 < 7; var6++) {
                int var7 = var2.nextInt(16) + 8;
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(var1.getHeight(var3.add(var7, 0, var8)).getY() + 32);
                DOUBLE_PLANT.place(var1, var2, var3.add(var7, var9, var8));
            }
        }

        if (this.mutated) {
            DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.SUNFLOWER);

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
    protected Biome mutate(int var1) {
        PlainsBiome var2 = new PlainsBiome(var1);
        var2.setName("Sunflower Plains");
        var2.mutated = true;
        var2.setColor(9286496);
        var2.baseColor = 14273354;
        return var2;
    }
}


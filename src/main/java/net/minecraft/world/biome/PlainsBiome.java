package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2184;
import net.minecraft.class_2185;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PlainsBiome extends Biome {
    protected boolean field_7252;

    protected PlainsBiome(int var1) {
        super(var1);
        this.setTemperatureAndDownfall(0.8F, 0.4F);
        this.method_6422(field_7210);
        this.passiveEntries.add(new SpawnEntry(HorseBaseEntity.class, 5, 2, 6));
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.flowersPerChunk = 4;
        this.biomeDecorator.grassPerChunk = 10;
    }

    @Override
    public class_2185 method_8589(Random var1, BlockPos var2) {
        double var3 = FOLIAGE_NOISE.noise(var2.getX() / 200.0, var2.getZ() / 200.0);
        if (var3 < -0.8) {
            int var6 = var1.nextInt(4);
            switch (var6) {
                case 0:
                    return class_2185.ORANGE_TULIP;
                case 1:
                    return class_2185.RED_TULIP;
                case 2:
                    return class_2185.PINK_TULIP;
                case 3:
                default:
                    return class_2185.WHITE_TULIP;
            }
        } else if (var1.nextInt(3) > 0) {
            int var5 = var1.nextInt(3);
            if (var5 == 0) {
                return class_2185.POPPY;
            } else {
                return var5 == 1 ? class_2185.HOUSTONIA : class_2185.OXEYE_DAISY;
            }
        } else {
            return class_2185.DANDELION;
        }
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        double var4 = FOLIAGE_NOISE.noise((var3.getX() + 8) / 200.0, (var3.getZ() + 8) / 200.0);
        if (var4 < -0.8) {
            this.biomeDecorator.flowersPerChunk = 15;
            this.biomeDecorator.grassPerChunk = 5;
        } else {
            this.biomeDecorator.flowersPerChunk = 4;
            this.biomeDecorator.grassPerChunk = 10;
            DOUBLE_PLANT_FEATURE.method_9207(class_2184.GRASS);

            for (int var6 = 0; var6 < 7; var6++) {
                int var7 = var2.nextInt(16) + 8;
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(var1.getHighestBlock(var3.add(var7, 0, var8)).getY() + 32);
                DOUBLE_PLANT_FEATURE.generate(var1, var2, var3.add(var7, var9, var8));
            }
        }

        if (this.field_7252) {
            DOUBLE_PLANT_FEATURE.method_9207(class_2184.SUNFLOWER);

            for (int var10 = 0; var10 < 10; var10++) {
                int var11 = var2.nextInt(16) + 8;
                int var12 = var2.nextInt(16) + 8;
                int var13 = var2.nextInt(var1.getHighestBlock(var3.add(var11, 0, var12)).getY() + 32);
                DOUBLE_PLANT_FEATURE.generate(var1, var2, var3.add(var11, var13, var12));
            }
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        PlainsBiome var2 = new PlainsBiome(var1);
        var2.setName("Sunflower Plains");
        var2.field_7252 = true;
        var2.setSeedModifier(9286496);
        var2.field_7203 = 14273354;
        return var2;
    }
}


package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.HorseBaseEntity;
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
    public String method_6423(Random var1, int var2, int var3, int var4) {
        double var5 = FOLIAGE_NOISE.noise(var2 / 200.0, var4 / 200.0);
        if (var5 < -0.8) {
            int var8 = var1.nextInt(4);
            return FlowerBlock.field_7457[4 + var8];
        }

        if (var1.nextInt(3) > 0) {
            int var7 = var1.nextInt(3);
            if (var7 == 0) {
                return FlowerBlock.field_7457[0];
            } else {
                return var7 == 1 ? FlowerBlock.field_7457[3] : FlowerBlock.field_7457[8];
            }
        } else {
            return FlowerBlock.field_7458[0];
        }
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        double var5 = FOLIAGE_NOISE.noise((var3 + 8) / 200.0, (var4 + 8) / 200.0);
        if (var5 < -0.8) {
            this.biomeDecorator.flowersPerChunk = 15;
            this.biomeDecorator.grassPerChunk = 5;
        } else {
            this.biomeDecorator.flowersPerChunk = 4;
            this.biomeDecorator.grassPerChunk = 10;
            DOUBLE_PLANT_FEATURE.method_6550(2);

            for (int var7 = 0; var7 < 7; var7++) {
                int var8 = var3 + var2.nextInt(16) + 8;
                int var9 = var4 + var2.nextInt(16) + 8;
                int var10 = var2.nextInt(var1.getHighestBlockY(var8, var9) + 32);
                DOUBLE_PLANT_FEATURE.method_4028(var1, var2, var8, var10, var9);
            }
        }

        if (this.field_7252) {
            DOUBLE_PLANT_FEATURE.method_6550(0);

            for (int var11 = 0; var11 < 10; var11++) {
                int var12 = var3 + var2.nextInt(16) + 8;
                int var13 = var4 + var2.nextInt(16) + 8;
                int var14 = var2.nextInt(var1.getHighestBlockY(var12, var13) + 32);
                DOUBLE_PLANT_FEATURE.method_4028(var1, var2, var12, var14, var13);
            }
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Override
    protected Biome getMutatedVariant() {
        PlainsBiome var1 = new PlainsBiome(this.id + 128);
        var1.setName("Sunflower Plains");
        var1.field_7252 = true;
        var1.setSeedModifier(9286496);
        var1.field_7203 = 14273354;
        return var1;
    }
}


package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class ForestBiome extends Biome {
    private int field_7237;
    protected static final BirchTreeFeature field_7234 = new BirchTreeFeature(false, true);
    protected static final BirchTreeFeature field_7235 = new BirchTreeFeature(false, false);
    protected static final DarkOakTreeFeature field_7236 = new DarkOakTreeFeature(false);

    public ForestBiome(int var1, int var2) {
        super(var1);
        this.field_7237 = var2;
        this.biomeDecorator.treesPerChunk = 10;
        this.biomeDecorator.grassPerChunk = 2;
        if (this.field_7237 == 1) {
            this.biomeDecorator.treesPerChunk = 6;
            this.biomeDecorator.flowersPerChunk = 100;
            this.biomeDecorator.grassPerChunk = 1;
        }

        this.method_3820(5159473);
        this.setTemperatureAndDownfall(0.7F, 0.8F);
        if (this.field_7237 == 2) {
            this.field_7203 = 353825;
            this.field_4661 = 3175492;
            this.setTemperatureAndDownfall(0.6F, 0.6F);
        }

        if (this.field_7237 == 0) {
            this.passiveEntries.add(new SpawnEntry(WolfEntity.class, 5, 4, 4));
        }

        if (this.field_7237 == 3) {
            this.biomeDecorator.treesPerChunk = -999;
        }
    }

    @Override
    protected Biome seedModifier(int var1, boolean var2) {
        if (this.field_7237 == 2) {
            this.field_7203 = 353825;
            this.field_4661 = var1;
            if (var2) {
                this.field_7203 = (this.field_7203 & 16711422) >> 1;
            }

            return this;
        } else {
            return super.seedModifier(var1, var2);
        }
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        if (this.field_7237 == 3 && var1.nextInt(3) > 0) {
            return field_7236;
        } else {
            return this.field_7237 != 2 && var1.nextInt(5) != 0 ? this.JUNGLE_TREE_FEATURE : field_7235;
        }
    }

    @Override
    public String method_6423(Random var1, int var2, int var3, int var4) {
        if (this.field_7237 == 1) {
            double var5 = MathHelper.clamp((1.0 + FOLIAGE_NOISE.noise(var2 / 48.0, var4 / 48.0)) / 2.0, 0.0, 0.9999);
            int var7 = (int)(var5 * FlowerBlock.field_7457.length);
            if (var7 == 1) {
                var7 = 0;
            }

            return FlowerBlock.field_7457[var7];
        } else {
            return super.method_6423(var1, var2, var3, var4);
        }
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.field_7237 == 3) {
            for (int var5 = 0; var5 < 4; var5++) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var3 + var5 * 4 + 1 + 8 + var2.nextInt(3);
                    int var8 = var4 + var6 * 4 + 1 + 8 + var2.nextInt(3);
                    int var9 = var1.getHighestBlockY(var7, var8);
                    if (var2.nextInt(20) == 0) {
                        HugeMushroomFeature var10 = new HugeMushroomFeature();
                        var10.method_4028(var1, var2, var7, var9, var8);
                    } else {
                        FoliageFeature var17 = this.method_3822(var2);
                        var17.method_4025(1.0, 1.0, 1.0);
                        if (var17.method_4028(var1, var2, var7, var9, var8)) {
                            var17.method_6549(var1, var2, var7, var9, var8);
                        }
                    }
                }
            }
        }

        int var12 = var2.nextInt(5) - 3;
        if (this.field_7237 == 1) {
            var12 += 2;
        }

        for (int var13 = 0; var13 < var12; var13++) {
            int var14 = var2.nextInt(3);
            if (var14 == 0) {
                DOUBLE_PLANT_FEATURE.method_6550(1);
            } else if (var14 == 1) {
                DOUBLE_PLANT_FEATURE.method_6550(4);
            } else if (var14 == 2) {
                DOUBLE_PLANT_FEATURE.method_6550(5);
            }

            for (int var15 = 0; var15 < 5; var15++) {
                int var16 = var3 + var2.nextInt(16) + 8;
                int var18 = var4 + var2.nextInt(16) + 8;
                int var11 = var2.nextInt(var1.getHighestBlockY(var16, var18) + 32);
                if (DOUBLE_PLANT_FEATURE.method_4028(var1, var2, var16, var11, var18)) {
                    break;
                }
            }
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_6425(int var1, int var2, int var3) {
        int var4 = super.method_6425(var1, var2, var3);
        return this.field_7237 == 3 ? (var4 & 16711422) + 2634762 >> 1 : var4;
    }

    @Override
    protected Biome getMutatedVariant() {
        if (this.id == Biome.FOREST.id) {
            ForestBiome var1 = new ForestBiome(this.id + 128, 1);
            var1.method_6422(new class_1742(this.depth, this.variationModifier + 0.2F));
            var1.setName("Flower Forest");
            var1.seedModifier(6976549, true);
            var1.method_3820(8233509);
            return var1;
        } else {
            return this.id != Biome.BIRCH_FOREST.id && this.id != Biome.BIRCH_FOREST_HILLS.id
                ? new class_1745(this, this.id + 128, this)
                : new class_1744(this, this.id + 128, this);
        }
    }
}


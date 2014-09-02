package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2184;
import net.minecraft.class_2185;
import net.minecraft.class_4614;
import net.minecraft.class_4615;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.math.BlockPos;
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
    public class_2185 method_8589(Random var1, BlockPos var2) {
        if (this.field_7237 == 1) {
            double var3 = MathHelper.clamp((1.0 + FOLIAGE_NOISE.noise(var2.getX() / 48.0, var2.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
            class_2185 var5 = class_2185.values()[(int)(var3 * class_2185.values().length)];
            return var5 == class_2185.BLUE_ORCHID ? class_2185.POPPY : var5;
        } else {
            return super.method_8589(var1, var2);
        }
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.field_7237 == 3) {
            for (int var4 = 0; var4 < 4; var4++) {
                for (int var5 = 0; var5 < 4; var5++) {
                    int var6 = var4 * 4 + 1 + 8 + var2.nextInt(3);
                    int var7 = var5 * 4 + 1 + 8 + var2.nextInt(3);
                    BlockPos var8 = var1.getHighestBlock(var3.add(var6, 0, var7));
                    if (var2.nextInt(20) == 0) {
                        HugeMushroomFeature var9 = new HugeMushroomFeature();
                        var9.generate(var1, var2, var8);
                    } else {
                        FoliageFeature var16 = this.method_3822(var2);
                        var16.setLeafRadius();
                        if (var16.generate(var1, var2, var8)) {
                            var16.generateSurroundingFeatures(var1, var2, var8);
                        }
                    }
                }
            }
        }

        int var11 = var2.nextInt(5) - 3;
        if (this.field_7237 == 1) {
            var11 += 2;
        }

        for (int var12 = 0; var12 < var11; var12++) {
            int var13 = var2.nextInt(3);
            if (var13 == 0) {
                DOUBLE_PLANT_FEATURE.method_9207(class_2184.SYRINGA);
            } else if (var13 == 1) {
                DOUBLE_PLANT_FEATURE.method_9207(class_2184.ROSE);
            } else if (var13 == 2) {
                DOUBLE_PLANT_FEATURE.method_9207(class_2184.PAEONIA);
            }

            for (int var14 = 0; var14 < 5; var14++) {
                int var15 = var2.nextInt(16) + 8;
                int var17 = var2.nextInt(16) + 8;
                int var10 = var2.nextInt(var1.getHighestBlock(var3.add(var15, 0, var17)).getY() + 32);
                if (DOUBLE_PLANT_FEATURE.generate(var1, var2, new BlockPos(var3.getX() + var15, var10, var3.getZ() + var17))) {
                    break;
                }
            }
        }

        super.decorate(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos var1) {
        int var2 = super.getGrassColor(var1);
        return this.field_7237 == 3 ? (var2 & 16711422) + 2634762 >> 1 : var2;
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        if (this.id == Biome.FOREST.id) {
            ForestBiome var2 = new ForestBiome(var1, 1);
            var2.method_6422(new class_1742(this.depth, this.variationModifier + 0.2F));
            var2.setName("Flower Forest");
            var2.seedModifier(6976549, true);
            var2.method_3820(8233509);
            return var2;
        } else {
            return this.id != Biome.BIRCH_FOREST.id && this.id != Biome.BIRCH_FOREST_HILLS.id
                ? new class_4615(this, var1, this)
                : new class_4614(this, var1, this);
        }
    }
}


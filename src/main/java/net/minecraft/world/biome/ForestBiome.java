package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BirchTreeFeature;
import net.minecraft.world.gen.feature.DarkOakTreeFeature;
import net.minecraft.world.gen.feature.HugeMushroomFeature;

public class ForestBiome extends Biome {
    private int variant;
    protected static final BirchTreeFeature TALL_BIRCH_TREE = new BirchTreeFeature(false, true);
    protected static final BirchTreeFeature BIRCH_TREE = new BirchTreeFeature(false, false);
    protected static final DarkOakTreeFeature DARK_OAK_TREE = new DarkOakTreeFeature(false);

    public ForestBiome(int var1, int var2) {
        super(var1);
        this.variant = var2;
        this.decorator.treeAttempts = 10;
        this.decorator.grassAttempts = 2;
        if (this.variant == 1) {
            this.decorator.treeAttempts = 6;
            this.decorator.flowerAttempts = 100;
            this.decorator.grassAttempts = 1;
        }

        this.setMutatedColor(5159473);
        this.setTemperatureAndDownfall(0.7F, 0.8F);
        if (this.variant == 2) {
            this.baseColor = 353825;
            this.biomeColor = 3175492;
            this.setTemperatureAndDownfall(0.6F, 0.6F);
        }

        if (this.variant == 0) {
            this.passiveEntries.add(new Biome__SpawnEntry(WolfEntity.class, 5, 4, 4));
        }

        if (this.variant == 3) {
            this.decorator.treeAttempts = -999;
        }
    }

    @Override
    protected Biome setColor(int var1, boolean var2) {
        if (this.variant == 2) {
            this.baseColor = 353825;
            this.biomeColor = var1;
            if (var2) {
                this.baseColor = (this.baseColor & 16711422) >> 1;
            }

            return this;
        } else {
            return super.setColor(var1, var2);
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        if (this.variant == 3 && var1.nextInt(3) > 0) {
            return DARK_OAK_TREE;
        } else {
            return this.variant != 2 && var1.nextInt(5) != 0 ? this.tree : BIRCH_TREE;
        }
    }

    @Override
    public String getRandomFlower(Random var1, int var2, int var3, int var4) {
        if (this.variant == 1) {
            double var5 = MathHelper.clamp((1.0 + FOLIAGE_NOISE.getValue(var2 / 48.0, var4 / 48.0)) / 2.0, 0.0, 0.9999);
            int var7 = (int)(var5 * FlowerBlock.RED_TYPES.length);
            if (var7 == 1) {
                var7 = 0;
            }

            return FlowerBlock.RED_TYPES[var7];
        } else {
            return super.getRandomFlower(var1, var2, var3, var4);
        }
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.variant == 3) {
            for (int var5 = 0; var5 < 4; var5++) {
                for (int var6 = 0; var6 < 4; var6++) {
                    int var7 = var3 + var5 * 4 + 1 + 8 + var2.nextInt(3);
                    int var8 = var4 + var6 * 4 + 1 + 8 + var2.nextInt(3);
                    int var9 = var1.getHeight(var7, var8);
                    if (var2.nextInt(20) == 0) {
                        HugeMushroomFeature var10 = new HugeMushroomFeature();
                        var10.place(var1, var2, var7, var9, var8);
                    } else {
                        AbstractTreeFeature var17 = this.pickTree(var2);
                        var17.prepare(1.0, 1.0, 1.0);
                        if (var17.place(var1, var2, var7, var9, var8)) {
                            var17.placeSoil(var1, var2, var7, var9, var8);
                        }
                    }
                }
            }
        }

        int var12 = var2.nextInt(5) - 3;
        if (this.variant == 1) {
            var12 += 2;
        }

        for (int var13 = 0; var13 < var12; var13++) {
            int var14 = var2.nextInt(3);
            if (var14 == 0) {
                DOUBLE_PLANT.setVariant(1);
            } else if (var14 == 1) {
                DOUBLE_PLANT.setVariant(4);
            } else if (var14 == 2) {
                DOUBLE_PLANT.setVariant(5);
            }

            for (int var15 = 0; var15 < 5; var15++) {
                int var16 = var3 + var2.nextInt(16) + 8;
                int var18 = var4 + var2.nextInt(16) + 8;
                int var11 = var2.nextInt(var1.getHeight(var16, var18) + 32);
                if (DOUBLE_PLANT.place(var1, var2, var16, var11, var18)) {
                    break;
                }
            }
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(int var1, int var2, int var3) {
        int var4 = super.getGrassColor(var1, var2, var3);
        return this.variant == 3 ? (var4 & 16711422) + 2634762 >> 1 : var4;
    }

    @Override
    protected Biome mutate() {
        if (this.id == Biome.FOREST.id) {
            ForestBiome var1 = new ForestBiome(this.id + 128, 1);
            var1.setHeight(new Biome__Height(this.baseHeight, this.heightVariation + 0.2F));
            var1.setName("Flower Forest");
            var1.setColor(6976549, true);
            var1.setMutatedColor(8233509);
            return var1;
        } else {
            return this.id != Biome.BIRCH_FOREST.id && this.id != Biome.BIRCH_FOREST_HILLS.id
                ? new ForestBiome__58816139(this, this.id + 128, this)
                : new ForestBiome__99103037(this, this.id + 128, this);
        }
    }
}


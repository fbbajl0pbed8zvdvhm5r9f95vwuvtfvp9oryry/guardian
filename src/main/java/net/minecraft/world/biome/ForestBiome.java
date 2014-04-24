package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.block.FlowerBlock__Type;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.BlockPos;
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
    public FlowerBlock__Type getRandomFlower(Random var1, BlockPos var2) {
        if (this.variant == 1) {
            double var3 = MathHelper.clamp((1.0 + FOLIAGE_NOISE.getValue(var2.getX() / 48.0, var2.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
            FlowerBlock__Type var5 = FlowerBlock__Type.values()[(int)(var3 * FlowerBlock__Type.values().length)];
            return var5 == FlowerBlock__Type.BLUE_ORCHID ? FlowerBlock__Type.POPPY : var5;
        } else {
            return super.getRandomFlower(var1, var2);
        }
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.variant == 3) {
            for (int var4 = 0; var4 < 4; var4++) {
                for (int var5 = 0; var5 < 4; var5++) {
                    int var6 = var4 * 4 + 1 + 8 + var2.nextInt(3);
                    int var7 = var5 * 4 + 1 + 8 + var2.nextInt(3);
                    BlockPos var8 = var1.getHeight(var3.add(var6, 0, var7));
                    if (var2.nextInt(20) == 0) {
                        HugeMushroomFeature var9 = new HugeMushroomFeature();
                        var9.place(var1, var2, var8);
                    } else {
                        AbstractTreeFeature var16 = this.pickTree(var2);
                        var16.prepare();
                        if (var16.place(var1, var2, var8)) {
                            var16.placeSoil(var1, var2, var8);
                        }
                    }
                }
            }
        }

        int var11 = var2.nextInt(5) - 3;
        if (this.variant == 1) {
            var11 += 2;
        }

        for (int var12 = 0; var12 < var11; var12++) {
            int var13 = var2.nextInt(3);
            if (var13 == 0) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.SYRINGA);
            } else if (var13 == 1) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.ROSE);
            } else if (var13 == 2) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.PAEONIA);
            }

            for (int var14 = 0; var14 < 5; var14++) {
                int var15 = var2.nextInt(16) + 8;
                int var17 = var2.nextInt(16) + 8;
                int var10 = var2.nextInt(var1.getHeight(var3.add(var15, 0, var17)).getY() + 32);
                if (DOUBLE_PLANT.place(var1, var2, new BlockPos(var3.getX() + var15, var10, var3.getZ() + var17))) {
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
        return this.variant == 3 ? (var2 & 16711422) + 2634762 >> 1 : var2;
    }

    @Override
    protected Biome mutate(int var1) {
        if (this.id == Biome.FOREST.id) {
            ForestBiome var2 = new ForestBiome(var1, 1);
            var2.setHeight(new Biome__Height(this.baseHeight, this.heightVariation + 0.2F));
            var2.setName("Flower Forest");
            var2.setColor(6976549, true);
            var2.setMutatedColor(8233509);
            return var2;
        } else {
            return this.id != Biome.BIRCH_FOREST.id && this.id != Biome.BIRCH_FOREST_HILLS.id
                ? new ForestBiome__58816139(this, var1, this)
                : new ForestBiome__99103037(this, var1, this);
        }
    }
}


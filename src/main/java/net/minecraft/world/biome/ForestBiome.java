package net.minecraft.world.biome;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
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

    public ForestBiome(int i, int j) {
        super(i);
        this.variant = j;
        this.decorator.treeAttempts = 10;
        this.decorator.grassAttempts = 2;
        if (this.variant == 1) {
            this.decorator.treeAttempts = 6;
            this.decorator.flowerAttempts = 100;
            this.decorator.grassAttempts = 1;
            this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 4, 2, 3));
        }

        this.setMutatedColor(5159473);
        this.setTemperatureAndDownfall(0.7F, 0.8F);
        if (this.variant == 2) {
            this.baseColor = 353825;
            this.biomeColor = 3175492;
            this.setTemperatureAndDownfall(0.6F, 0.6F);
        }

        if (this.variant == 0) {
            this.passiveEntries.add(new Biome.SpawnEntry(WolfEntity.class, 5, 4, 4));
        }

        if (this.variant == 3) {
            this.decorator.treeAttempts = -999;
        }
    }

    @Override
    protected Biome setColor(int i, boolean bl) {
        if (this.variant == 2) {
            this.baseColor = 353825;
            this.biomeColor = i;
            if (bl) {
                this.baseColor = (this.baseColor & 16711422) >> 1;
            }

            return this;
        } else {
            return super.setColor(i, bl);
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        if (this.variant == 3 && random.nextInt(3) > 0) {
            return DARK_OAK_TREE;
        } else if (this.variant == 2 || random.nextInt(5) == 0) {
            return BIRCH_TREE;
        } else {
            return random.nextInt(10) == 0 ? this.largeTree : this.tree;
        }
    }

    @Override
    public FlowerBlock.Type getRandomFlower(Random random, BlockPos blockPos) {
        if (this.variant == 1) {
            double d = MathHelper.clamp((1.0 + FOLIAGE_NOISE.getValue(blockPos.getX() / 48.0, blockPos.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
            FlowerBlock.Type type = FlowerBlock.Type.values()[(int)(d * FlowerBlock.Type.values().length)];
            return type == FlowerBlock.Type.BLUE_ORCHID ? FlowerBlock.Type.POPPY : type;
        } else {
            return super.getRandomFlower(random, blockPos);
        }
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        if (this.variant == 3) {
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    int k = i * 4 + 1 + 8 + random.nextInt(3);
                    int l = j * 4 + 1 + 8 + random.nextInt(3);
                    BlockPos blockPos2 = world.getHeight(blockPos.add(k, 0, l));
                    if (random.nextInt(20) == 0) {
                        HugeMushroomFeature hugeMushroomFeature = new HugeMushroomFeature();
                        hugeMushroomFeature.place(world, random, blockPos2);
                    } else {
                        AbstractTreeFeature abstractTreeFeature = this.pickTree(random);
                        abstractTreeFeature.prepare();
                        if (abstractTreeFeature.place(world, random, blockPos2)) {
                            abstractTreeFeature.placeSoil(world, random, blockPos2);
                        }
                    }
                }
            }
        }

        int m = random.nextInt(5) - 3;
        if (this.variant == 1) {
            m += 2;
        }

        for (int n = 0; n < m; n++) {
            int o = random.nextInt(3);
            if (o == 0) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.SYRINGA);
            } else if (o == 1) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.ROSE);
            } else if (o == 2) {
                DOUBLE_PLANT.setVariant(DoublePlantBlock.Variant.PAEONIA);
            }

            for (int p = 0; p < 5; p++) {
                int q = random.nextInt(16) + 8;
                int r = random.nextInt(16) + 8;
                int s = random.nextInt(world.getHeight(blockPos.add(q, 0, r)).getY() + 32);
                if (DOUBLE_PLANT.place(world, random, new BlockPos(blockPos.getX() + q, s, blockPos.getZ() + r))) {
                    break;
                }
            }
        }

        super.decorate(world, random, blockPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos blockPos) {
        int i = super.getGrassColor(blockPos);
        return this.variant == 3 ? (i & 16711422) + 2634762 >> 1 : i;
    }

    @Override
    protected Biome mutate(int i) {
        if (this.id == Biome.FOREST.id) {
            ForestBiome forestBiome = new ForestBiome(i, 1);
            forestBiome.setHeight(new Biome.Height(this.baseHeight, this.heightVariation + 0.2F));
            forestBiome.setName("Flower Forest");
            forestBiome.setColor(6976549, true);
            forestBiome.setMutatedColor(8233509);
            return forestBiome;
        } else {
            return this.id != Biome.BIRCH_FOREST.id && this.id != Biome.BIRCH_FOREST_HILLS.id ? new MutatedBiome(i, this) {
                @Override
                public void decorate(World world, Random random, BlockPos blockPos) {
                    this.original.decorate(world, random, blockPos);
                }
            } : new MutatedBiome(i, this) {
                @Override
                public AbstractTreeFeature pickTree(Random random) {
                    return random.nextBoolean() ? ForestBiome.TALL_BIRCH_TREE : ForestBiome.BIRCH_TREE;
                }
            };
        }
    }
}


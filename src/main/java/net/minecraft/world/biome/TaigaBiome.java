package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock__Variant;
import net.minecraft.block.DoublePlantBlock__Variant;
import net.minecraft.block.TallPlantBlock__Type;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.BlockVeinFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.PineTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TallPlantFeature;

public class TaigaBiome extends Biome {
    private static final PineTreeFeature PINE_TREE = new PineTreeFeature();
    private static final SpruceTreeFeature SPRUCE_TREE = new SpruceTreeFeature(false);
    private static final GiantSpruceTreeFeature GIANT_PINE_TREE = new GiantSpruceTreeFeature(false, false);
    private static final GiantSpruceTreeFeature GIANT_SPRUCE_TREE = new GiantSpruceTreeFeature(false, true);
    private static final BlockVeinFeature MOSSY_BOULDER = new BlockVeinFeature(Blocks.MOSSY_COBBLESTONE, 0);
    private int variant;

    public TaigaBiome(int var1, int var2) {
        super(var1);
        this.variant = var2;
        this.passiveEntries.add(new Biome__SpawnEntry(WolfEntity.class, 8, 4, 4));
        this.decorator.treeAttempts = 10;
        if (var2 != 1 && var2 != 2) {
            this.decorator.grassAttempts = 1;
            this.decorator.mushroomAttempts = 1;
        } else {
            this.decorator.grassAttempts = 7;
            this.decorator.deadBushAttempts = 1;
            this.decorator.mushroomAttempts = 3;
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        if ((this.variant == 1 || this.variant == 2) && var1.nextInt(3) == 0) {
            return this.variant != 2 && var1.nextInt(13) != 0 ? GIANT_PINE_TREE : GIANT_SPRUCE_TREE;
        } else {
            return var1.nextInt(3) == 0 ? PINE_TREE : SPRUCE_TREE;
        }
    }

    @Override
    public Feature pickPlant(Random var1) {
        return var1.nextInt(5) > 0 ? new TallPlantFeature(TallPlantBlock__Type.FERN.getId()) : new TallPlantFeature(TallPlantBlock__Type.GRASS.getId());
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.variant == 1 || this.variant == 2) {
            int var4 = var2.nextInt(3);

            for (int var5 = 0; var5 < var4; var5++) {
                int var6 = var2.nextInt(16) + 8;
                int var7 = var2.nextInt(16) + 8;
                BlockPos var8 = var1.getHeight(var3.add(var6, 0, var7));
                MOSSY_BOULDER.place(var1, var2, var8);
            }
        }

        DOUBLE_PLANT.setVariant(DoublePlantBlock__Variant.FERN);

        for (int var9 = 0; var9 < 7; var9++) {
            int var10 = var2.nextInt(16) + 8;
            int var11 = var2.nextInt(16) + 8;
            int var12 = var2.nextInt(var1.getHeight(var3.add(var10, 0, var11)).getY() + 32);
            DOUBLE_PLANT.place(var1, var2, var3.add(var10, var12, var11));
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.variant == 1 || this.variant == 2) {
            this.surfaceBlock = Blocks.GRASS;
            this.surfaceBlockMetadata = 0;
            this.subsurfaceBlock = Blocks.DIRT;
            if (var7 > 1.75) {
                this.surfaceBlock = Blocks.DIRT;
                this.surfaceBlockMetadata = DirtBlock__Variant.DOARSE_DIRT.getId();
            } else if (var7 > -0.95) {
                this.surfaceBlock = Blocks.DIRT;
                this.surfaceBlockMetadata = DirtBlock__Variant.PODZOL.getId();
            }
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    protected Biome mutate(int var1) {
        return this.id == Biome.MEGA_TAIGA.id
            ? new TaigaBiome(var1, 2)
                .setColor(5858897, true)
                .setName("Mega Spruce Taiga")
                .setMutatedColor(5159473)
                .setTemperatureAndDownfall(0.25F, 0.8F)
                .setHeight(new Biome__Height(this.baseHeight, this.heightVariation))
            : super.mutate(var1);
    }
}


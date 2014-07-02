package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.InfestedBlock__Variant;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.VeinFeature;

public class ExtremeHillsBiome extends Biome {
    private Feature monsterEggVein = new VeinFeature(Blocks.MONSTER_EGG.defaultState().set(InfestedBlock.VARIANT, InfestedBlock__Variant.STONE), 9);
    private SpruceTreeFeature spruceTree = new SpruceTreeFeature(false);
    private int normalVariant = 0;
    private int moreTreesVariant = 1;
    private int mutatedVariant = 2;
    private int variant = this.normalVariant;

    protected ExtremeHillsBiome(int var1, boolean var2) {
        super(var1);
        if (var2) {
            this.decorator.treeAttempts = 3;
            this.variant = this.moreTreesVariant;
        }
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return var1.nextInt(3) > 0 ? this.spruceTree : super.pickTree(var1);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
        int var4 = 3 + var2.nextInt(6);

        for (int var5 = 0; var5 < var4; var5++) {
            int var6 = var2.nextInt(16);
            int var7 = var2.nextInt(28) + 4;
            int var8 = var2.nextInt(16);
            BlockPos var9 = var3.add(var6, var7, var8);
            if (var1.getBlockState(var9).getBlock() == Blocks.STONE) {
                var1.setBlockState(var9, Blocks.EMERALD_ORE.defaultState(), 2);
            }
        }

        for (int var10 = 0; var10 < 7; var10++) {
            int var11 = var2.nextInt(16);
            int var12 = var2.nextInt(64);
            int var13 = var2.nextInt(16);
            this.monsterEggVein.place(var1, var2, var3.add(var11, var12, var13));
        }
    }

    @Override
    public void prepareAndBuildSurfaces(World var1, Random var2, BlockStateStorage var3, int var4, int var5, double var6) {
        this.surfaceBlock = Blocks.GRASS.defaultState();
        this.subsurfaceBlock = Blocks.DIRT.defaultState();
        if ((var6 < -1.0 || var6 > 2.0) && this.variant == this.mutatedVariant) {
            this.surfaceBlock = Blocks.GRAVEL.defaultState();
            this.subsurfaceBlock = Blocks.GRAVEL.defaultState();
        } else if (var6 > 1.0 && this.variant != this.moreTreesVariant) {
            this.surfaceBlock = Blocks.STONE.defaultState();
            this.subsurfaceBlock = Blocks.STONE.defaultState();
        }

        this.buildSurfaces(var1, var2, var3, var4, var5, var6);
    }

    private ExtremeHillsBiome mutate(Biome var1) {
        this.variant = this.mutatedVariant;
        this.setColor(var1.biomeColor, true);
        this.setName(var1.name + " M");
        this.setHeight(new Biome__Height(var1.baseHeight, var1.heightVariation));
        this.setTemperatureAndDownfall(var1.temperature, var1.downfall);
        return this;
    }

    @Override
    protected Biome mutate(int var1) {
        return new ExtremeHillsBiome(var1, false).mutate(this);
    }
}


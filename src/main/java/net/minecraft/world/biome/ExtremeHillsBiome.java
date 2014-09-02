package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2198;
import net.minecraft.block.Blocks;
import net.minecraft.block.InfestedBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class ExtremeHillsBiome extends Biome {
    private Feature field_5478 = new OreFeature(Blocks.MONSTER_EGG.getDefaultState().with(InfestedBlock.VARIANT, class_2198.STONE), 9);
    private SpruceTreeFeature field_7229 = new SpruceTreeFeature(false);
    private int field_7230 = 0;
    private int field_7231 = 1;
    private int field_7232 = 2;
    private int field_7233 = this.field_7230;

    protected ExtremeHillsBiome(int var1, boolean var2) {
        super(var1);
        if (var2) {
            this.biomeDecorator.treesPerChunk = 3;
            this.field_7233 = this.field_7231;
        }
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return var1.nextInt(3) > 0 ? this.field_7229 : super.method_3822(var1);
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
                var1.setBlockState(var9, Blocks.EMERALD_ORE.getDefaultState(), 2);
            }
        }

        for (int var10 = 0; var10 < 7; var10++) {
            int var11 = var2.nextInt(16);
            int var12 = var2.nextInt(64);
            int var13 = var2.nextInt(16);
            this.field_5478.generate(var1, var2, var3.add(var11, var12, var13));
        }
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        this.topBlock = Blocks.GRASS.getDefaultState();
        this.baseBlock = Blocks.DIRT.getDefaultState();
        if ((var6 < -1.0 || var6 > 2.0) && this.field_7233 == this.field_7232) {
            this.topBlock = Blocks.GRAVEL.getDefaultState();
            this.baseBlock = Blocks.GRAVEL.getDefaultState();
        } else if (var6 > 1.0 && this.field_7233 != this.field_7231) {
            this.topBlock = Blocks.STONE.getDefaultState();
            this.baseBlock = Blocks.STONE.getDefaultState();
        }

        this.method_8590(var1, var2, var3, var4, var5, var6);
    }

    private ExtremeHillsBiome method_6436(Biome var1) {
        this.field_7233 = this.field_7232;
        this.seedModifier(var1.field_4661, true);
        this.setName(var1.name + " M");
        this.method_6422(new class_1742(var1.depth, var1.variationModifier));
        this.setTemperatureAndDownfall(var1.temperature, var1.downfall);
        return this;
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        return new ExtremeHillsBiome(var1, false).method_6436(this);
    }
}


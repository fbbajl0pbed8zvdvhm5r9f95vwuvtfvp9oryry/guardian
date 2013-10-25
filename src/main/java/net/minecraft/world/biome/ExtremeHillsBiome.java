package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class ExtremeHillsBiome extends Biome {
    private Feature field_5478 = new OreFeature(Blocks.MONSTER_EGG, 8);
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
    public void decorate(World var1, Random var2, int var3, int var4) {
        super.decorate(var1, var2, var3, var4);
        int var5 = 3 + var2.nextInt(6);

        for (int var6 = 0; var6 < var5; var6++) {
            int var7 = var3 + var2.nextInt(16);
            int var8 = var2.nextInt(28) + 4;
            int var9 = var4 + var2.nextInt(16);
            if (var1.getBlock(var7, var8, var9) == Blocks.STONE) {
                var1.setBlock(var7, var8, var9, Blocks.EMERALD_ORE, 0, 2);
            }
        }

        for (int var10 = 0; var10 < 7; var10++) {
            int var11 = var3 + var2.nextInt(16);
            int var12 = var2.nextInt(64);
            int var13 = var4 + var2.nextInt(16);
            this.field_5478.method_4028(var1, var2, var11, var12, var13);
        }
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        this.field_7204 = Blocks.GRASS;
        this.field_7205 = 0;
        this.field_7206 = Blocks.DIRT;
        if ((var7 < -1.0 || var7 > 2.0) && this.field_7233 == this.field_7232) {
            this.field_7204 = Blocks.GRAVEL;
            this.field_7206 = Blocks.GRAVEL;
        } else if (var7 > 1.0 && this.field_7233 != this.field_7231) {
            this.field_7204 = Blocks.STONE;
            this.field_7206 = Blocks.STONE;
        }

        this.method_6426(var1, var2, var3, var4, var5, var6, var7);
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
    protected Biome getMutatedVariant() {
        return new ExtremeHillsBiome(this.id + 128, false).method_6436(this);
    }
}


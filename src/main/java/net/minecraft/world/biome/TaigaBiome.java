package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.BlockFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.GiantSpruceTreeFeature;
import net.minecraft.world.gen.feature.PineTreeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;
import net.minecraft.world.gen.feature.TallGrassFeature;

public class TaigaBiome extends Biome {
    private static final PineTreeFeature field_7254 = new PineTreeFeature();
    private static final SpruceTreeFeature field_7255 = new SpruceTreeFeature(false);
    private static final GiantSpruceTreeFeature field_7256 = new GiantSpruceTreeFeature(false, false);
    private static final GiantSpruceTreeFeature field_7257 = new GiantSpruceTreeFeature(false, true);
    private static final BlockFeature field_7258 = new BlockFeature(Blocks.MOSSY_COBBLESTONE, 0);
    private int field_7259;

    public TaigaBiome(int var1, int var2) {
        super(var1);
        this.field_7259 = var2;
        this.passiveEntries.add(new SpawnEntry(WolfEntity.class, 8, 4, 4));
        this.biomeDecorator.treesPerChunk = 10;
        if (var2 != 1 && var2 != 2) {
            this.biomeDecorator.grassPerChunk = 1;
            this.biomeDecorator.mushroomsPerChunk = 1;
        } else {
            this.biomeDecorator.grassPerChunk = 7;
            this.biomeDecorator.deadBushesPerChunk = 1;
            this.biomeDecorator.mushroomsPerChunk = 3;
        }
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        if ((this.field_7259 == 1 || this.field_7259 == 2) && var1.nextInt(3) == 0) {
            return this.field_7259 != 2 && var1.nextInt(13) != 0 ? field_7256 : field_7257;
        } else {
            return var1.nextInt(3) == 0 ? field_7254 : field_7255;
        }
    }

    @Override
    public Feature method_3828(Random var1) {
        return var1.nextInt(5) > 0 ? new TallGrassFeature(Blocks.TALLGRASS, 2) : new TallGrassFeature(Blocks.TALLGRASS, 1);
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.field_7259 == 1 || this.field_7259 == 2) {
            int var5 = var2.nextInt(3);

            for (int var6 = 0; var6 < var5; var6++) {
                int var7 = var3 + var2.nextInt(16) + 8;
                int var8 = var4 + var2.nextInt(16) + 8;
                int var9 = var1.getHighestBlockY(var7, var8);
                field_7258.method_4028(var1, var2, var7, var9, var8);
            }
        }

        DOUBLE_PLANT_FEATURE.method_6550(3);

        for (int var10 = 0; var10 < 7; var10++) {
            int var11 = var3 + var2.nextInt(16) + 8;
            int var12 = var4 + var2.nextInt(16) + 8;
            int var13 = var2.nextInt(var1.getHighestBlockY(var11, var12) + 32);
            DOUBLE_PLANT_FEATURE.method_4028(var1, var2, var11, var13, var12);
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Override
    public void method_6420(World var1, Random var2, Block[] var3, byte[] var4, int var5, int var6, double var7) {
        if (this.field_7259 == 1 || this.field_7259 == 2) {
            this.field_7204 = Blocks.GRASS;
            this.field_7205 = 0;
            this.field_7206 = Blocks.DIRT;
            if (var7 > 1.75) {
                this.field_7204 = Blocks.DIRT;
                this.field_7205 = 1;
            } else if (var7 > -0.95) {
                this.field_7204 = Blocks.DIRT;
                this.field_7205 = 2;
            }
        }

        this.method_6426(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    protected Biome getMutatedVariant() {
        return this.id == Biome.MEGA_TAIGA.id
            ? new TaigaBiome(this.id + 128, 2)
                .seedModifier(5858897, true)
                .setName("Mega Spruce Taiga")
                .method_3820(5159473)
                .setTemperatureAndDownfall(0.25F, 0.8F)
                .method_6422(new class_1742(this.depth, this.variationModifier))
            : super.getMutatedVariant();
    }
}


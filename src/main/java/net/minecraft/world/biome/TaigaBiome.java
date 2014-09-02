package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.class_2180;
import net.minecraft.class_2184;
import net.minecraft.class_2220;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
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
        return var1.nextInt(5) > 0 ? new TallGrassFeature(class_2220.FERN) : new TallGrassFeature(class_2220.GRASS);
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.field_7259 == 1 || this.field_7259 == 2) {
            int var4 = var2.nextInt(3);

            for (int var5 = 0; var5 < var4; var5++) {
                int var6 = var2.nextInt(16) + 8;
                int var7 = var2.nextInt(16) + 8;
                BlockPos var8 = var1.getHighestBlock(var3.add(var6, 0, var7));
                field_7258.generate(var1, var2, var8);
            }
        }

        DOUBLE_PLANT_FEATURE.method_9207(class_2184.FERN);

        for (int var9 = 0; var9 < 7; var9++) {
            int var10 = var2.nextInt(16) + 8;
            int var11 = var2.nextInt(16) + 8;
            int var12 = var2.nextInt(var1.getHighestBlock(var3.add(var10, 0, var11)).getY() + 32);
            DOUBLE_PLANT_FEATURE.generate(var1, var2, var3.add(var10, var12, var11));
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        if (this.field_7259 == 1 || this.field_7259 == 2) {
            this.topBlock = Blocks.GRASS.getDefaultState();
            this.baseBlock = Blocks.DIRT.getDefaultState();
            if (var6 > 1.75) {
                this.topBlock = Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.COARSE_DIRT);
            } else if (var6 > -0.95) {
                this.topBlock = Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.PODZOL);
            }
        }

        this.method_8590(var1, var2, var3, var4, var5, var6);
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        return this.id == Biome.MEGA_TAIGA.id
            ? new TaigaBiome(var1, 2)
                .seedModifier(5858897, true)
                .setName("Mega Spruce Taiga")
                .method_3820(5159473)
                .setTemperatureAndDownfall(0.25F, 0.8F)
                .method_6422(new class_1742(this.depth, this.variationModifier))
            : super.getMutatedVariant(var1);
    }
}


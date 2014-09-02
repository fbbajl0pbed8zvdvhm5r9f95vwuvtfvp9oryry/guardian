package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.FoliageFeature;
import net.minecraft.world.gen.feature.IceDiskFeature;
import net.minecraft.world.gen.feature.IceSpikeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class IceBiome extends Biome {
    private boolean field_7240;
    private IceSpikeFeature iceSpikeFeature = new IceSpikeFeature();
    private IceDiskFeature field_7242 = new IceDiskFeature(4);

    public IceBiome(int var1, boolean var2) {
        super(var1);
        this.field_7240 = var2;
        if (var2) {
            this.topBlock = Blocks.SNOW.getDefaultState();
        }

        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.field_7240) {
            for (int var4 = 0; var4 < 3; var4++) {
                int var5 = var2.nextInt(16) + 8;
                int var6 = var2.nextInt(16) + 8;
                this.iceSpikeFeature.generate(var1, var2, var1.getHighestBlock(var3.add(var5, 0, var6)));
            }

            for (int var7 = 0; var7 < 2; var7++) {
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(16) + 8;
                this.field_7242.generate(var1, var2, var1.getHighestBlock(var3.add(var8, 0, var9)));
            }
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return new SpruceTreeFeature(false);
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        Biome var2 = new IceBiome(var1, true)
            .seedModifier(13828095, true)
            .setName(this.name + " Spikes")
            .setMutated()
            .setTemperatureAndDownfall(0.0F, 0.5F)
            .method_6422(new class_1742(this.depth + 0.1F, this.variationModifier + 0.1F));
        var2.depth = this.depth + 0.3F;
        var2.variationModifier = this.variationModifier + 0.4F;
        return var2;
    }
}


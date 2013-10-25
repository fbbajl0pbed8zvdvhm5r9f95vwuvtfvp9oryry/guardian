package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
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
            this.field_7204 = Blocks.SNOW;
        }

        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.field_7240) {
            for (int var5 = 0; var5 < 3; var5++) {
                int var6 = var3 + var2.nextInt(16) + 8;
                int var7 = var4 + var2.nextInt(16) + 8;
                this.iceSpikeFeature.method_4028(var1, var2, var6, var1.getHighestBlockY(var6, var7), var7);
            }

            for (int var8 = 0; var8 < 2; var8++) {
                int var9 = var3 + var2.nextInt(16) + 8;
                int var10 = var4 + var2.nextInt(16) + 8;
                this.field_7242.method_4028(var1, var2, var9, var1.getHighestBlockY(var9, var10), var10);
            }
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return new SpruceTreeFeature(false);
    }

    @Override
    protected Biome getMutatedVariant() {
        Biome var1 = new IceBiome(this.id + 128, true)
            .seedModifier(13828095, true)
            .setName(this.name + " Spikes")
            .setMutated()
            .setTemperatureAndDownfall(0.0F, 0.5F)
            .method_6422(new class_1742(this.depth + 0.1F, this.variationModifier + 0.1F));
        var1.depth = this.depth + 0.3F;
        var1.variationModifier = this.variationModifier + 0.4F;
        return var1;
    }
}


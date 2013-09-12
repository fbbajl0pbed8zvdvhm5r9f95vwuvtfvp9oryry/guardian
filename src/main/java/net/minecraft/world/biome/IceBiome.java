package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.AbstractTreeFeature;
import net.minecraft.world.gen.feature.IcePatchFeature;
import net.minecraft.world.gen.feature.IceSpikeFeature;
import net.minecraft.world.gen.feature.SpruceTreeFeature;

public class IceBiome extends Biome {
    private boolean spikes;
    private IceSpikeFeature iceSpike = new IceSpikeFeature();
    private IcePatchFeature icePatch = new IcePatchFeature(4);

    public IceBiome(int var1, boolean var2) {
        super(var1);
        this.spikes = var2;
        if (var2) {
            this.surfaceBlock = Blocks.SNOW;
        }

        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, int var3, int var4) {
        if (this.spikes) {
            for (int var5 = 0; var5 < 3; var5++) {
                int var6 = var3 + var2.nextInt(16) + 8;
                int var7 = var4 + var2.nextInt(16) + 8;
                this.iceSpike.place(var1, var2, var6, var1.getHeight(var6, var7), var7);
            }

            for (int var8 = 0; var8 < 2; var8++) {
                int var9 = var3 + var2.nextInt(16) + 8;
                int var10 = var4 + var2.nextInt(16) + 8;
                this.icePatch.place(var1, var2, var9, var1.getHeight(var9, var10), var10);
            }
        }

        super.decorate(var1, var2, var3, var4);
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return new SpruceTreeFeature(false);
    }

    @Override
    protected Biome mutate() {
        Biome var1 = new IceBiome(this.id + 128, true)
            .setColor(13828095, true)
            .setName(this.name + " Spikes")
            .setSnowy()
            .setTemperatureAndDownfall(0.0F, 0.5F)
            .setHeight(new Biome__Height(this.baseHeight + 0.1F, this.heightVariation + 0.1F));
        var1.baseHeight = this.baseHeight + 0.3F;
        var1.heightVariation = this.heightVariation + 0.4F;
        return var1;
    }
}


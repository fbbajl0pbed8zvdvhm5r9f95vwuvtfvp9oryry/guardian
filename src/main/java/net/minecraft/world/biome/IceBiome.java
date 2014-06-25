package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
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
            this.surfaceBlock = Blocks.SNOW.defaultState();
        }

        this.passiveEntries.clear();
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        if (this.spikes) {
            for (int var4 = 0; var4 < 3; var4++) {
                int var5 = var2.nextInt(16) + 8;
                int var6 = var2.nextInt(16) + 8;
                this.iceSpike.place(var1, var2, var1.getHeight(var3.add(var5, 0, var6)));
            }

            for (int var7 = 0; var7 < 2; var7++) {
                int var8 = var2.nextInt(16) + 8;
                int var9 = var2.nextInt(16) + 8;
                this.icePatch.place(var1, var2, var1.getHeight(var3.add(var8, 0, var9)));
            }
        }

        super.decorate(var1, var2, var3);
    }

    @Override
    public AbstractTreeFeature pickTree(Random var1) {
        return new SpruceTreeFeature(false);
    }

    @Override
    protected Biome mutate(int var1) {
        Biome var2 = new IceBiome(var1, true)
            .setColor(13828095, true)
            .setName(this.name + " Spikes")
            .setSnowy()
            .setTemperatureAndDownfall(0.0F, 0.5F)
            .setHeight(new Biome__Height(this.baseHeight + 0.1F, this.heightVariation + 0.1F));
        var2.baseHeight = this.baseHeight + 0.3F;
        var2.heightVariation = this.heightVariation + 0.4F;
        return var2;
    }
}


package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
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

    public IceBiome(int i, boolean bl) {
        super(i);
        this.spikes = bl;
        if (bl) {
            this.surfaceBlock = Blocks.SNOW.defaultState();
        }

        this.passiveEntries.clear();
        this.passiveEntries.add(new Biome.SpawnEntry(RabbitEntity.class, 4, 2, 3));
    }

    @Override
    public void decorate(World world, Random random, BlockPos blockPos) {
        if (this.spikes) {
            for (int i = 0; i < 3; i++) {
                int j = random.nextInt(16) + 8;
                int k = random.nextInt(16) + 8;
                this.iceSpike.place(world, random, world.getHeight(blockPos.add(j, 0, k)));
            }

            for (int l = 0; l < 2; l++) {
                int m = random.nextInt(16) + 8;
                int n = random.nextInt(16) + 8;
                this.icePatch.place(world, random, world.getHeight(blockPos.add(m, 0, n)));
            }
        }

        super.decorate(world, random, blockPos);
    }

    @Override
    public AbstractTreeFeature pickTree(Random random) {
        return new SpruceTreeFeature(false);
    }

    @Override
    protected Biome mutate(int i) {
        Biome biome = new IceBiome(i, true)
            .setColor(13828095, true)
            .setName(this.name + " Spikes")
            .setSnowy()
            .setTemperatureAndDownfall(0.0F, 0.5F)
            .setHeight(new Biome.Height(this.baseHeight + 0.1F, this.heightVariation + 0.1F));
        biome.baseHeight = this.baseHeight + 0.3F;
        biome.heightVariation = this.heightVariation + 0.4F;
        return biome;
    }
}


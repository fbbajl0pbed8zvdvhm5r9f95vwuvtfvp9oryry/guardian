package net.minecraft.world.biome;

import net.minecraft.block.Blocks;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FillerBlockFeature;

public class EndBiomeDecorator extends BiomeDecorator {
    protected Feature endStoneFillerFeature = new FillerBlockFeature(Blocks.END_STONE);

    @Override
    protected void generate(Biome var1) {
        this.generateOres();
        if (this.random.nextInt(5) == 0) {
            int var2 = this.random.nextInt(16) + 8;
            int var3 = this.random.nextInt(16) + 8;
            this.endStoneFillerFeature.generate(this.world, this.random, this.world.getTopPosition(this.startPos.add(var2, 0, var3)));
        }

        if (this.startPos.getX() == 0 && this.startPos.getZ() == 0) {
            EnderDragonEntity var4 = new EnderDragonEntity(this.world);
            var4.refreshPositionAndAngles(0.0, 128.0, 0.0, this.random.nextFloat() * 360.0F, 0.0F);
            this.world.spawnEntity(var4);
        }
    }
}


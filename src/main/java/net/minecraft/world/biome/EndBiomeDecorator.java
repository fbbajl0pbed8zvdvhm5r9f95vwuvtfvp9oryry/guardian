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
            int var2 = this.field_4689 + this.random.nextInt(16) + 8;
            int var3 = this.field_4690 + this.random.nextInt(16) + 8;
            int var4 = this.world.method_3708(var2, var3);
            this.endStoneFillerFeature.method_4028(this.world, this.random, var2, var4, var3);
        }

        if (this.field_4689 == 0 && this.field_4690 == 0) {
            EnderDragonEntity var5 = new EnderDragonEntity(this.world);
            var5.refreshPositionAndAngles(0.0, 128.0, 0.0, this.random.nextFloat() * 360.0F, 0.0F);
            this.world.spawnEntity(var5);
        }
    }
}


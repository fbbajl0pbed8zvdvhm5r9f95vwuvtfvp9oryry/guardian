package net.minecraft.world.biome;

import net.minecraft.block.Block;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FillerBlockFeature;

public class EndBiomeDecorator extends BiomeDecorator {
    protected Feature endStoneFillerFeature = new FillerBlockFeature(Block.END_STONE.id);

    public EndBiomeDecorator(Biome var1) {
        super(var1);
    }

    @Override
    protected void method_3846() {
        this.generateOres();
        if (this.random.nextInt(5) == 0) {
            int var1 = this.field_4689 + this.random.nextInt(16) + 8;
            int var2 = this.field_4690 + this.random.nextInt(16) + 8;
            int var3 = this.world.method_3708(var1, var2);
            if (var3 > 0) {
            }

            this.endStoneFillerFeature.method_4028(this.world, this.random, var1, var3, var2);
        }

        if (this.field_4689 == 0 && this.field_4690 == 0) {
            EnderDragonEntity var4 = new EnderDragonEntity(this.world);
            var4.refreshPositionAndAngles(0.0, 128.0, 0.0, this.random.nextFloat() * 360.0F, 0.0F);
            this.world.spawnEntity(var4);
        }
    }
}


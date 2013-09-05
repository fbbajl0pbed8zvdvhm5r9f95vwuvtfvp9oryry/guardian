package net.minecraft.world.gen.feature.decorator;

import net.minecraft.block.Blocks;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.Feature;

public class EndIslandDecorator extends FeatureDecorator {
    protected Feature pillar = new EndPillarFeature(Blocks.END_STONE);

    @Override
    protected void decorate(Biome var1) {
        this.placeVeins();
        if (this.random.nextInt(5) == 0) {
            int var2 = this.x + this.random.nextInt(16) + 8;
            int var3 = this.z + this.random.nextInt(16) + 8;
            int var4 = this.world.getSurfaceHeight(var2, var3);
            this.pillar.place(this.world, this.random, var2, var4, var3);
        }

        if (this.x == 0 && this.z == 0) {
            EnderDragonEntity var5 = new EnderDragonEntity(this.world);
            var5.setPositionAndAngles(0.0, 128.0, 0.0, this.random.nextFloat() * 360.0F, 0.0F);
            this.world.addEntity(var5);
        }
    }
}


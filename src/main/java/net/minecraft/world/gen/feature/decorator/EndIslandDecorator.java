package net.minecraft.world.gen.feature.decorator;

import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.EndPillarFeature;
import net.minecraft.world.gen.feature.Feature;

public class EndIslandDecorator extends FeatureDecorator {
    protected Feature pillar = new EndPillarFeature(Block.END_STONE.id);

    public EndIslandDecorator(Biome var1) {
        super(var1);
    }

    @Override
    protected void decorate() {
        this.placeVeins();
        if (this.random.nextInt(5) == 0) {
            int var1 = this.x + this.random.nextInt(16) + 8;
            int var2 = this.z + this.random.nextInt(16) + 8;
            int var3 = this.world.getSurfaceHeight(var1, var2);
            if (var3 > 0) {
            }

            this.pillar.place(this.world, this.random, var1, var3, var2);
        }

        if (this.x == 0 && this.z == 0) {
            EnderDragonEntity var4 = new EnderDragonEntity(this.world);
            var4.setPositionAndAngles(0.0, 128.0, 0.0, this.random.nextFloat() * 360.0F, 0.0F);
            this.world.addEntity(var4);
        }
    }
}


package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;

@Environment(EnvType.CLIENT)
public class MagmaCubeModel extends Model {
    ModelPart[] slices = new ModelPart[8];
    ModelPart body;

    public MagmaCubeModel() {
        for (int var1 = 0; var1 < this.slices.length; var1++) {
            byte var2 = 0;
            int var3 = var1;
            if (var1 == 2) {
                var2 = 24;
                var3 = 10;
            } else if (var1 == 3) {
                var2 = 24;
                var3 = 19;
            }

            this.slices[var1] = new ModelPart(this, var2, var3);
            this.slices[var1].addBox(-4.0F, 16 + var1, -4.0F, 8, 1, 8);
        }

        this.body = new ModelPart(this, 0, 16);
        this.body.addBox(-2.0F, 18.0F, -2.0F, 4, 4, 4);
    }

    public int getVersion() {
        return 5;
    }

    @Override
    public void prepare(LivingEntity var1, float var2, float var3, float var4) {
        MagmaCubeEntity var5 = (MagmaCubeEntity)var1;
        float var6 = var5.lastStretch + (var5.stretch - var5.lastStretch) * var4;
        if (var6 < 0.0F) {
            var6 = 0.0F;
        }

        for (int var7 = 0; var7 < this.slices.length; var7++) {
            this.slices[var7].y = -(4 - var7) * var6 * 1.7F;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.body.render(var7);

        for (int var8 = 0; var8 < this.slices.length; var8++) {
            this.slices[var8].render(var7);
        }
    }
}


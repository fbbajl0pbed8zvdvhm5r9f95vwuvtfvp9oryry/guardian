package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SquidModel extends Model {
    ModelPart body;
    ModelPart[] tentacles = new ModelPart[8];

    public SquidModel() {
        byte var1 = -16;
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-6.0F, -8.0F, -6.0F, 12, 16, 12);
        this.body.y += 24 + var1;

        for (int var2 = 0; var2 < this.tentacles.length; var2++) {
            this.tentacles[var2] = new ModelPart(this, 48, 0);
            double var3 = var2 * Math.PI * 2.0 / this.tentacles.length;
            float var5 = (float)Math.cos(var3) * 5.0F;
            float var6 = (float)Math.sin(var3) * 5.0F;
            this.tentacles[var2].addBox(-1.0F, 0.0F, -1.0F, 2, 18, 2);
            this.tentacles[var2].x = var5;
            this.tentacles[var2].z = var6;
            this.tentacles[var2].y = 31 + var1;
            var3 = var2 * Math.PI * -2.0 / this.tentacles.length + (Math.PI / 2);
            this.tentacles[var2].rotationY = (float)var3;
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (ModelPart var11 : this.tentacles) {
            var11.rotationX = var3;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.body.render(var7);

        for (int var8 = 0; var8 < this.tentacles.length; var8++) {
            this.tentacles[var8].render(var7);
        }
    }
}


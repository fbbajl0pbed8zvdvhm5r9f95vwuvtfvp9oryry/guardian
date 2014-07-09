package net.minecraft.client.render.model.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class GhastModel extends Model {
    ModelPart body;
    ModelPart[] tentacles = new ModelPart[9];

    public GhastModel() {
        byte var1 = -16;
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
        this.body.y += 24 + var1;
        Random var2 = new Random(1660L);

        for (int var3 = 0; var3 < this.tentacles.length; var3++) {
            this.tentacles[var3] = new ModelPart(this, 0, 0);
            float var4 = ((var3 % 3 - var3 / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
            float var5 = (var3 / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
            int var6 = var2.nextInt(7) + 8;
            this.tentacles[var3].addBox(-1.0F, 0.0F, -1.0F, 2, var6, 2);
            this.tentacles[var3].x = var4;
            this.tentacles[var3].z = var5;
            this.tentacles[var3].y = 31 + var1;
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (int var8 = 0; var8 < this.tentacles.length; var8++) {
            this.tentacles[var8].rotationX = 0.2F * MathHelper.sin(var3 * 0.3F + var8) + 0.4F;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(0.0F, 0.6F, 0.0F);
        this.body.render(var7);

        for (ModelPart var11 : this.tentacles) {
            var11.render(var7);
        }

        GlStateManager.popMatrix();
    }
}


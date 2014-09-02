package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class GhastEntityModel extends EntityModel {
    ModelPart body;
    ModelPart[] tentacles = new ModelPart[9];

    public GhastEntityModel() {
        byte var1 = -16;
        this.body = new ModelPart(this, 0, 0);
        this.body.addCuboid(-8.0F, -8.0F, -8.0F, 16, 16, 16);
        this.body.pivotY += 24 + var1;
        Random var2 = new Random(1660L);

        for (int var3 = 0; var3 < this.tentacles.length; var3++) {
            this.tentacles[var3] = new ModelPart(this, 0, 0);
            float var4 = ((var3 % 3 - var3 / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
            float var5 = (var3 / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
            int var6 = var2.nextInt(7) + 8;
            this.tentacles[var3].addCuboid(-1.0F, 0.0F, -1.0F, 2, var6, 2);
            this.tentacles[var3].pivotX = var4;
            this.tentacles[var3].pivotZ = var5;
            this.tentacles[var3].pivotY = 31 + var1;
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (int var8 = 0; var8 < this.tentacles.length; var8++) {
            this.tentacles[var8].posX = 0.2F * MathHelper.sin(var3 * 0.3F + var8) + 0.4F;
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, 0.6F, 0.0F);
        this.body.render(var7);

        for (ModelPart var11 : this.tentacles) {
            var11.render(var7);
        }

        GlStateManager.popMatrix();
    }
}


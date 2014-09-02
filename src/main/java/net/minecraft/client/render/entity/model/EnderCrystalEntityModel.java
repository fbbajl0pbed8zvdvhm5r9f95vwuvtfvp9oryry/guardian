package net.minecraft.client.render.entity.model;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EnderCrystalEntityModel extends EntityModel {
    private ModelPart core;
    private ModelPart frame = new ModelPart(this, "glass");
    private ModelPart bottom;

    public EnderCrystalEntityModel(float var1, boolean var2) {
        this.frame.setTextureOffset(0, 0).addCuboid(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.core = new ModelPart(this, "cube");
        this.core.setTextureOffset(32, 0).addCuboid(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        if (var2) {
            this.bottom = new ModelPart(this, "base");
            this.bottom.setTextureOffset(0, 16).addCuboid(-6.0F, 0.0F, -6.0F, 12, 4, 12);
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        GlStateManager.pushMatrix();
        GlStateManager.scale(2.0F, 2.0F, 2.0F);
        GlStateManager.translate(0.0F, -0.5F, 0.0F);
        if (this.bottom != null) {
            this.bottom.render(var7);
        }

        GlStateManager.rotate(var3, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.8F + var4, 0.0F);
        GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
        this.frame.render(var7);
        float var8 = 0.875F;
        GlStateManager.scale(var8, var8, var8);
        GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.rotate(var3, 0.0F, 1.0F, 0.0F);
        this.frame.render(var7);
        GlStateManager.scale(var8, var8, var8);
        GlStateManager.rotate(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.rotate(var3, 0.0F, 1.0F, 0.0F);
        this.core.render(var7);
        GlStateManager.popMatrix();
    }
}


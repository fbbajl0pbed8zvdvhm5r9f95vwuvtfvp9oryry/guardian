package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EnderCrystalModel extends Model {
    private ModelPart cube;
    private ModelPart glass = new ModelPart(this, "glass");
    private ModelPart base;

    public EnderCrystalModel(float var1, boolean var2) {
        this.glass.setTextureCoords(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.cube = new ModelPart(this, "cube");
        this.cube.setTextureCoords(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        if (var2) {
            this.base = new ModelPart(this, "base");
            this.base.setTextureCoords(0, 16).addBox(-6.0F, 0.0F, -6.0F, 12, 4, 12);
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        GlStateManager.pushMatrix();
        GlStateManager.scalef(2.0F, 2.0F, 2.0F);
        GlStateManager.translatef(0.0F, -0.5F, 0.0F);
        if (this.base != null) {
            this.base.render(var7);
        }

        GlStateManager.rotatef(var3, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.8F + var4, 0.0F);
        GlStateManager.rotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        this.glass.render(var7);
        float var8 = 0.875F;
        GlStateManager.scalef(var8, var8, var8);
        GlStateManager.rotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.rotatef(var3, 0.0F, 1.0F, 0.0F);
        this.glass.render(var7);
        GlStateManager.scalef(var8, var8, var8);
        GlStateManager.rotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.rotatef(var3, 0.0F, 1.0F, 0.0F);
        this.cube.render(var7);
        GlStateManager.popMatrix();
    }
}


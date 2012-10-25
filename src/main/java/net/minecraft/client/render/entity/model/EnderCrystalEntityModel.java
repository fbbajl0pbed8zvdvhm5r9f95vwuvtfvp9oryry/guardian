package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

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
        GL11.glPushMatrix();
        GL11.glScalef(2.0F, 2.0F, 2.0F);
        GL11.glTranslatef(0.0F, -0.5F, 0.0F);
        if (this.bottom != null) {
            this.bottom.render(var7);
        }

        GL11.glRotatef(var3, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.8F + var4, 0.0F);
        GL11.glRotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        this.frame.render(var7);
        float var8 = 0.875F;
        GL11.glScalef(var8, var8, var8);
        GL11.glRotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        GL11.glRotatef(var3, 0.0F, 1.0F, 0.0F);
        this.frame.render(var7);
        GL11.glScalef(var8, var8, var8);
        GL11.glRotatef(60.0F, 0.7071F, 0.0F, 0.7071F);
        GL11.glRotatef(var3, 0.0F, 1.0F, 0.0F);
        this.core.render(var7);
        GL11.glPopMatrix();
    }
}


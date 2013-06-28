package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class LeashEntityModel extends EntityModel {
    public ModelPart field_6395;

    public LeashEntityModel() {
        this(0, 0, 32, 32);
    }

    public LeashEntityModel(int var1, int var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.field_6395 = new ModelPart(this, var1, var2);
        this.field_6395.addCuboid(-3.0F, -6.0F, -3.0F, 6, 8, 6, 0.0F);
        this.field_6395.setPivot(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_6395.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.field_6395.posY = var4 / (180.0F / (float)Math.PI);
        this.field_6395.posX = var5 / (180.0F / (float)Math.PI);
    }
}


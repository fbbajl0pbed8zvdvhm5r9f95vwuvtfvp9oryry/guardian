package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SkullEntityModel extends EntityModel {
    public ModelPart field_5131;

    public SkullEntityModel() {
        this(0, 35, 64, 64);
    }

    public SkullEntityModel(int var1, int var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.field_5131 = new ModelPart(this, var1, var2);
        this.field_5131.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.field_5131.setPivot(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_5131.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.field_5131.posY = var4 / (180.0F / (float)Math.PI);
        this.field_5131.posX = var5 / (180.0F / (float)Math.PI);
    }
}


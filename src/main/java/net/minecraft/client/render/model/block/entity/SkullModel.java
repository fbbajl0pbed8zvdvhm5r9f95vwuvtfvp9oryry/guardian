package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class SkullModel extends Model {
    public ModelPart skull;

    public SkullModel() {
        this(0, 35, 64, 64);
    }

    public SkullModel(int var1, int var2, int var3, int var4) {
        this.textureWidth = var3;
        this.textureHeight = var4;
        this.skull = new ModelPart(this, var1, var2);
        this.skull.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 0.0F);
        this.skull.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        this.skull.render(var7);
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setupAnimation(var1, var2, var3, var4, var5, var6, var7);
        this.skull.rotationY = var4 / (180.0F / (float)Math.PI);
        this.skull.rotationX = var5 / (180.0F / (float)Math.PI);
    }
}


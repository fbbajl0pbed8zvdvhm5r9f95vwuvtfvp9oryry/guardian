package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ChickenEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/chicken.png");

    public ChickenEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(ChickenEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(ChickenEntity var1) {
        return TEXTURE;
    }

    protected float method_5783(ChickenEntity var1, float var2) {
        float var3 = var1.prevFlapProgress + (var1.flapProgress - var1.prevFlapProgress) * var2;
        float var4 = var1.prevMaxWingDeviation + (var1.maxWingDeviation - var1.prevMaxWingDeviation) * var2;
        return (MathHelper.sin(var3) + 1.0F) * var4;
    }
}


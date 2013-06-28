package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SquidEntityRenderer extends MobEntityRenderer {
    private static final Identifier SQUID_TEX = new Identifier("textures/entity/squid.png");

    public SquidEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(SquidEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(SquidEntity var1) {
        return SQUID_TEX;
    }

    protected void method_5777(SquidEntity var1, float var2, float var3, float var4) {
        float var5 = var1.prevTiltAngle + (var1.tiltAngle - var1.prevTiltAngle) * var4;
        float var6 = var1.prevRollAngle + (var1.rollAngle - var1.prevRollAngle) * var4;
        GL11.glTranslatef(0.0F, 0.5F, 0.0F);
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var5, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, -1.2F, 0.0F);
    }

    protected float method_5783(SquidEntity var1, float var2) {
        return var1.prevTentacleAngle + (var1.tentacleAngle - var1.prevTentacleAngle) * var2;
    }
}


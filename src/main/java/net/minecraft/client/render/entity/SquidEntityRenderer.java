package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SquidEntityRenderer extends MobEntityRenderer {
    private static final Identifier SQUID_TEX = new Identifier("textures/entity/squid.png");

    public SquidEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
    }

    protected Identifier getTexture(SquidEntity var1) {
        return SQUID_TEX;
    }

    protected void method_5777(SquidEntity var1, float var2, float var3, float var4) {
        float var5 = var1.prevTiltAngle + (var1.tiltAngle - var1.prevTiltAngle) * var4;
        float var6 = var1.prevRollAngle + (var1.rollAngle - var1.prevRollAngle) * var4;
        GlStateManager.translate(0.0F, 0.5F, 0.0F);
        GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var5, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(var6, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, -1.2F, 0.0F);
    }

    protected float method_5783(SquidEntity var1, float var2) {
        return var1.prevTentacleAngle + (var1.tentacleAngle - var1.prevTentacleAngle) * var2;
    }
}


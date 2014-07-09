package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SquidRenderer extends MobRenderer {
    private static final Identifier SQUID_LOCATION = new Identifier("textures/entity/squid.png");

    public SquidRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected Identifier getTextureLocation(SquidEntity var1) {
        return SQUID_LOCATION;
    }

    protected void applyRotation(SquidEntity var1, float var2, float var3, float var4) {
        float var5 = var1.lastBodyPitch + (var1.bodyPitch - var1.lastBodyPitch) * var4;
        float var6 = var1.lastBodyRoll + (var1.bodyRoll - var1.lastBodyRoll) * var4;
        GlStateManager.translatef(0.0F, 0.5F, 0.0F);
        GlStateManager.rotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(var5, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(var6, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(0.0F, -1.2F, 0.0F);
    }

    protected float getBob(SquidEntity var1, float var2) {
        return var1.lastTentacleRotation + (var1.tentacleRotation - var1.lastTentacleRotation) * var2;
    }
}


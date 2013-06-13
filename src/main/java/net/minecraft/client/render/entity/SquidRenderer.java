package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.water.SquidEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SquidRenderer extends MobRenderer {
    private static final Identifier SQUID_LOCATION = new Identifier("textures/entity/squid.png");

    public SquidRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(SquidEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(SquidEntity var1) {
        return SQUID_LOCATION;
    }

    protected void applyRotation(SquidEntity var1, float var2, float var3, float var4) {
        float var5 = var1.lastBodyPitch + (var1.bodyPitch - var1.lastBodyPitch) * var4;
        float var6 = var1.lastBodyRoll + (var1.bodyRoll - var1.lastBodyRoll) * var4;
        GL11.glTranslatef(0.0F, 0.5F, 0.0F);
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var5, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(var6, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(0.0F, -1.2F, 0.0F);
    }

    protected float getBob(SquidEntity var1, float var2) {
        return var1.lastTentacleRotation + (var1.tentacleRotation - var1.lastTentacleRotation) * var2;
    }
}


package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AreaEffectCloudEntityRenderer extends EntityRenderer {
    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        method_1527(var1.boundingBox, var2 - var1.prevTickX, var4 - var1.prevTickY, var6 - var1.prevTickZ);
        GL11.glPopMatrix();
    }

    @Override
    protected Identifier getTexture(Entity var1) {
        return null;
    }
}


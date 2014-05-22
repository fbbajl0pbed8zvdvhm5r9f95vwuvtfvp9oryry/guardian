package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DefaultRenderer extends EntityRenderer {
    public DefaultRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        renderShape(var1.getShape(), var2 - var1.prevX, var4 - var1.prevY, var6 - var1.prevZ);
        GL11.glPopMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    @Override
    protected Identifier getTextureLocation(Entity var1) {
        return null;
    }
}


package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class AreaEffectCloudEntityRenderer extends EntityRenderer {
    public AreaEffectCloudEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    @Override
    public void render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        method_1527(var1.getBoundingBox(), var2 - var1.prevTickX, var4 - var1.prevTickY, var6 - var1.prevTickZ);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    @Override
    protected Identifier getTexture(Entity var1) {
        return null;
    }
}


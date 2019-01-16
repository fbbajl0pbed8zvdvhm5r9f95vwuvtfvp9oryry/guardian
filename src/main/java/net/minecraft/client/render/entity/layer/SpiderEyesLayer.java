package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.model.entity.SpiderModel;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderEyesLayer<T extends Entity, M extends SpiderModel<T>> extends EntityRenderLayer<T, M> {
    private static final Identifier SPIDER_EYES_LOCATION = new Identifier("textures/entity/spider_eyes.png");

    public SpiderEyesLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k, float l) {
        this.bindTexture(SPIDER_EYES_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        if (entity.isInvisible()) {
            GlStateManager.depthMask(false);
        } else {
            GlStateManager.depthMask(true);
        }

        int m = 61680;
        int n = m % 65536;
        int o = m / 65536;
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, n, o);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        gameRenderer.resetFogColor(true);
        this.getModel().render(entity, f, g, i, j, k, l);
        gameRenderer.resetFogColor(false);
        m = entity.getLightLevel();
        n = m % 65536;
        o = m / 65536;
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, n, o);
        this.setLightColor(entity);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


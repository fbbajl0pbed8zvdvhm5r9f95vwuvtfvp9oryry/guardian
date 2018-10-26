package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.SpiderRenderer;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderEyesLayer<T extends SpiderEntity> implements EntityRenderLayer<T> {
    private static final Identifier SPIDER_EYES_LOCATION = new Identifier("textures/entity/spider_eyes.png");
    private final SpiderRenderer<T> parent;

    public SpiderEyesLayer(SpiderRenderer<T> spiderRenderer) {
        this.parent = spiderRenderer;
    }

    public void render(T spiderEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.parent.bindTexture(SPIDER_EYES_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        if (spiderEntity.isInvisible()) {
            GlStateManager.depthMask(false);
        } else {
            GlStateManager.depthMask(true);
        }

        int m = 61680;
        int n = m % 65536;
        int o = m / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, n, o);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().gameRenderer.resetFogColor(true);
        this.parent.getModel().render(spiderEntity, f, g, i, j, k, l);
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
        m = spiderEntity.getLightLevel();
        n = m % 65536;
        o = m / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, n, o);
        this.parent.setLightColor(spiderEntity);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


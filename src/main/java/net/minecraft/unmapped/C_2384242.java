package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.PhantomRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_2384242 implements EntityRenderLayer<PhantomEntity> {
    private static final Identifier f_9116554 = new Identifier("textures/entity/phantom_eyes.png");
    private final PhantomRenderer f_1320469;

    public C_2384242(PhantomRenderer phantomRenderer) {
        this.f_1320469 = phantomRenderer;
    }

    public void render(PhantomEntity phantomEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.f_1320469.bindTexture(f_9116554);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(!phantomEntity.isInvisible());
        int m = 61680;
        int n = 61680;
        int o = 0;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, 61680.0F, 0.0F);
        GlStateManager.enableLighting();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().gameRenderer.resetFogColor(true);
        this.f_1320469.getModel().render(phantomEntity, f, g, i, j, k, l);
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
        this.f_1320469.setLightColor(phantomEntity);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


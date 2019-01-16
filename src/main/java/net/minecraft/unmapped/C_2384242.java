package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_2384242<T extends Entity> extends EntityRenderLayer<T, C_3470630<T>> {
    private static final Identifier f_9116554 = new Identifier("textures/entity/phantom_eyes.png");

    public C_2384242(EntityRenderLayerParent<T, C_3470630<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k, float l) {
        this.bindTexture(f_9116554);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(!entity.isInvisible());
        int m = 61680;
        int n = 61680;
        int o = 0;
        GLX.glMultiTexCoord2f(GLX.GL_TEXTURE1, 61680.0F, 0.0F);
        GlStateManager.enableLighting();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        gameRenderer.resetFogColor(true);
        this.getModel().render(entity, f, g, i, j, k, l);
        gameRenderer.resetFogColor(false);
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


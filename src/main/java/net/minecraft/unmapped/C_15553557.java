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
public class C_15553557<T extends Entity> extends EntityRenderLayer<T, C_58555521<T>> {
    private static final Identifier f_16325707 = new Identifier("textures/entity/phantom_eyes.png");

    public C_15553557(EntityRenderLayerParent<T, C_58555521<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k, float l) {
        this.bindTexture(f_16325707);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaFunc();
        GlStateManager.blendFactor(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(!entity.isInvisible());
        int m = 61680;
        int n = 61680;
        int o = 0;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, 61680.0F, 0.0F);
        GlStateManager.enableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        gameRenderer.resetFogColor(true);
        this.getModel().render(entity, f, g, i, j, k, l);
        gameRenderer.resetFogColor(false);
        this.setLightColor(entity);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaFunc();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EndermanRenderer;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndermanEyesLayer implements EntityRenderLayer<EndermanEntity> {
    private static final Identifier ENDERMAN_EYES_LOCATION = new Identifier("textures/entity/enderman/enderman_eyes.png");
    private final EndermanRenderer parent;

    public EndermanEyesLayer(EndermanRenderer endermanRenderer) {
        this.parent = endermanRenderer;
    }

    public void render(EndermanEntity endermanEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.parent.bindTexture(ENDERMAN_EYES_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaFunc();
        GlStateManager.blendFactor(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(!endermanEntity.isInvisible());
        int m = 61680;
        int n = 61680;
        int o = 0;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, 61680.0F, 0.0F);
        GlStateManager.enableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Minecraft.getInstance().gameRenderer.resetFogColor(true);
        this.parent.getModel().render(endermanEntity, f, g, i, j, k, l);
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
        this.parent.setLightColor(endermanEntity);
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaFunc();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


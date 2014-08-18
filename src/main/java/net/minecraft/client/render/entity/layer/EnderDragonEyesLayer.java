package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EnderDragonRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EnderDragonEyesLayer implements EntityRenderLayer {
    private static final Identifier DRAGON_EYES_LOCATION = new Identifier("textures/entity/enderdragon/dragon_eyes.png");
    private final EnderDragonRenderer parent;

    public EnderDragonEyesLayer(EnderDragonRenderer var1) {
        this.parent = var1;
    }

    public void render(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.parent.bindTexture(DRAGON_EYES_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(1, 1);
        GlStateManager.disableLighting();
        GlStateManager.depthFunc(514);
        char var9 = '\uf0f0';
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var10 / 1.0F, var11 / 1.0F);
        GlStateManager.enableLighting();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.parent.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        this.parent.setLightColor(var1, var4);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.depthFunc(515);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


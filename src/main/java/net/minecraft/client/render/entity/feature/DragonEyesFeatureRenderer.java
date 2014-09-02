package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EnderDragonEntityRenderer;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DragonEyesFeatureRenderer implements FeatureRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/enderdragon/dragon_eyes.png");
    private final EnderDragonEntityRenderer dragonRenderer;

    public DragonEyesFeatureRenderer(EnderDragonEntityRenderer var1) {
        this.dragonRenderer = var1;
    }

    public void render(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.dragonRenderer.bindTexture(TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(1, 1);
        GlStateManager.disableLighting();
        GlStateManager.depthFunc(514);
        char var9 = '\uf0f0';
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var10 / 1.0F, var11 / 1.0F);
        GlStateManager.enableLighting();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.dragonRenderer.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        this.dragonRenderer.method_10261(var1, var4);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.depthFunc(515);
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}


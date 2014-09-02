package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderEyesFeatureRenderer implements FeatureRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/spider_eyes.png");
    private final SpiderEntityRenderer spiderRenderer;

    public SpiderEyesFeatureRenderer(SpiderEntityRenderer var1) {
        this.spiderRenderer = var1;
    }

    public void render(SpiderEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.spiderRenderer.bindTexture(TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.blendFunc(1, 1);
        if (var1.isInvisible()) {
            GlStateManager.depthMask(false);
        } else {
            GlStateManager.depthMask(true);
        }

        int var9 = 61680;
        int var10 = var9 % 65536;
        int var11 = var9 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var10 / 1.0F, var11 / 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.spiderRenderer.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        var9 = var1.getLightmapCoordinates(var4);
        var10 = var9 % 65536;
        var11 = var9 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var10 / 1.0F, var11 / 1.0F);
        this.spiderRenderer.method_10261(var1, var4);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}


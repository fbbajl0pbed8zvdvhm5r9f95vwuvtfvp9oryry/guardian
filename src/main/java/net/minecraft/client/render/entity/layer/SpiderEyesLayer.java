package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SpiderRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderEyesLayer implements EntityRenderLayer {
    private static final Identifier SPIDER_EYES_LOCATION = new Identifier("textures/entity/spider_eyes.png");
    private final SpiderRenderer parent;

    public SpiderEyesLayer(SpiderRenderer var1) {
        this.parent = var1;
    }

    public void render(SpiderEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.parent.bindTexture(SPIDER_EYES_LOCATION);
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
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var10 / 1.0F, var11 / 1.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.parent.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        var9 = var1.getLightLevel(var4);
        var10 = var9 % 65536;
        var11 = var9 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var10 / 1.0F, var11 / 1.0F);
        this.parent.setLightColor(var1, var4);
        GlStateManager.disableBlend();
        GlStateManager.enableAlphaTest();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}


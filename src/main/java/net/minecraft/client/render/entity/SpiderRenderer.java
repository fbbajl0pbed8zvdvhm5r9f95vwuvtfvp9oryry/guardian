package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SpiderModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SpiderRenderer extends MobRenderer {
    private static final Identifier SPIDER_EYES_LOCATION = new Identifier("textures/entity/spider_eyes.png");
    private static final Identifier SPIDER_LOCATION = new Identifier("textures/entity/spider/spider.png");

    public SpiderRenderer() {
        super(new SpiderModel(), 1.0F);
        this.setDecorationModel(new SpiderModel());
    }

    protected float getDeathYaw(SpiderEntity var1) {
        return 180.0F;
    }

    protected int bindTexture(SpiderEntity var1, int var2, float var3) {
        if (var2 != 0) {
            return -1;
        }

        this.bindTexture(SPIDER_EYES_LOCATION);
        float var4 = 1.0F;
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        if (var1.isInvisible()) {
            GL11.glDepthMask(false);
        } else {
            GL11.glDepthMask(true);
        }

        char var5 = '\uf0f0';
        int var6 = var5 % 65536;
        int var7 = var5 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }

    protected Identifier getTextureLocation(SpiderEntity var1) {
        return SPIDER_LOCATION;
    }
}


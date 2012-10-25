package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.entity.mob.SpiderEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SpiderEntityRenderer extends MobEntityRenderer {
    public SpiderEntityRenderer() {
        super(new SpiderEntityModel(), 1.0F);
        this.method_1556(new SpiderEntityModel());
    }

    protected float method_1596(SpiderEntity var1) {
        return 180.0F;
    }

    protected int method_1598(SpiderEntity var1, int var2, float var3) {
        if (var2 != 0) {
            return -1;
        }

        this.method_1529("/mob/spider_eyes.png");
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
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }

    protected void method_1597(SpiderEntity var1, float var2) {
        float var3 = var1.method_3101();
        GL11.glScalef(var3, var3, var3);
    }
}


package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CreeperEntityRenderer extends MobEntityRenderer {
    private EntityModel field_2086 = new CreeperEntityModel(2.0F);

    public CreeperEntityRenderer() {
        super(new CreeperEntityModel(), 0.5F);
    }

    protected void method_1503(CreeperEntity var1, float var2) {
        CreeperEntity var3 = var1;
        float var4 = var3.getClientFuseTime(var2);
        float var5 = 1.0F + MathHelper.sin(var4 * 100.0F) * var4 * 0.01F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        var4 *= var4;
        var4 *= var4;
        float var6 = (1.0F + var4 * 0.4F) * var5;
        float var7 = (1.0F + var4 * 0.1F) / var5;
        GL11.glScalef(var6, var7, var6);
    }

    protected int method_1504(CreeperEntity var1, float var2, float var3) {
        CreeperEntity var4 = var1;
        float var5 = var4.getClientFuseTime(var3);
        if ((int)(var5 * 10.0F) % 2 == 0) {
            return 0;
        }

        int var6 = (int)(var5 * 0.2F * 255.0F);
        if (var6 < 0) {
            var6 = 0;
        }

        if (var6 > 255) {
            var6 = 255;
        }

        short var7 = 255;
        short var8 = 255;
        short var9 = 255;
        return var6 << 24 | var7 << 16 | var8 << 8 | var9;
    }

    protected int method_1505(CreeperEntity var1, int var2, float var3) {
        if (var1.method_3074()) {
            if (var1.isInvisible()) {
                GL11.glDepthMask(false);
            } else {
                GL11.glDepthMask(true);
            }

            if (var2 == 1) {
                float var4 = var1.ticksAlive + var3;
                this.method_1529("/armor/power.png");
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                float var5 = var4 * 0.01F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.method_1556(this.field_2086);
                GL11.glMatrixMode(5888);
                GL11.glEnable(3042);
                float var7 = 0.5F;
                GL11.glColor4f(var7, var7, var7, 1.0F);
                GL11.glDisable(2896);
                GL11.glBlendFunc(1, 1);
                return 1;
            }

            if (var2 == 2) {
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glEnable(2896);
                GL11.glDisable(3042);
            }
        }

        return -1;
    }

    protected int method_1506(CreeperEntity var1, int var2, float var3) {
        return -1;
    }
}


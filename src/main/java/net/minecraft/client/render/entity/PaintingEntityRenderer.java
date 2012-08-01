package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.decoration.painting.Painting;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PaintingEntityRenderer extends EntityRenderer {
    private Random field_2132 = new Random();

    public void render(PaintingEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.field_2132.setSeed(187L);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glRotatef(var8, 0.0F, 1.0F, 0.0F);
        GL11.glEnable(32826);
        this.method_1529("/art/kz.png");
        Painting var10 = var1.field_3380;
        float var11 = 0.0625F;
        GL11.glScalef(var11, var11, var11);
        this.method_1577(var1, var10.offsetX, var10.offsetY, var10.width, var10.height);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
    }

    private void method_1577(PaintingEntity var1, int var2, int var3, int var4, int var5) {
        float var6 = -var2 / 2.0F;
        float var7 = -var3 / 2.0F;
        float var8 = -0.5F;
        float var9 = 0.5F;

        for (int var10 = 0; var10 < var2 / 16; var10++) {
            for (int var11 = 0; var11 < var3 / 16; var11++) {
                float var12 = var6 + (var10 + 1) * 16;
                float var13 = var6 + var10 * 16;
                float var14 = var7 + (var11 + 1) * 16;
                float var15 = var7 + var11 * 16;
                this.method_1576(var1, (var12 + var13) / 2.0F, (var14 + var15) / 2.0F);
                float var16 = (var4 + var2 - var10 * 16) / 256.0F;
                float var17 = (var4 + var2 - (var10 + 1) * 16) / 256.0F;
                float var18 = (var5 + var3 - var11 * 16) / 256.0F;
                float var19 = (var5 + var3 - (var11 + 1) * 16) / 256.0F;
                float var20 = 0.75F;
                float var21 = 0.8125F;
                float var22 = 0.0F;
                float var23 = 0.0625F;
                float var24 = 0.75F;
                float var25 = 0.8125F;
                float var26 = 0.001953125F;
                float var27 = 0.001953125F;
                float var28 = 0.7519531F;
                float var29 = 0.7519531F;
                float var30 = 0.0F;
                float var31 = 0.0625F;
                Tessellator var32 = Tessellator.INSTANCE;
                var32.begin();
                var32.normal(0.0F, 0.0F, -1.0F);
                var32.vertex(var12, var15, var8, var17, var18);
                var32.vertex(var13, var15, var8, var16, var18);
                var32.vertex(var13, var14, var8, var16, var19);
                var32.vertex(var12, var14, var8, var17, var19);
                var32.normal(0.0F, 0.0F, 1.0F);
                var32.vertex(var12, var14, var9, var20, var22);
                var32.vertex(var13, var14, var9, var21, var22);
                var32.vertex(var13, var15, var9, var21, var23);
                var32.vertex(var12, var15, var9, var20, var23);
                var32.normal(0.0F, 1.0F, 0.0F);
                var32.vertex(var12, var14, var8, var24, var26);
                var32.vertex(var13, var14, var8, var25, var26);
                var32.vertex(var13, var14, var9, var25, var27);
                var32.vertex(var12, var14, var9, var24, var27);
                var32.normal(0.0F, -1.0F, 0.0F);
                var32.vertex(var12, var15, var9, var24, var26);
                var32.vertex(var13, var15, var9, var25, var26);
                var32.vertex(var13, var15, var8, var25, var27);
                var32.vertex(var12, var15, var8, var24, var27);
                var32.normal(-1.0F, 0.0F, 0.0F);
                var32.vertex(var12, var14, var9, var29, var30);
                var32.vertex(var12, var15, var9, var29, var31);
                var32.vertex(var12, var15, var8, var28, var31);
                var32.vertex(var12, var14, var8, var28, var30);
                var32.normal(1.0F, 0.0F, 0.0F);
                var32.vertex(var13, var14, var8, var29, var30);
                var32.vertex(var13, var15, var8, var29, var31);
                var32.vertex(var13, var15, var9, var28, var31);
                var32.vertex(var13, var14, var9, var28, var30);
                var32.end();
            }
        }
    }

    private void method_1576(PaintingEntity var1, float var2, float var3) {
        int var4 = MathHelper.floor(var1.x);
        int var5 = MathHelper.floor(var1.y + var3 / 16.0F);
        int var6 = MathHelper.floor(var1.z);
        if (var1.rotation == 0) {
            var4 = MathHelper.floor(var1.x + var2 / 16.0F);
        }

        if (var1.rotation == 1) {
            var6 = MathHelper.floor(var1.z - var2 / 16.0F);
        }

        if (var1.rotation == 2) {
            var4 = MathHelper.floor(var1.x - var2 / 16.0F);
        }

        if (var1.rotation == 3) {
            var6 = MathHelper.floor(var1.z + var2 / 16.0F);
        }

        int var7 = this.dispatcher.world.getLightmapCoordinates(var4, var5, var6, 0);
        int var8 = var7 % 65536;
        int var9 = var7 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var8, var9);
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
    }
}


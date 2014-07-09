package net.minecraft.client.render.block.entity;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.GlStateManager__TexGenMode;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndPortalRenderer extends BlockEntityRenderer {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Random RANDOM = new Random(31100L);
    FloatBuffer buffer = MemoryTracker.createFloatBuffer(16);

    public void render(EndPortalBlockEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = (float)this.dispatcher.cameraX;
        float var10 = (float)this.dispatcher.cameraY;
        float var11 = (float)this.dispatcher.cameraZ;
        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        float var12 = 0.75F;

        for (int var13 = 0; var13 < 16; var13++) {
            GlStateManager.pushMatrix();
            float var14 = 16 - var13;
            float var15 = 0.0625F;
            float var16 = 1.0F / (var14 + 1.0F);
            if (var13 == 0) {
                this.bindTexture(END_SKY_LOCATION);
                var16 = 0.1F;
                var14 = 65.0F;
                var15 = 0.125F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            }

            if (var13 >= 1) {
                this.bindTexture(END_PORTAL_LOCATION);
            }

            if (var13 == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(1, 1);
                var15 = 0.5F;
            }

            float var17 = (float)(-(var4 + var12));
            float var18 = var17 + (float)Camera.offset().y;
            float var19 = var17 + var14 + (float)Camera.offset().y;
            float var20 = var18 / var19;
            var20 = (float)(var4 + var12) + var20;
            GlStateManager.translatef(var9, var20, var11);
            GlStateManager.texGenMode(GlStateManager__TexGenMode.S, 9217);
            GlStateManager.texGenMode(GlStateManager__TexGenMode.T, 9217);
            GlStateManager.texGenMode(GlStateManager__TexGenMode.R, 9217);
            GlStateManager.texGenMode(GlStateManager__TexGenMode.Q, 9216);
            GlStateManager.texGenParam(GlStateManager__TexGenMode.S, 9473, this.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager__TexGenMode.T, 9473, this.getBuffer(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager__TexGenMode.R, 9473, this.getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
            GlStateManager.texGenParam(GlStateManager__TexGenMode.Q, 9474, this.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.enableTexGen(GlStateManager__TexGenMode.S);
            GlStateManager.enableTexGen(GlStateManager__TexGenMode.T);
            GlStateManager.enableTexGen(GlStateManager__TexGenMode.R);
            GlStateManager.enableTexGen(GlStateManager__TexGenMode.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, (float)(Minecraft.getTime() % 700000L) / 700000.0F, 0.0F);
            GlStateManager.scalef(var15, var15, var15);
            GlStateManager.translatef(0.5F, 0.5F, 0.0F);
            GlStateManager.rotatef((var13 * var13 * 4321 + var13 * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(-0.5F, -0.5F, 0.0F);
            GlStateManager.translatef(-var9, -var11, -var10);
            var18 = var17 + (float)Camera.offset().y;
            GlStateManager.translatef((float)Camera.offset().x * var14 / var18, (float)Camera.offset().z * var14 / var18, -var10);
            Tesselator var25 = Tesselator.getInstance();
            BufferBuilder var27 = var25.getBuffer();
            var27.begin();
            float var21 = RANDOM.nextFloat() * 0.5F + 0.1F;
            float var22 = RANDOM.nextFloat() * 0.5F + 0.4F;
            float var23 = RANDOM.nextFloat() * 0.5F + 0.5F;
            if (var13 == 0) {
                var23 = 1.0F;
                var22 = 1.0F;
                var21 = 1.0F;
            }

            var27.color(var21 * var16, var22 * var16, var23 * var16, 1.0F);
            var27.vertex(var2, var4 + var12, var6);
            var27.vertex(var2, var4 + var12, var6 + 1.0);
            var27.vertex(var2 + 1.0, var4 + var12, var6 + 1.0);
            var27.vertex(var2 + 1.0, var4 + var12, var6);
            var25.end();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }

        GlStateManager.disableBlend();
        GlStateManager.disableTexGen(GlStateManager__TexGenMode.S);
        GlStateManager.disableTexGen(GlStateManager__TexGenMode.T);
        GlStateManager.disableTexGen(GlStateManager__TexGenMode.R);
        GlStateManager.disableTexGen(GlStateManager__TexGenMode.Q);
        GlStateManager.enableLighting();
    }

    private FloatBuffer getBuffer(float var1, float var2, float var3, float var4) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(var1).put(var2).put(var3).put(var4);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }
}


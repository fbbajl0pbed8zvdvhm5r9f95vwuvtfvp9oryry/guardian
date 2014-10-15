package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2418;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class EndPortalBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier SKY_TEXTURE = new Identifier("textures/environment/end_sky.png");
    private static final Identifier PORTAL_TEXTURE = new Identifier("textures/entity/end_portal.png");
    private static final Random RANDOM = new Random(31100L);
    FloatBuffer buffer = GlAllocationUtils.allocateFloatBuffer(16);

    public void render(EndPortalBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        float var10 = (float)this.dispatcher.cameraX;
        float var11 = (float)this.dispatcher.cameraY;
        float var12 = (float)this.dispatcher.cameraZ;
        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        float var13 = 0.75F;

        for (int var14 = 0; var14 < 16; var14++) {
            GlStateManager.pushMatrix();
            float var15 = 16 - var14;
            float var16 = 0.0625F;
            float var17 = 1.0F / (var15 + 1.0F);
            if (var14 == 0) {
                this.bindTexture(SKY_TEXTURE);
                var17 = 0.1F;
                var15 = 65.0F;
                var16 = 0.125F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            }

            if (var14 >= 1) {
                this.bindTexture(PORTAL_TEXTURE);
            }

            if (var14 == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(1, 1);
                var16 = 0.5F;
            }

            float var18 = (float)(-(var4 + var13));
            float var19 = var18 + (float)Camera.getPosition().y;
            float var20 = var18 + var15 + (float)Camera.getPosition().y;
            float var21 = var19 / var20;
            var21 = (float)(var4 + var13) + var21;
            GlStateManager.translate(var10, var21, var12);
            GlStateManager.method_9808(class_2418.S, 9217);
            GlStateManager.method_9808(class_2418.T, 9217);
            GlStateManager.method_9808(class_2418.R, 9217);
            GlStateManager.method_9808(class_2418.Q, 9216);
            GlStateManager.method_9809(class_2418.S, 9473, this.createBuffer(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.method_9809(class_2418.T, 9473, this.createBuffer(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.method_9809(class_2418.R, 9473, this.createBuffer(0.0F, 0.0F, 0.0F, 1.0F));
            GlStateManager.method_9809(class_2418.Q, 9474, this.createBuffer(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.method_9807(class_2418.S);
            GlStateManager.method_9807(class_2418.T);
            GlStateManager.method_9807(class_2418.R);
            GlStateManager.method_9807(class_2418.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, (float)(MinecraftClient.getTime() % 700000L) / 700000.0F, 0.0F);
            GlStateManager.scale(var16, var16, var16);
            GlStateManager.translate(0.5F, 0.5F, 0.0F);
            GlStateManager.rotate((var14 * var14 * 4321 + var14 * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(-0.5F, -0.5F, 0.0F);
            GlStateManager.translate(-var10, -var12, -var11);
            var19 = var18 + (float)Camera.getPosition().y;
            GlStateManager.translate((float)Camera.getPosition().x * var15 / var19, (float)Camera.getPosition().z * var15 / var19, -var11);
            Tessellator var26 = Tessellator.getInstance();
            BufferBuilder var28 = var26.getBuffer();
            var28.method_21806();
            float var22 = RANDOM.nextFloat() * 0.5F + 0.1F;
            float var23 = RANDOM.nextFloat() * 0.5F + 0.4F;
            float var24 = RANDOM.nextFloat() * 0.5F + 0.5F;
            if (var14 == 0) {
                var24 = 1.0F;
                var23 = 1.0F;
                var22 = 1.0F;
            }

            var28.method_9731(var22 * var17, var23 * var17, var24 * var17, 1.0F);
            var28.method_9742(var2, var4 + var13, var6);
            var28.method_9742(var2, var4 + var13, var6 + 1.0);
            var28.method_9742(var2 + 1.0, var4 + var13, var6 + 1.0);
            var28.method_9742(var2 + 1.0, var4 + var13, var6);
            var26.method_9927();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(SKY_TEXTURE);
        }

        GlStateManager.disableBlend();
        GlStateManager.method_9821(class_2418.S);
        GlStateManager.method_9821(class_2418.T);
        GlStateManager.method_9821(class_2418.R);
        GlStateManager.method_9821(class_2418.Q);
        GlStateManager.enableLighting();
    }

    private FloatBuffer createBuffer(float var1, float var2, float var3, float var4) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(var1).put(var2).put(var3).put(var4);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }
}


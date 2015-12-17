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
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndPortalRenderer extends BlockEntityRenderer<EndPortalBlockEntity> {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Random RANDOM = new Random(31100L);
    FloatBuffer buffer = MemoryTracker.createFloatBuffer(16);

    public void render(EndPortalBlockEntity endPortalBlockEntity, double d, double e, double f, float g, int i) {
        float h = (float)this.dispatcher.cameraX;
        float j = (float)this.dispatcher.cameraY;
        float k = (float)this.dispatcher.cameraZ;
        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        float l = 0.75F;

        for (int m = 0; m < 16; m++) {
            GlStateManager.pushMatrix();
            float n = 16 - m;
            float o = 0.0625F;
            float p = 1.0F / (n + 1.0F);
            if (m == 0) {
                this.bindTexture(END_SKY_LOCATION);
                p = 0.1F;
                n = 65.0F;
                o = 0.125F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            }

            if (m >= 1) {
                this.bindTexture(END_PORTAL_LOCATION);
            }

            if (m == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
                o = 0.5F;
            }

            float q = (float)(-(e + l));
            float r = q + (float)Camera.offset().y;
            float s = q + n + (float)Camera.offset().y;
            float t = r / s;
            t = (float)(e + l) + t;
            GlStateManager.translatef(h, t, k);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.S, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.T, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.R, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.Q, 9216);
            GlStateManager.texGenParam(GlStateManager.TexGenMode.S, 9473, this.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.T, 9473, this.getBuffer(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.R, 9473, this.getBuffer(0.0F, 0.0F, 0.0F, 1.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.Q, 9474, this.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.S);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.T);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.R);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, (float)(Minecraft.getTime() % 700000L) / 700000.0F, 0.0F);
            GlStateManager.scalef(o, o, o);
            GlStateManager.translatef(0.5F, 0.5F, 0.0F);
            GlStateManager.rotatef((m * m * 4321 + m * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(-0.5F, -0.5F, 0.0F);
            GlStateManager.translatef(-h, -k, -j);
            r = q + (float)Camera.offset().y;
            GlStateManager.translatef((float)Camera.offset().x * n / r, (float)Camera.offset().z * n / r, -j);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            float v = (RANDOM.nextFloat() * 0.5F + 0.1F) * p;
            float w = (RANDOM.nextFloat() * 0.5F + 0.4F) * p;
            float x = (RANDOM.nextFloat() * 0.5F + 0.5F) * p;
            if (m == 0) {
                v = w = x = 1.0F * p;
            }

            bufferBuilder.vertex(d, e + l, f).color(v, w, x, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + l, f + 1.0).color(v, w, x, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + l, f + 1.0).color(v, w, x, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + l, f).color(v, w, x, 1.0F).nextVertex();
            tesselator.end();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(END_SKY_LOCATION);
        }

        GlStateManager.disableBlend();
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.S);
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.T);
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.R);
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.Q);
        GlStateManager.enableLighting();
    }

    private FloatBuffer getBuffer(float f, float g, float h, float i) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(f).put(g).put(h).put(i);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }
}


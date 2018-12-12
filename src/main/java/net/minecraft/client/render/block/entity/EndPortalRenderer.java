package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class EndPortalRenderer extends BlockEntityRenderer<EndPortalBlockEntity> {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Random RANDOM = new Random(31100L);
    private static final FloatBuffer MODELVIEW = MemoryTracker.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION = MemoryTracker.createFloatBuffer(16);
    private final FloatBuffer buffer = MemoryTracker.createFloatBuffer(16);

    public void render(EndPortalBlockEntity endPortalBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        GlStateManager.getFloat(2982, MODELVIEW);
        GlStateManager.getFloat(2983, PROJECTION);
        double h = d * d + e * e + f * f;
        int j = this.getPasses(h);
        float k = this.getOffset();
        boolean bl = false;
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;

        for (int l = 0; l < j; l++) {
            GlStateManager.pushMatrix();
            float m = 2.0F / (18 - l);
            if (l == 0) {
                this.bindTexture(END_SKY_LOCATION);
                m = 0.15F;
                GlStateManager.enableBlend();
                GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            }

            if (l >= 1) {
                this.bindTexture(END_PORTAL_LOCATION);
                bl = true;
                gameRenderer.resetFogColor(true);
            }

            if (l == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFactor(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            }

            GlStateManager.texGen(GlStateManager.TexGenMode.S, 9216);
            GlStateManager.texGen(GlStateManager.TexGenMode.T, 9216);
            GlStateManager.texGen(GlStateManager.TexGenMode.R, 9216);
            GlStateManager.texGen(GlStateManager.TexGenMode.S, 9474, this.getBuffer(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGen(GlStateManager.TexGenMode.T, 9474, this.getBuffer(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.texGen(GlStateManager.TexGenMode.R, 9474, this.getBuffer(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.enableTexGenMode(GlStateManager.TexGenMode.S);
            GlStateManager.enableTexGenMode(GlStateManager.TexGenMode.T);
            GlStateManager.enableTexGenMode(GlStateManager.TexGenMode.R);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.5F, 0.5F, 0.0F);
            GlStateManager.scale(0.5F, 0.5F, 1.0F);
            float n = l + 1;
            GlStateManager.translate(17.0F / n, (2.0F + n / 1.5F) * ((float)(Utils.getTimeMillis() % 800000L) / 800000.0F), 0.0F);
            GlStateManager.rotate((n * n * 4321.0F + n * 9.0F) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.scale(4.5F - n / 4.0F, 4.5F - n / 4.0F, 1.0F);
            GlStateManager.multMatrix(PROJECTION);
            GlStateManager.multMatrix(MODELVIEW);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            float o = (RANDOM.nextFloat() * 0.5F + 0.1F) * m;
            float p = (RANDOM.nextFloat() * 0.5F + 0.4F) * m;
            float q = (RANDOM.nextFloat() * 0.5F + 0.5F) * m;
            if (endPortalBlockEntity.shouldRenderFace(Direction.SOUTH)) {
                bufferBuilder.vertex(d, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(o, p, q, 1.0F).nextVertex();
            }

            if (endPortalBlockEntity.shouldRenderFace(Direction.NORTH)) {
                bufferBuilder.vertex(d, e + 1.0, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f).color(o, p, q, 1.0F).nextVertex();
            }

            if (endPortalBlockEntity.shouldRenderFace(Direction.EAST)) {
                bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(o, p, q, 1.0F).nextVertex();
            }

            if (endPortalBlockEntity.shouldRenderFace(Direction.WEST)) {
                bufferBuilder.vertex(d, e, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f).color(o, p, q, 1.0F).nextVertex();
            }

            if (endPortalBlockEntity.shouldRenderFace(Direction.DOWN)) {
                bufferBuilder.vertex(d, e, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f + 1.0).color(o, p, q, 1.0F).nextVertex();
            }

            if (endPortalBlockEntity.shouldRenderFace(Direction.UP)) {
                bufferBuilder.vertex(d, e + k, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + k, f + 1.0).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + k, f).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + k, f).color(o, p, q, 1.0F).nextVertex();
            }

            tessellator.end();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(END_SKY_LOCATION);
        }

        GlStateManager.disableBlend();
        GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.S);
        GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.T);
        GlStateManager.disableTexGenMode(GlStateManager.TexGenMode.R);
        GlStateManager.enableLighting();
        if (bl) {
            gameRenderer.resetFogColor(false);
        }
    }

    protected int getPasses(double d) {
        int i;
        if (d > 36864.0) {
            i = 1;
        } else if (d > 25600.0) {
            i = 3;
        } else if (d > 16384.0) {
            i = 5;
        } else if (d > 9216.0) {
            i = 7;
        } else if (d > 4096.0) {
            i = 9;
        } else if (d > 1024.0) {
            i = 11;
        } else if (d > 576.0) {
            i = 13;
        } else if (d > 256.0) {
            i = 14;
        } else {
            i = 15;
        }

        return i;
    }

    protected float getOffset() {
        return 0.75F;
    }

    private FloatBuffer getBuffer(float f, float g, float h, float i) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(f).put(g).put(h).put(i);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }
}


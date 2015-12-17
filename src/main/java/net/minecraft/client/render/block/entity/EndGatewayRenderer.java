package net.minecraft.client.render.block.entity;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EndGatewayRenderer extends BlockEntityRenderer<EndGatewayBlockEntity> {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Identifier END_GATEWAY_BEAM_LOCATION = new Identifier("textures/entity/end_gateway_beam.png");
    private static final Random RANDOM = new Random(31100L);
    private static final FloatBuffer MODELVIEW = MemoryTracker.createFloatBuffer(16);
    private static final FloatBuffer PROJECTION = MemoryTracker.createFloatBuffer(16);
    FloatBuffer buffer = MemoryTracker.createFloatBuffer(16);

    public void render(EndGatewayBlockEntity endGatewayBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.disableFog();
        if (endGatewayBlockEntity.isSpawning() || endGatewayBlockEntity.isOnCooldown()) {
            GlStateManager.alphaFunc(516, 0.1F);
            this.bindTexture(END_GATEWAY_BEAM_LOCATION);
            float h = endGatewayBlockEntity.isSpawning() ? endGatewayBlockEntity.getBeamAngleWhileSpawning() : endGatewayBlockEntity.getBeamAngle();
            double j = endGatewayBlockEntity.isSpawning() ? 256.0 - e : 25.0;
            h = MathHelper.sin(h * (float) Math.PI);
            int k = MathHelper.floor(h * j);
            float[] fs = SheepEntity.getColorRgb(endGatewayBlockEntity.isSpawning() ? DyeColor.MAGENTA : DyeColor.YELLOW);
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, k, fs, 0.15, 0.175);
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, -k, fs, 0.15, 0.175);
        }

        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        GlStateManager.getFloat(2982, MODELVIEW);
        GlStateManager.getFloat(2983, PROJECTION);
        double l = d * d + e * e + f * f;
        int m;
        if (l > 36864.0) {
            m = 2;
        } else if (l > 25600.0) {
            m = 4;
        } else if (l > 16384.0) {
            m = 6;
        } else if (l > 9216.0) {
            m = 8;
        } else if (l > 4096.0) {
            m = 10;
        } else if (l > 1024.0) {
            m = 12;
        } else if (l > 576.0) {
            m = 14;
        } else if (l > 256.0) {
            m = 15;
        } else {
            m = 16;
        }

        for (int v = 0; v < m; v++) {
            GlStateManager.pushMatrix();
            float w = 2.0F / (18 - v);
            if (v == 0) {
                this.bindTexture(END_SKY_LOCATION);
                w = 0.15F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            }

            if (v >= 1) {
                this.bindTexture(END_PORTAL_LOCATION);
            }

            if (v == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            }

            GlStateManager.texGenMode(GlStateManager.TexGenMode.S, 9216);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.T, 9216);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.R, 9216);
            GlStateManager.texGenParam(GlStateManager.TexGenMode.S, 9474, this.m_10422078(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.T, 9474, this.m_10422078(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.R, 9474, this.m_10422078(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.S);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.T);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.R);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.5F, 0.5F, 0.0F);
            GlStateManager.scalef(0.5F, 0.5F, 1.0F);
            float x = v + 1;
            GlStateManager.translatef(17.0F / x, (2.0F + x / 1.5F) * ((float)Minecraft.getTime() % 800000.0F / 800000.0F), 0.0F);
            GlStateManager.rotatef((x * x * 4321.0F + x * 9.0F) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.scalef(4.5F - x / 4.0F, 4.5F - x / 4.0F, 1.0F);
            GlStateManager.multMatrix(PROJECTION);
            GlStateManager.multMatrix(MODELVIEW);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            float y = (RANDOM.nextFloat() * 0.5F + 0.1F) * w;
            float z = (RANDOM.nextFloat() * 0.5F + 0.4F) * w;
            float ab = (RANDOM.nextFloat() * 0.5F + 0.5F) * w;
            if (v == 0) {
                y = z = ab = 1.0F * w;
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.SOUTH)) {
                bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.NORTH)) {
                bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.EAST)) {
                bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.WEST)) {
                bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.DOWN)) {
                bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            }

            if (endGatewayBlockEntity.shouldRenderFace(Direction.UP)) {
                bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
                bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            }

            tesselator.end();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.bindTexture(END_SKY_LOCATION);
        }

        GlStateManager.disableBlend();
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.S);
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.T);
        GlStateManager.disableTexGen(GlStateManager.TexGenMode.R);
        GlStateManager.enableLighting();
        GlStateManager.enableFog();
    }

    private FloatBuffer m_10422078(float f, float g, float h, float i) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(f).put(g).put(h).put(i);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }

    public boolean shouldRenderOffScreen(EndGatewayBlockEntity endGatewayBlockEntity) {
        return endGatewayBlockEntity.isSpawning() || endGatewayBlockEntity.isOnCooldown();
    }
}


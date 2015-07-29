package net.minecraft.client.render.block.entity;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EndGatewayRenderer extends BlockEntityRenderer<EndGatewayBlockEntity> {
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier END_PORTAL_LOCATION = new Identifier("textures/entity/end_portal.png");
    private static final Identifier END_GATEWAY_BEAM_LOCATION = new Identifier("textures/entity/end_gateway_beam.png");
    private static final Random RANDOM = new Random(31100L);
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
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, k, fs);
            BeaconRenderer.renderBeamSection(d, e, f, g, h, endGatewayBlockEntity.getWorld().getTime(), 0, -k, fs);
        }

        float l = (float)this.dispatcher.cameraX;
        float m = (float)this.dispatcher.cameraY;
        float n = (float)this.dispatcher.cameraZ;
        GlStateManager.disableLighting();
        RANDOM.setSeed(31100L);
        float o = 1.0F;

        for (int p = 0; p < 16; p++) {
            GlStateManager.pushMatrix();
            float q = 16 - p;
            float r = 0.0625F;
            float s = 1.0F / (q + 1.0F);
            if (p == 0) {
                this.bindTexture(END_SKY_LOCATION);
                s = 0.1F;
                q = 65.0F;
                r = 0.125F;
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
            }

            if (p >= 1) {
                this.bindTexture(END_PORTAL_LOCATION);
            }

            if (p == 1) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(1, 1);
                r = 0.5F;
            }

            float t = (float)(-(e + o));
            float u = t + (float)Camera.offset().y;
            float v = t + q + (float)Camera.offset().y;
            float w = u / v;
            w = (float)(e + o) + w;
            GlStateManager.translatef(l, w, n);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.S, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.T, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.R, 9217);
            GlStateManager.texGenMode(GlStateManager.TexGenMode.Q, 9216);
            GlStateManager.texGenParam(GlStateManager.TexGenMode.S, 9473, this.m_10422078(1.0F, 0.0F, 0.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.T, 9473, this.m_10422078(0.0F, 0.0F, 1.0F, 0.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.R, 9473, this.m_10422078(0.0F, 0.0F, 0.0F, 1.0F));
            GlStateManager.texGenParam(GlStateManager.TexGenMode.Q, 9474, this.m_10422078(0.0F, 1.0F, 0.0F, 0.0F));
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.S);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.T);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.R);
            GlStateManager.enableTexGen(GlStateManager.TexGenMode.Q);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, (float)(Minecraft.getTime() % 700000L) / 700000.0F, 0.0F);
            GlStateManager.scalef(r, r, r);
            GlStateManager.translatef(0.5F, 0.5F, 0.0F);
            GlStateManager.rotatef((p * p * 4321 + p * 9) * 2.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(-0.5F, -0.5F, 0.0F);
            GlStateManager.translatef(-l, -n, -m);
            u = t + (float)Camera.offset().y;
            GlStateManager.translatef((float)Camera.offset().x * q / u, (float)Camera.offset().z * q / u, -m);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            float y = (RANDOM.nextFloat() * 0.5F + 0.1F) * s;
            float z = (RANDOM.nextFloat() * 0.5F + 0.4F) * s;
            float ab = (RANDOM.nextFloat() * 0.5F + 0.5F) * s;
            if (p == 0) {
                y = z = ab = 1.0F * s;
            }

            bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f + 1.0).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
            bufferBuilder.vertex(d, e + 1.0, f).color(y, z, ab, 1.0F).nextVertex();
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
        GlStateManager.enableFog();
    }

    private FloatBuffer m_10422078(float f, float g, float h, float i) {
        ((Buffer)this.buffer).clear();
        this.buffer.put(f).put(g).put(h).put(i);
        ((Buffer)this.buffer).flip();
        return this.buffer;
    }

    public boolean shouldRenderOffScreen(EndGatewayBlockEntity endGatewayBlockEntity) {
        return endGatewayBlockEntity.isSpawning();
    }
}


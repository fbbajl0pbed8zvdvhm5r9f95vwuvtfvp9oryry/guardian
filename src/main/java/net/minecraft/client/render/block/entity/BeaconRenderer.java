package net.minecraft.client.render.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer<BeaconBlockEntity> {
    public static final Identifier BEACON_BEAM_LOCATION = new Identifier("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity beaconBlockEntity, double d, double e, double f, float g, int i) {
        this.renderBeam(d, e, f, g, beaconBlockEntity.getBeamAngle(), beaconBlockEntity.getBeamSections(), beaconBlockEntity.getWorld().getTime());
    }

    public void renderBeam(double d, double e, double f, double g, double h, List<BeaconBlockEntity.BeamSection> list, double i) {
        GlStateManager.alphaFunc(516, 0.1F);
        this.bindTexture(BEACON_BEAM_LOCATION);
        if (h > 0.0) {
            GlStateManager.disableFog();
            int j = 0;

            for (int k = 0; k < list.size(); k++) {
                BeaconBlockEntity.BeamSection beamSection = list.get(k);
                renderBeamSection(d, e, f, g, h, i, j, beamSection.getHeight(), beamSection.getColor());
                j += beamSection.getHeight();
            }

            GlStateManager.enableFog();
        }
    }

    public static void renderBeamSection(double d, double e, double f, double g, double h, double i, int j, int k, float[] fs) {
        renderBeamSection(d, e, f, g, h, i, j, k, fs, 0.2, 0.25);
    }

    public static void renderBeamSection(double d, double e, double f, double g, double h, double i, int j, int k, float[] fs, double l, double m) {
        int n = j + k;
        GlStateManager.texParameter(3553, 10242, 10497);
        GlStateManager.texParameter(3553, 10243, 10497);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        double o = i + g;
        double p = (k < 0 ? o : -o) * 1.0;
        double q = MathHelper.floorDiff(p * 0.2 - MathHelper.floor(p * 0.1));
        float r = fs[0];
        float s = fs[1];
        float t = fs[2];
        double u = o * 0.025 * -1.5;
        double v = 0.5 + Math.cos(u + (Math.PI * 3.0 / 4.0)) * l;
        double w = 0.5 + Math.sin(u + (Math.PI * 3.0 / 4.0)) * l;
        double x = 0.5 + Math.cos(u + (Math.PI / 4)) * l;
        double y = 0.5 + Math.sin(u + (Math.PI / 4)) * l;
        double z = 0.5 + Math.cos(u + (Math.PI * 5.0 / 4.0)) * l;
        double ab = 0.5 + Math.sin(u + (Math.PI * 5.0 / 4.0)) * l;
        double bb = 0.5 + Math.cos(u + (Math.PI * 7.0 / 4.0)) * l;
        double cb = 0.5 + Math.sin(u + (Math.PI * 7.0 / 4.0)) * l;
        double db = 0.0;
        double eb = 1.0;
        double fb = -1.0 + q;
        double gb = k * h * (0.5 / l) + fb;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(d + v, e + n, f + w).texture(1.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + v, e + j, f + w).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + x, e + j, f + y).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + x, e + n, f + y).texture(0.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + bb, e + n, f + cb).texture(1.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + bb, e + j, f + cb).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + z, e + j, f + ab).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + z, e + n, f + ab).texture(0.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + x, e + n, f + y).texture(1.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + x, e + j, f + y).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + bb, e + j, f + cb).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + bb, e + n, f + cb).texture(0.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + z, e + n, f + ab).texture(1.0, gb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + z, e + j, f + ab).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + v, e + j, f + w).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(d + v, e + n, f + w).texture(0.0, gb).color(r, s, t, 1.0F).nextVertex();
        tesselator.end();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.depthMask(false);
        u = 0.5 - m;
        v = 0.5 - m;
        w = 0.5 + m;
        x = 0.5 - m;
        y = 0.5 - m;
        z = 0.5 + m;
        ab = 0.5 + m;
        bb = 0.5 + m;
        cb = 0.0;
        db = 1.0;
        eb = -1.0 + q;
        fb = k * h + eb;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(d + u, e + n, f + v).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + u, e + j, f + v).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + w, e + j, f + x).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + w, e + n, f + x).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + ab, e + n, f + bb).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + ab, e + j, f + bb).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + y, e + j, f + z).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + y, e + n, f + z).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + w, e + n, f + x).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + w, e + j, f + x).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + ab, e + j, f + bb).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + ab, e + n, f + bb).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + y, e + n, f + z).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + y, e + j, f + z).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + u, e + j, f + v).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(d + u, e + n, f + v).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        tesselator.end();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture();
        GlStateManager.depthMask(true);
    }

    public boolean shouldRenderOffScreen(BeaconBlockEntity beaconBlockEntity) {
        return true;
    }
}


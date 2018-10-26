package net.minecraft.client.render.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer<BeaconBlockEntity> {
    private static final Identifier BEACON_BEAM_LOCATION = new Identifier("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity beaconBlockEntity, double d, double e, double f, float g, int i) {
        this.render(d, e, f, g, beaconBlockEntity.getBeamAngle(), beaconBlockEntity.getBeamSections(), beaconBlockEntity.getWorld().getTime());
    }

    private void render(double d, double e, double f, double g, double h, List<BeaconBlockEntity.BeamSection> list, long l) {
        GlStateManager.alphaFunc(516, 0.1F);
        this.bindTexture(BEACON_BEAM_LOCATION);
        if (h > 0.0) {
            GlStateManager.disableFog();
            int i = 0;

            for (int j = 0; j < list.size(); j++) {
                BeaconBlockEntity.BeamSection beamSection = list.get(j);
                renderSection(d, e, f, g, h, l, i, beamSection.getHeight(), beamSection.getColor());
                i += beamSection.getHeight();
            }

            GlStateManager.enableFog();
        }
    }

    private static void renderSection(double d, double e, double f, double g, double h, long l, int i, int j, float[] fs) {
        renderSection(d, e, f, g, h, l, i, j, fs, 0.2, 0.25);
    }

    public static void renderSection(double d, double e, double f, double g, double h, long l, int i, int j, float[] fs, double k, double m) {
        int n = i + j;
        GlStateManager.texParameter(3553, 10242, 10497);
        GlStateManager.texParameter(3553, 10243, 10497);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        GlStateManager.m_55305366();
        GlStateManager.m_89474766(d + 0.5, e, f + 0.5);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        double o = Math.floorMod(l, 40L) + g;
        double p = j < 0 ? o : -o;
        double q = MathHelper.fractionalPart(p * 0.2 - MathHelper.floor(p * 0.1));
        float r = fs[0];
        float s = fs[1];
        float t = fs[2];
        GlStateManager.m_55305366();
        GlStateManager.m_44797292(o * 2.25 - 45.0, 0.0, 1.0, 0.0);
        double u = 0.0;
        double v = k;
        double w = k;
        double x = 0.0;
        double y = -k;
        double z = 0.0;
        double ab = 0.0;
        double bb = -k;
        double cb = 0.0;
        double db = 1.0;
        double eb = -1.0 + q;
        double fb = j * h * (0.5 / k) + eb;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, n, v).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, i, v).texture(1.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(w, i, 0.0).texture(0.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(w, n, 0.0).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, n, bb).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, i, bb).texture(1.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(y, i, 0.0).texture(0.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(y, n, 0.0).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(w, n, 0.0).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(w, i, 0.0).texture(1.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, i, bb).texture(0.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, n, bb).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(y, n, 0.0).texture(1.0, fb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(y, i, 0.0).texture(1.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, i, v).texture(0.0, eb).color(r, s, t, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, n, v).texture(0.0, fb).color(r, s, t, 1.0F).nextVertex();
        tesselator.end();
        GlStateManager.m_23590488();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.depthMask(false);
        u = -m;
        v = -m;
        w = m;
        x = -m;
        y = -m;
        z = m;
        ab = m;
        bb = m;
        cb = 0.0;
        db = 1.0;
        eb = -1.0 + q;
        fb = j * h + eb;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(u, n, v).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(u, i, v).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(w, i, x).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(w, n, x).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(ab, n, bb).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(ab, i, bb).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(y, i, z).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(y, n, z).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(w, n, x).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(w, i, x).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(ab, i, bb).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(ab, n, bb).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(y, n, z).texture(1.0, fb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(y, i, z).texture(1.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(u, i, v).texture(0.0, eb).color(r, s, t, 0.125F).nextVertex();
        bufferBuilder.vertex(u, n, v).texture(0.0, fb).color(r, s, t, 0.125F).nextVertex();
        tesselator.end();
        GlStateManager.m_23590488();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture();
        GlStateManager.depthMask(true);
    }

    public boolean shouldRenderOffScreen(BeaconBlockEntity beaconBlockEntity) {
        return true;
    }
}


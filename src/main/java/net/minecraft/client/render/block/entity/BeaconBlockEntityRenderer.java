package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4239;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BeaconBlockEntityRenderer extends class_4239<BeaconBlockEntity> {
    private static final Identifier BEAM_TEXTURE = new Identifier("textures/entity/beacon_beam.png");

    public void method_10099(BeaconBlockEntity beaconBlockEntity, double d, double e, double f, float g, int i) {
        this.method_12408(
            d, e, f, g, beaconBlockEntity.getBeamSpeed(), beaconBlockEntity.getBeamSegments(), beaconBlockEntity.getEntityWorld().getLastUpdateTime()
        );
    }

    private void method_12408(double d, double e, double f, double g, double h, List<BeaconBlockEntity.BeamSegment> list, long l) {
        GlStateManager.alphaFunc(516, 0.1F);
        this.method_19327(BEAM_TEXTURE);
        if (h > 0.0) {
            GlStateManager.disableFog();
            int i = 0;

            for (int j = 0; j < list.size(); j++) {
                BeaconBlockEntity.BeamSegment beamSegment = list.get(j);
                method_12406(d, e, f, g, h, l, i, beamSegment.getHeight(), beamSegment.getColor());
                i += beamSegment.getHeight();
            }

            GlStateManager.enableFog();
        }
    }

    private static void method_12406(double d, double e, double f, double g, double h, long l, int i, int j, float[] fs) {
        method_12407(d, e, f, g, h, l, i, j, fs, 0.2, 0.25);
    }

    public static void method_12407(double d, double e, double f, double g, double h, long l, int i, int j, float[] fs, double k, double m) {
        int n = i + j;
        GlStateManager.method_12294(3553, 10242, 10497);
        GlStateManager.method_12294(3553, 10243, 10497);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
        GlStateManager.method_12288(
            GlStateManager.class_2870.SRC_ALPHA, GlStateManager.class_2866.ONE, GlStateManager.class_2870.ONE, GlStateManager.class_2866.ZERO
        );
        GlStateManager.pushMatrix();
        GlStateManager.translate(d + 0.5, e, f + 0.5);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double o = Math.floorMod(l, 40L) + g;
        double p = j < 0 ? o : -o;
        double q = MathHelper.fractionalPart(p * 0.2 - MathHelper.floor(p * 0.1));
        float r = fs[0];
        float s = fs[1];
        float t = fs[2];
        GlStateManager.pushMatrix();
        GlStateManager.method_19117(o * 2.25 - 45.0, 0.0, 1.0, 0.0);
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
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE_COLOR);
        bufferBuilder.vertex(0.0, n, v).texture(1.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, i, v).texture(1.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(w, i, 0.0).texture(0.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(w, n, 0.0).texture(0.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, n, bb).texture(1.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, i, bb).texture(1.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(y, i, 0.0).texture(0.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(y, n, 0.0).texture(0.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(w, n, 0.0).texture(1.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(w, i, 0.0).texture(1.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, i, bb).texture(0.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, n, bb).texture(0.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(y, n, 0.0).texture(1.0, fb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(y, i, 0.0).texture(1.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, i, v).texture(0.0, eb).color(r, s, t, 1.0F).next();
        bufferBuilder.vertex(0.0, n, v).texture(0.0, fb).color(r, s, t, 1.0F).next();
        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.enableBlend();
        GlStateManager.method_12288(
            GlStateManager.class_2870.SRC_ALPHA, GlStateManager.class_2866.ONE_MINUS_SRC_ALPHA, GlStateManager.class_2870.ONE, GlStateManager.class_2866.ZERO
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
        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE_COLOR);
        bufferBuilder.vertex(u, n, v).texture(1.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(u, i, v).texture(1.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(w, i, x).texture(0.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(w, n, x).texture(0.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(ab, n, bb).texture(1.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(ab, i, bb).texture(1.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(y, i, z).texture(0.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(y, n, z).texture(0.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(w, n, x).texture(1.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(w, i, x).texture(1.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(ab, i, bb).texture(0.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(ab, n, bb).texture(0.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(y, n, z).texture(1.0, fb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(y, i, z).texture(1.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(u, i, v).texture(0.0, eb).color(r, s, t, 0.125F).next();
        bufferBuilder.vertex(u, n, v).texture(0.0, fb).color(r, s, t, 0.125F).next();
        tessellator.draw();
        GlStateManager.popMatrix();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture();
        GlStateManager.depthMask(true);
    }

    public boolean method_12409(BeaconBlockEntity beaconBlockEntity) {
        return true;
    }
}


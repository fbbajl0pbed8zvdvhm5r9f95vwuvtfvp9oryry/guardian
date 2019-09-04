package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer<BeaconBlockEntity> {
    private static final ResourceLocation BEAM_LOCATION = new ResourceLocation("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity beaconBlockEntity, double d, double e, double f, float g, int i) {
        this.renderBeaconBeam(d, e, f, g, beaconBlockEntity.getBeamSections(), beaconBlockEntity.getLevel().getGameTime());
    }

    private void renderBeaconBeam(double d, double e, double f, double g, List<BeaconBlockEntity.BeaconBeamSection> list, long l) {
        RenderSystem.alphaFunc(516, 0.1F);
        this.bindTexture(BEAM_LOCATION);
        RenderSystem.disableFog();
        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            BeaconBlockEntity.BeaconBeamSection beaconBeamSection = list.get(j);
            renderBeaconBeam(d, e, f, g, l, i, j == list.size() - 1 ? 1024 : beaconBeamSection.getHeight(), beaconBeamSection.getColor());
            i += beaconBeamSection.getHeight();
        }

        RenderSystem.enableFog();
    }

    private static void renderBeaconBeam(double d, double e, double f, double g, long l, int i, int j, float[] fs) {
        renderBeaconBeam(d, e, f, g, 1.0, l, i, j, fs, 0.2, 0.25);
    }

    public static void renderBeaconBeam(double d, double e, double f, double g, double h, long l, int i, int j, float[] fs, double k, double m) {
        int n = i + j;
        RenderSystem.texParameter(3553, 10242, 10497);
        RenderSystem.texParameter(3553, 10243, 10497);
        RenderSystem.disableLighting();
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        RenderSystem.pushMatrix();
        RenderSystem.translated(d + 0.5, e, f + 0.5);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double o = Math.floorMod(l, 40L) + g;
        double p = j < 0 ? o : -o;
        double q = Mth.frac(p * 0.2 - Mth.floor(p * 0.1));
        float r = fs[0];
        float s = fs[1];
        float t = fs[2];
        RenderSystem.pushMatrix();
        RenderSystem.rotated(o * 2.25 - 45.0, 0.0, 1.0, 0.0);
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
        bufferBuilder.vertex(0.0, n, v).uv(1.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, i, v).uv(1.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(w, i, 0.0).uv(0.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(w, n, 0.0).uv(0.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, n, bb).uv(1.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, i, bb).uv(1.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(y, i, 0.0).uv(0.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(y, n, 0.0).uv(0.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(w, n, 0.0).uv(1.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(w, i, 0.0).uv(1.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, i, bb).uv(0.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, n, bb).uv(0.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(y, n, 0.0).uv(1.0, fb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(y, i, 0.0).uv(1.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, i, v).uv(0.0, eb).color(r, s, t, 1.0F).endVertex();
        bufferBuilder.vertex(0.0, n, v).uv(0.0, fb).color(r, s, t, 1.0F).endVertex();
        tesselator.end();
        RenderSystem.popMatrix();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        RenderSystem.depthMask(false);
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
        bufferBuilder.vertex(u, n, v).uv(1.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(u, i, v).uv(1.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(w, i, x).uv(0.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(w, n, x).uv(0.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(ab, n, bb).uv(1.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(ab, i, bb).uv(1.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(y, i, z).uv(0.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(y, n, z).uv(0.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(w, n, x).uv(1.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(w, i, x).uv(1.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(ab, i, bb).uv(0.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(ab, n, bb).uv(0.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(y, n, z).uv(1.0, fb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(y, i, z).uv(1.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(u, i, v).uv(0.0, eb).color(r, s, t, 0.125F).endVertex();
        bufferBuilder.vertex(u, n, v).uv(0.0, fb).color(r, s, t, 0.125F).endVertex();
        tesselator.end();
        RenderSystem.popMatrix();
        RenderSystem.enableLighting();
        RenderSystem.enableTexture();
        RenderSystem.depthMask(true);
    }

    public boolean shouldRenderOffScreen(BeaconBlockEntity beaconBlockEntity) {
        return true;
    }
}


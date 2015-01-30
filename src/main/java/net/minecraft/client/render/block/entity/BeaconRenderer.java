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
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BeaconRenderer extends BlockEntityRenderer<BeaconBlockEntity> {
    private static final Identifier BEACON_BEAM_LOCATION = new Identifier("textures/entity/beacon_beam.png");

    public void render(BeaconBlockEntity beaconBlockEntity, double d, double e, double f, float g, int i) {
        float h = beaconBlockEntity.getBeamAngle();
        GlStateManager.alphaFunc(516, 0.1F);
        if (h > 0.0F) {
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            GlStateManager.disableFog();
            List<BeaconBlockEntity.BeamSection> list = beaconBlockEntity.getBeamSections();
            int j = 0;

            for (int k = 0; k < list.size(); k++) {
                BeaconBlockEntity.BeamSection beamSection = list.get(k);
                int l = j + beamSection.getHeight();
                this.bindTexture(BEACON_BEAM_LOCATION);
                GL11.glTexParameterf(3553, 10242, 10497.0F);
                GL11.glTexParameterf(3553, 10243, 10497.0F);
                GlStateManager.disableLighting();
                GlStateManager.disableCull();
                GlStateManager.disableBlend();
                GlStateManager.depthMask(true);
                GlStateManager.blendFuncSeparate(770, 1, 1, 0);
                double m = (double)beaconBlockEntity.getWorld().getTime() + g;
                double n = MathHelper.floorDiff(-m * 0.2 - MathHelper.floor(-m * 0.1));
                float o = beamSection.getColor()[0];
                float p = beamSection.getColor()[1];
                float q = beamSection.getColor()[2];
                double r = m * 0.025 * -1.5;
                double s = 0.2;
                double t = 0.5 + Math.cos(r + (Math.PI * 3.0 / 4.0)) * 0.2;
                double u = 0.5 + Math.sin(r + (Math.PI * 3.0 / 4.0)) * 0.2;
                double v = 0.5 + Math.cos(r + (Math.PI / 4)) * 0.2;
                double w = 0.5 + Math.sin(r + (Math.PI / 4)) * 0.2;
                double x = 0.5 + Math.cos(r + (Math.PI * 5.0 / 4.0)) * 0.2;
                double y = 0.5 + Math.sin(r + (Math.PI * 5.0 / 4.0)) * 0.2;
                double z = 0.5 + Math.cos(r + (Math.PI * 7.0 / 4.0)) * 0.2;
                double ab = 0.5 + Math.sin(r + (Math.PI * 7.0 / 4.0)) * 0.2;
                double bb = 0.0;
                double cb = 1.0;
                double db = -1.0 + n;
                double eb = beamSection.getHeight() * h * 2.5 + db;
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(d + t, e + l, f + u).texture(1.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + t, e + j, f + u).texture(1.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + v, e + j, f + w).texture(0.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + v, e + l, f + w).texture(0.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + z, e + l, f + ab).texture(1.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + z, e + j, f + ab).texture(1.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + x, e + j, f + y).texture(0.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + x, e + l, f + y).texture(0.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + v, e + l, f + w).texture(1.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + v, e + j, f + w).texture(1.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + z, e + j, f + ab).texture(0.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + z, e + l, f + ab).texture(0.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + x, e + l, f + y).texture(1.0, eb).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + x, e + j, f + y).texture(1.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + t, e + j, f + u).texture(0.0, db).color(o, p, q, 1.0F).nextVertex();
                bufferBuilder.vertex(d + t, e + l, f + u).texture(0.0, eb).color(o, p, q, 1.0F).nextVertex();
                tesselator.end();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                GlStateManager.depthMask(false);
                r = 0.2;
                s = 0.2;
                t = 0.8;
                u = 0.2;
                v = 0.2;
                w = 0.8;
                x = 0.8;
                y = 0.8;
                z = 0.0;
                ab = 1.0;
                bb = -1.0 + n;
                cb = beamSection.getHeight() * h + bb;
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                bufferBuilder.vertex(d + 0.2, e + l, f + 0.2).texture(1.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + j, f + 0.2).texture(1.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + j, f + 0.2).texture(0.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + l, f + 0.2).texture(0.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + l, f + 0.8).texture(1.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + j, f + 0.8).texture(1.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + j, f + 0.8).texture(0.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + l, f + 0.8).texture(0.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + l, f + 0.2).texture(1.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + j, f + 0.2).texture(1.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + j, f + 0.8).texture(0.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.8, e + l, f + 0.8).texture(0.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + l, f + 0.8).texture(1.0, cb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + j, f + 0.8).texture(1.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + j, f + 0.2).texture(0.0, bb).color(o, p, q, 0.125F).nextVertex();
                bufferBuilder.vertex(d + 0.2, e + l, f + 0.2).texture(0.0, cb).color(o, p, q, 0.125F).nextVertex();
                tesselator.end();
                GlStateManager.enableLighting();
                GlStateManager.enableTexture();
                GlStateManager.depthMask(true);
                j = l;
            }

            GlStateManager.enableFog();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}


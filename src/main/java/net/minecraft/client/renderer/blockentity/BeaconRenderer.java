package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class BeaconRenderer implements BlockEntityRenderer<BeaconBlockEntity> {
    public static final ResourceLocation BEAM_LOCATION = new ResourceLocation("textures/entity/beacon_beam.png");
    public static final int MAX_RENDER_Y = 1024;

    public BeaconRenderer(BlockEntityRendererProvider.Context context) {
    }

    public void render(
        BeaconBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        long l = blockEntity.getLevel().getGameTime();
        List<BeaconBlockEntity.BeaconBeamSection> list = blockEntity.getBeamSections();
        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            BeaconBlockEntity.BeaconBeamSection beaconBeamSection = list.get(j);
            renderBeaconBeam(matrixStack, buffer, partialTicks, l, i, j == list.size() - 1 ? 1024 : beaconBeamSection.getHeight(), beaconBeamSection.getColor());
            i += beaconBeamSection.getHeight();
        }
    }

    private static void renderBeaconBeam(
        PoseStack matrixStack, MultiBufferSource buffer, float partialTicks, long totalLevelTime, int yOffset, int height, float[] colors
    ) {
        renderBeaconBeam(matrixStack, buffer, BEAM_LOCATION, partialTicks, 1.0F, totalLevelTime, yOffset, height, colors, 0.2F, 0.25F);
    }

    public static void renderBeaconBeam(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        ResourceLocation textureLocation,
        float partialTicks,
        float textureScale,
        long totalLevelTime,
        int yOffset,
        int height,
        float[] colors,
        float beamRadius,
        float glowRadius
    ) {
        int i = yOffset + height;
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.0, 0.5);
        float f = Math.floorMod(totalLevelTime, 40) + partialTicks;
        float g = height < 0 ? f : -f;
        float h = Mth.frac(g * 0.2F - Mth.floor(g * 0.1F));
        float j = colors[0];
        float k = colors[1];
        float l = colors[2];
        matrixStack.pushPose();
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f * 2.25F - 45.0F));
        float m = 0.0F;
        float n = beamRadius;
        float o = beamRadius;
        float p = 0.0F;
        float q = -beamRadius;
        float r = 0.0F;
        float s = 0.0F;
        float t = -beamRadius;
        float u = 0.0F;
        float v = 1.0F;
        float w = -1.0F + h;
        float x = height * textureScale * (0.5F / beamRadius) + w;
        renderPart(
            matrixStack,
            buffer.getBuffer(RenderType.beaconBeam(textureLocation, false)),
            j,
            k,
            l,
            1.0F,
            yOffset,
            i,
            0.0F,
            n,
            o,
            0.0F,
            q,
            0.0F,
            0.0F,
            t,
            0.0F,
            1.0F,
            x,
            w
        );
        matrixStack.popPose();
        m = -glowRadius;
        n = -glowRadius;
        o = glowRadius;
        p = -glowRadius;
        q = -glowRadius;
        r = glowRadius;
        s = glowRadius;
        t = glowRadius;
        u = 0.0F;
        v = 1.0F;
        w = -1.0F + h;
        x = height * textureScale + w;
        renderPart(
            matrixStack, buffer.getBuffer(RenderType.beaconBeam(textureLocation, true)), j, k, l, 0.125F, yOffset, i, m, n, o, p, q, r, s, t, 0.0F, 1.0F, x, w
        );
        matrixStack.popPose();
    }

    private static void renderPart(
        PoseStack matrixStack,
        VertexConsumer buffer,
        float red,
        float green,
        float blue,
        float alpha,
        int yMin,
        int yMax,
        float f,
        float g,
        float h,
        float i,
        float j,
        float k,
        float l,
        float m,
        float u1,
        float u2,
        float v1,
        float v2
    ) {
        PoseStack.Pose pose = matrixStack.last();
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();
        renderQuad(matrix4f, matrix3f, buffer, red, green, blue, alpha, yMin, yMax, f, g, h, i, u1, u2, v1, v2);
        renderQuad(matrix4f, matrix3f, buffer, red, green, blue, alpha, yMin, yMax, l, m, j, k, u1, u2, v1, v2);
        renderQuad(matrix4f, matrix3f, buffer, red, green, blue, alpha, yMin, yMax, h, i, l, m, u1, u2, v1, v2);
        renderQuad(matrix4f, matrix3f, buffer, red, green, blue, alpha, yMin, yMax, j, k, f, g, u1, u2, v1, v2);
    }

    private static void renderQuad(
        Matrix4f matrixPos,
        Matrix3f matrixNormal,
        VertexConsumer buffer,
        float red,
        float green,
        float blue,
        float alpha,
        int yMin,
        int yMax,
        float x1,
        float z1,
        float x2,
        float z2,
        float u1,
        float u2,
        float v1,
        float v2
    ) {
        addVertex(matrixPos, matrixNormal, buffer, red, green, blue, alpha, yMax, x1, z1, u2, v1);
        addVertex(matrixPos, matrixNormal, buffer, red, green, blue, alpha, yMin, x1, z1, u2, v2);
        addVertex(matrixPos, matrixNormal, buffer, red, green, blue, alpha, yMin, x2, z2, u1, v2);
        addVertex(matrixPos, matrixNormal, buffer, red, green, blue, alpha, yMax, x2, z2, u1, v1);
    }

    private static void addVertex(
        Matrix4f matrixPos,
        Matrix3f matrixNormal,
        VertexConsumer buffer,
        float red,
        float green,
        float blue,
        float alpha,
        int y,
        float x,
        float z,
        float texU,
        float texV
    ) {
        buffer.vertex(matrixPos, x, y, z)
            .color(red, green, blue, alpha)
            .uv(texU, texV)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(15728880)
            .normal(matrixNormal, 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    public boolean shouldRenderOffScreen(BeaconBlockEntity te) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }

    public boolean shouldRender(BeaconBlockEntity beaconBlockEntity, Vec3 vec3) {
        return Vec3.atCenterOf(beaconBlockEntity.getBlockPos()).multiply(1.0, 0.0, 1.0).closerThan(vec3.multiply(1.0, 0.0, 1.0), this.getViewDistance());
    }
}


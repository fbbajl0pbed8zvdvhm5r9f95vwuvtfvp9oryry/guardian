package net.minecraft.client.render.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeamEmitter;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class BeaconBlockEntityRenderer<T extends BlockEntity & BeamEmitter> implements BlockEntityRenderer<T> {
    public static final Identifier BEAM_TEXTURE = Identifier.ofVanilla("textures/entity/beacon_beam.png");
    public static final int MAX_BEAM_HEIGHT = 2048;
    private static final float field_56505 = 96.0F;
    public static final float field_56503 = 0.2F;
    public static final float field_56504 = 0.25F;

    public BeaconBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
    }

    @Override
    public void render(
        T entity,
        float tickProgress,
        MatrixStack matrices,
        int light,
        int overlay,
        Vec3d cameraPos,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        long l = entity.getWorld().getTime();
        float f = (float)cameraPos.subtract(entity.getPos().toCenterPos()).horizontalLength();
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        float g = clientPlayerEntity != null && clientPlayerEntity.isUsingSpyglass() ? 1.0F : Math.max(1.0F, f / 96.0F);
        List<BeamEmitter.BeamSegment> list = entity.getBeamSegments();
        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            BeamEmitter.BeamSegment beamSegment = list.get(j);
            renderBeam(
                matrices, orderedRenderCommandQueue, tickProgress, g, l, i, j == list.size() - 1 ? 2048 : beamSegment.getHeight(), beamSegment.getColor()
            );
            i += beamSegment.getHeight();
        }
    }

    private static void renderBeam(
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        float tickProgress,
        float scale,
        long worldTime,
        int yOffset,
        int maxY,
        int color
    ) {
        renderBeam(matrices, orderedRenderCommandQueue, BEAM_TEXTURE, tickProgress, 1.0F, worldTime, yOffset, maxY, color, 0.2F * scale, 0.25F * scale);
    }

    public static void renderBeam(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        Identifier textureId,
        float tickProgress,
        float heightScale,
        long worldTime,
        int yOffset,
        int maxY,
        int color,
        float innerRadius,
        float outerRadius
    ) {
        int i = yOffset + maxY;
        matrixStack.push();
        matrixStack.translate(0.5, 0.0, 0.5);
        float f = Math.floorMod(worldTime, 40) + tickProgress;
        float g = maxY < 0 ? f : -f;
        float h = MathHelper.fractionalPart(g * 0.2F - MathHelper.floor(g * 0.1F));
        matrixStack.push();
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * 2.25F - 45.0F));
        float j = 0.0F;
        float k = innerRadius;
        float l = innerRadius;
        float m = 0.0F;
        float n = -innerRadius;
        float o = 0.0F;
        float p = 0.0F;
        float q = -innerRadius;
        float r = 0.0F;
        float s = 1.0F;
        float t = -1.0F + h;
        float u = maxY * heightScale * (0.5F / innerRadius) + t;
        orderedRenderCommandQueue.submitCustom(
            matrixStack,
            RenderLayer.getBeaconBeam(textureId, false),
            (entry, vertexConsumer) -> renderBeamLayer(entry, vertexConsumer, color, yOffset, i, 0.0F, k, l, 0.0F, n, 0.0F, 0.0F, q, 0.0F, 1.0F, u, t)
        );
        matrixStack.pop();
        j = -outerRadius;
        k = -outerRadius;
        l = outerRadius;
        m = -outerRadius;
        n = -outerRadius;
        o = outerRadius;
        p = outerRadius;
        q = outerRadius;
        r = 0.0F;
        s = 1.0F;
        t = -1.0F + h;
        u = maxY * heightScale + t;
        orderedRenderCommandQueue.submitCustom(
            matrixStack,
            RenderLayer.getBeaconBeam(textureId, true),
            (entry, vertexConsumer) -> renderBeamLayer(
                entry, vertexConsumer, ColorHelper.withAlpha(32, color), yOffset, i, j, k, l, m, n, o, p, q, 0.0F, 1.0F, u, t
            )
        );
        matrixStack.pop();
    }

    private static void renderBeamLayer(
        MatrixStack.Entry entry,
        VertexConsumer vertices,
        int color,
        int yOffset,
        int height,
        float x1,
        float z1,
        float x2,
        float z2,
        float x3,
        float z3,
        float x4,
        float z4,
        float u1,
        float u2,
        float v1,
        float v2
    ) {
        renderBeamFace(entry, vertices, color, yOffset, height, x1, z1, x2, z2, u1, u2, v1, v2);
        renderBeamFace(entry, vertices, color, yOffset, height, x4, z4, x3, z3, u1, u2, v1, v2);
        renderBeamFace(entry, vertices, color, yOffset, height, x2, z2, x4, z4, u1, u2, v1, v2);
        renderBeamFace(entry, vertices, color, yOffset, height, x3, z3, x1, z1, u1, u2, v1, v2);
    }

    private static void renderBeamFace(
        MatrixStack.Entry matrix,
        VertexConsumer vertices,
        int color,
        int yOffset,
        int height,
        float x1,
        float z1,
        float x2,
        float z2,
        float u1,
        float u2,
        float v1,
        float v2
    ) {
        renderBeamVertex(matrix, vertices, color, height, x1, z1, u2, v1);
        renderBeamVertex(matrix, vertices, color, yOffset, x1, z1, u2, v2);
        renderBeamVertex(matrix, vertices, color, yOffset, x2, z2, u1, v2);
        renderBeamVertex(matrix, vertices, color, height, x2, z2, u1, v1);
    }

    private static void renderBeamVertex(MatrixStack.Entry matrix, VertexConsumer vertices, int color, int y, float x, float z, float u, float v) {
        vertices.vertex(matrix, x, y, z)
            .color(color)
            .texture(u, v)
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(LightmapTextureManager.MAX_LIGHT_COORDINATE)
            .normal(matrix, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return true;
    }

    @Override
    public int getRenderDistance() {
        return MinecraftClient.getInstance().options.getClampedViewDistance() * 16;
    }

    @Override
    public boolean isInRenderDistance(T blockEntity, Vec3d pos) {
        return Vec3d.ofCenter(blockEntity.getPos()).multiply(1.0, 0.0, 1.0).isInRange(pos.multiply(1.0, 0.0, 1.0), this.getRenderDistance());
    }
}


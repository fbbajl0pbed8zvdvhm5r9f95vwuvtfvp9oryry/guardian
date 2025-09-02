package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11950;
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
public class BeaconBlockEntityRenderer<T extends BlockEntity & BeamEmitter> implements BlockEntityRenderer<T, class_11950> {
    public static final Identifier BEAM_TEXTURE = Identifier.ofVanilla("textures/entity/beacon_beam.png");
    public static final int MAX_BEAM_HEIGHT = 2048;
    private static final float field_56505 = 96.0F;
    public static final float field_56503 = 0.2F;
    public static final float field_56504 = 0.25F;

    public class_11950 method_74335() {
        return new class_11950();
    }

    public void method_74331(
        T blockEntity, class_11950 lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(blockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        method_74340(blockEntity, lvt2, f, vec3d);
    }

    public static <T extends BlockEntity & BeamEmitter> void method_74340(T blockEntity, class_11950 lvt1, float f, Vec3d vec3d) {
        lvt1.field_62665 = blockEntity.getWorld() != null ? Math.floorMod(blockEntity.getWorld().getTime(), 40) + f : 0.0F;
        lvt1.field_62667 = blockEntity.getBeamSegments()
            .stream()
            .map(beamSegment -> new class_11950.class_11951(beamSegment.getColor(), beamSegment.getHeight()))
            .toList();
        float g = (float)vec3d.subtract(lvt1.field_62673.toCenterPos()).horizontalLength();
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        lvt1.field_62666 = clientPlayerEntity != null && clientPlayerEntity.isUsingSpyglass() ? 1.0F : Math.max(1.0F, g / 96.0F);
    }

    public void render(class_11950 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        int i = 0;

        for (int j = 0; j < lvt1.field_62667.size(); j++) {
            class_11950.class_11951 record = lvt1.field_62667.get(j);
            renderBeam(
                matrixStack,
                orderedRenderCommandQueue,
                lvt1.field_62666,
                lvt1.field_62665,
                i,
                j == lvt1.field_62667.size() - 1 ? 2048 : record.height(),
                record.color()
            );
            i += record.height();
        }
    }

    private static void renderBeam(
        MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, float tickProgress, float scale, int i, int j, int k
    ) {
        renderBeam(matrices, orderedRenderCommandQueue, BEAM_TEXTURE, 1.0F, scale, i, j, k, 0.2F * tickProgress, 0.25F * tickProgress);
    }

    public static void renderBeam(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        Identifier textureId,
        float tickProgress,
        float heightScale,
        int i,
        int j,
        int k,
        float f,
        float g
    ) {
        int l = i + j;
        matrixStack.push();
        matrixStack.translate(0.5, 0.0, 0.5);
        float h = j < 0 ? heightScale : -heightScale;
        float m = MathHelper.fractionalPart(h * 0.2F - MathHelper.floor(h * 0.1F));
        matrixStack.push();
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(heightScale * 2.25F - 45.0F));
        float n = 0.0F;
        float o = f;
        float p = f;
        float q = 0.0F;
        float r = -f;
        float s = 0.0F;
        float t = 0.0F;
        float u = -f;
        float v = 0.0F;
        float w = 1.0F;
        float x = -1.0F + m;
        float y = j * tickProgress * (0.5F / f) + x;
        orderedRenderCommandQueue.submitCustom(
            matrixStack,
            RenderLayer.getBeaconBeam(textureId, false),
            (entry, vertexConsumer) -> renderBeamLayer(entry, vertexConsumer, k, i, l, 0.0F, o, p, 0.0F, r, 0.0F, 0.0F, u, 0.0F, 1.0F, y, x)
        );
        matrixStack.pop();
        n = -g;
        o = -g;
        p = g;
        q = -g;
        r = -g;
        s = g;
        t = g;
        u = g;
        v = 0.0F;
        w = 1.0F;
        x = -1.0F + m;
        y = j * tickProgress + x;
        orderedRenderCommandQueue.submitCustom(
            matrixStack,
            RenderLayer.getBeaconBeam(textureId, true),
            (entry, vertexConsumer) -> renderBeamLayer(entry, vertexConsumer, ColorHelper.withAlpha(32, k), i, l, n, o, p, q, r, s, t, u, 0.0F, 1.0F, y, x)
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


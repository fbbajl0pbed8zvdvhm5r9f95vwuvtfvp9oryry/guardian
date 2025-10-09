package net.minecraft.client.render.gizmo;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawer;
import net.minecraft.world.debug.gizmo.TextGizmo;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class GizmoDrawerImpl implements GizmoDrawer {
    private final List<GizmoDrawerImpl.Line> lines = new ArrayList<>();
    private final List<GizmoDrawerImpl.Quad> quads = new ArrayList<>();
    private final List<GizmoDrawerImpl.Polygon> polygons = new ArrayList<>();
    private final List<GizmoDrawerImpl.Text> texts = new ArrayList<>();
    private final List<GizmoDrawerImpl.Point> point = new ArrayList<>();

    @Override
    public void addPoint(Vec3d pos, int color, float size) {
        this.point.add(new GizmoDrawerImpl.Point(pos, color, size));
    }

    @Override
    public void addLine(Vec3d start, Vec3d end, int color, float width) {
        this.lines.add(new GizmoDrawerImpl.Line(start, end, color, width));
    }

    @Override
    public void addPolygon(Vec3d[] vertices, int color) {
        this.polygons.add(new GizmoDrawerImpl.Polygon(vertices, color));
    }

    @Override
    public void addQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        this.quads.add(new GizmoDrawerImpl.Quad(a, b, c, d, color));
    }

    @Override
    public void addText(Vec3d pos, String text, TextGizmo.Style style) {
        this.texts.add(new GizmoDrawerImpl.Text(pos, text, style));
    }

    public void draw(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f matrix4f) {
        this.drawQuads(matrices, vertexConsumers, cameraRenderState);
        this.drawPolygons(matrices, vertexConsumers, cameraRenderState);
        this.method_75480(matrices, vertexConsumers, cameraRenderState, matrix4f);
        this.method_75476(matrices, vertexConsumers, cameraRenderState);
        this.drawPoints(matrices, vertexConsumers, cameraRenderState);
    }

    private void method_75476(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        TextRenderer textRenderer = minecraftClient.textRenderer;
        if (cameraRenderState.initialized) {
            double d = cameraRenderState.pos.getX();
            double e = cameraRenderState.pos.getY();
            double f = cameraRenderState.pos.getZ();

            for (GizmoDrawerImpl.Text text : this.texts) {
                matrices.push();
                matrices.translate((float)(text.pos().getX() - d), (float)(text.pos().getY() - e), (float)(text.pos().getZ() - f));
                matrices.multiply(cameraRenderState.orientation);
                matrices.scale(text.style.scale() / 16.0F, -text.style.scale() / 16.0F, text.style.scale() / 16.0F);
                float g;
                if (text.style.adjustLeft().isEmpty()) {
                    g = -textRenderer.getWidth(text.text) / 2.0F;
                } else {
                    g = (float)(-text.style.adjustLeft().getAsDouble()) / text.style.scale();
                }

                textRenderer.draw(
                    text.text,
                    g,
                    0.0F,
                    text.style.color(),
                    false,
                    matrices.peek().getPositionMatrix(),
                    vertexConsumers,
                    TextRenderer.TextLayerType.NORMAL,
                    0,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE
                );
                matrices.pop();
            }
        }
    }

    private void method_75480(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f matrix4f) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry entry = matrices.peek();
        Vector4f vector4f = new Vector4f();
        Vector4f vector4f2 = new Vector4f();
        Vector4f vector4f3 = new Vector4f();
        Vector4f vector4f4 = new Vector4f();
        Vector4f vector4f5 = new Vector4f();
        double d = cameraRenderState.pos.getX();
        double e = cameraRenderState.pos.getY();
        double f = cameraRenderState.pos.getZ();

        for (GizmoDrawerImpl.Line line : this.lines) {
            vector4f.set(line.start().getX() - d, line.start().getY() - e, line.start().getZ() - f, 1.0);
            vector4f2.set(line.end().getX() - d, line.end().getY() - e, line.end().getZ() - f, 1.0);
            vector4f.mul(matrix4f, vector4f3);
            vector4f2.mul(matrix4f, vector4f4);
            boolean bl = vector4f3.z > -0.05F;
            boolean bl2 = vector4f4.z > -0.05F;
            if (!bl || !bl2) {
                if (bl || bl2) {
                    float g = vector4f4.z - vector4f3.z;
                    if (Math.abs(g) < 1.0E-9F) {
                        continue;
                    }

                    float h = MathHelper.clamp((-0.05F - vector4f3.z) / g, 0.0F, 1.0F);
                    vector4f.lerp(vector4f2, h, vector4f5);
                    if (bl) {
                        vector4f.set(vector4f5);
                    } else {
                        vector4f2.set(vector4f5);
                    }
                }

                vertexConsumer.vertex(entry, vector4f.x, vector4f.y, vector4f.z)
                    .normal(entry, vector4f2.x - vector4f.x, vector4f2.y - vector4f.y, vector4f2.z - vector4f.z)
                    .color(line.color())
                    .method_75298(line.width());
                vertexConsumer.vertex(entry, vector4f2.x, vector4f2.y, vector4f2.z)
                    .normal(entry, vector4f2.x - vector4f.x, vector4f2.y - vector4f.y, vector4f2.z - vector4f.z)
                    .color(line.color())
                    .method_75298(line.width());
            }
        }
    }

    private void drawPolygons(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState) {
        MatrixStack.Entry entry = matrices.peek();
        double d = cameraRenderState.pos.getX();
        double e = cameraRenderState.pos.getY();
        double f = cameraRenderState.pos.getZ();

        for (GizmoDrawerImpl.Polygon polygon : this.polygons) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getDebugTriangleFan());

            for (Vec3d vec3d : polygon.points()) {
                vertexConsumer.vertex(entry, (float)(vec3d.getX() - d), (float)(vec3d.getY() - e), (float)(vec3d.getZ() - f)).color(polygon.color());
            }
        }
    }

    private void drawQuads(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getDebugFilledBox());
        MatrixStack.Entry entry = matrices.peek();
        double d = cameraRenderState.pos.getX();
        double e = cameraRenderState.pos.getY();
        double f = cameraRenderState.pos.getZ();

        for (GizmoDrawerImpl.Quad quad : this.quads) {
            vertexConsumer.vertex(entry, (float)(quad.a().getX() - d), (float)(quad.a().getY() - e), (float)(quad.a().getZ() - f)).color(quad.color());
            vertexConsumer.vertex(entry, (float)(quad.b().getX() - d), (float)(quad.b().getY() - e), (float)(quad.b().getZ() - f)).color(quad.color());
            vertexConsumer.vertex(entry, (float)(quad.c().getX() - d), (float)(quad.c().getY() - e), (float)(quad.c().getZ() - f)).color(quad.color());
            vertexConsumer.vertex(entry, (float)(quad.d().getX() - d), (float)(quad.d().getY() - e), (float)(quad.d().getZ() - f)).color(quad.color());
        }
    }

    private void drawPoints(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getDebugPoints());
        MatrixStack.Entry entry = matrices.peek();
        double d = cameraRenderState.pos.getX();
        double e = cameraRenderState.pos.getY();
        double f = cameraRenderState.pos.getZ();

        for (GizmoDrawerImpl.Point point : this.point) {
            vertexConsumer.vertex(entry, (float)(point.pos.getX() - d), (float)(point.pos.getY() - e), (float)(point.pos.getZ() - f))
                .color(point.color())
                .method_75298(point.size());
        }
    }

    @Environment(EnvType.CLIENT)
    record Line(Vec3d start, Vec3d end, int color, float width) {
    }

    @Environment(EnvType.CLIENT)
    record Point(Vec3d pos, int color, float size) {
    }

    @Environment(EnvType.CLIENT)
    record Polygon(Vec3d[] points, int color) {
    }

    @Environment(EnvType.CLIENT)
    record Quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
    }

    @Environment(EnvType.CLIENT)
    record Text(Vec3d pos, String text, TextGizmo.Style style) {
    }
}


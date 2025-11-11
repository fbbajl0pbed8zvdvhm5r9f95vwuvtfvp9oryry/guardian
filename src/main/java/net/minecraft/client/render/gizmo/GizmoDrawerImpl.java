package net.minecraft.client.render.gizmo;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawer;
import net.minecraft.world.debug.gizmo.TextGizmo;
import org.joml.Matrix4f;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class GizmoDrawerImpl implements GizmoDrawer {
    private final GizmoDrawerImpl.class_12355 field_64588 = new GizmoDrawerImpl.class_12355(true);
    private final GizmoDrawerImpl.class_12355 field_64589 = new GizmoDrawerImpl.class_12355(false);
    private boolean field_64590 = true;

    private GizmoDrawerImpl.class_12355 method_76660(int i) {
        return ColorHelper.getAlpha(i) < 255 ? this.field_64589 : this.field_64588;
    }

    @Override
    public void addPoint(Vec3d pos, int color, float size) {
        this.method_76660(color).points.add(new GizmoDrawerImpl.Point(pos, color, size));
        this.field_64590 = false;
    }

    @Override
    public void addLine(Vec3d start, Vec3d end, int color, float width) {
        this.method_76660(color).lines.add(new GizmoDrawerImpl.Line(start, end, color, width));
        this.field_64590 = false;
    }

    @Override
    public void addPolygon(Vec3d[] vertices, int color) {
        this.method_76660(color).triangleFans.add(new GizmoDrawerImpl.Polygon(vertices, color));
        this.field_64590 = false;
    }

    @Override
    public void addQuad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        this.method_76660(color).quads.add(new GizmoDrawerImpl.Quad(a, b, c, d, color));
        this.field_64590 = false;
    }

    @Override
    public void addText(Vec3d pos, String text, TextGizmo.Style style) {
        this.method_76660(style.color()).texts.add(new GizmoDrawerImpl.Text(pos, text, style));
        this.field_64590 = false;
    }

    public void draw(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f matrix4f) {
        this.field_64588.method_76662(matrices, vertexConsumers, cameraRenderState, matrix4f);
        this.field_64589.method_76662(matrices, vertexConsumers, cameraRenderState, matrix4f);
    }

    public boolean method_76659() {
        return this.field_64590;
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

    @Environment(EnvType.CLIENT)
    record class_12355(
        boolean opaque,
        List<GizmoDrawerImpl.Line> lines,
        List<GizmoDrawerImpl.Quad> quads,
        List<GizmoDrawerImpl.Polygon> triangleFans,
        List<GizmoDrawerImpl.Text> texts,
        List<GizmoDrawerImpl.Point> points
    ) {
        class_12355(boolean bl) {
            this(bl, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        public void method_76662(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState, Matrix4f matrix4f) {
            this.method_76665(matrixStack, vertexConsumerProvider, cameraRenderState);
            this.method_76663(matrixStack, vertexConsumerProvider, cameraRenderState);
            this.method_76664(matrixStack, vertexConsumerProvider, cameraRenderState, matrix4f);
            this.method_76661(matrixStack, vertexConsumerProvider, cameraRenderState);
            this.method_76666(matrixStack, vertexConsumerProvider, cameraRenderState);
        }

        private void method_76661(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            TextRenderer textRenderer = minecraftClient.textRenderer;
            if (cameraRenderState.initialized) {
                double d = cameraRenderState.pos.getX();
                double e = cameraRenderState.pos.getY();
                double f = cameraRenderState.pos.getZ();

                for (GizmoDrawerImpl.Text text : this.texts) {
                    matrixStack.push();
                    matrixStack.translate((float)(text.pos().getX() - d), (float)(text.pos().getY() - e), (float)(text.pos().getZ() - f));
                    matrixStack.multiply(cameraRenderState.orientation);
                    matrixStack.scale(text.style.scale() / 16.0F, -text.style.scale() / 16.0F, text.style.scale() / 16.0F);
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
                        matrixStack.peek().getPositionMatrix(),
                        vertexConsumerProvider,
                        TextRenderer.TextLayerType.NORMAL,
                        0,
                        LightmapTextureManager.MAX_LIGHT_COORDINATE
                    );
                    matrixStack.pop();
                }
            }
        }

        private void method_76664(
            MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState, Matrix4f matrix4f
        ) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(this.opaque ? RenderLayers.lines() : RenderLayers.method_76668());
            MatrixStack.Entry entry = matrixStack.peek();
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
                        .lineWidth(line.width());
                    vertexConsumer.vertex(entry, vector4f2.x, vector4f2.y, vector4f2.z)
                        .normal(entry, vector4f2.x - vector4f.x, vector4f2.y - vector4f.y, vector4f2.z - vector4f.z)
                        .color(line.color())
                        .lineWidth(line.width());
                }
            }
        }

        private void method_76663(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState) {
            MatrixStack.Entry entry = matrixStack.peek();
            double d = cameraRenderState.pos.getX();
            double e = cameraRenderState.pos.getY();
            double f = cameraRenderState.pos.getZ();

            for (GizmoDrawerImpl.Polygon polygon : this.triangleFans) {
                VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayers.debugTriangleFan());

                for (Vec3d vec3d : polygon.points()) {
                    vertexConsumer.vertex(entry, (float)(vec3d.getX() - d), (float)(vec3d.getY() - e), (float)(vec3d.getZ() - f)).color(polygon.color());
                }
            }
        }

        private void method_76665(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayers.debugFilledBox());
            MatrixStack.Entry entry = matrixStack.peek();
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

        private void method_76666(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, CameraRenderState cameraRenderState) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayers.debugPoint());
            MatrixStack.Entry entry = matrixStack.peek();
            double d = cameraRenderState.pos.getX();
            double e = cameraRenderState.pos.getY();
            double f = cameraRenderState.pos.getZ();

            for (GizmoDrawerImpl.Point point : this.points) {
                vertexConsumer.vertex(entry, (float)(point.pos.getX() - d), (float)(point.pos.getY() - e), (float)(point.pos.getZ() - f))
                    .color(point.color())
                    .lineWidth(point.size());
            }
        }
    }
}


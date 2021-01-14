package net.minecraft.client.model.geom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.core.Direction;

@Environment(EnvType.CLIENT)
public class ModelPart {
    private float xTexSize = 64.0F;
    private float yTexSize = 32.0F;
    private int xTexOffs;
    private int yTexOffs;
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public boolean mirror;
    public boolean visible = true;
    private final ObjectList<ModelPart.Cube> cubes = new ObjectArrayList<>();
    private final ObjectList<ModelPart> children = new ObjectArrayList<>();

    public ModelPart(Model model) {
        model.accept(this);
        this.setTexSize(model.texWidth, model.texHeight);
    }

    public ModelPart(Model model, int i, int j) {
        this(model.texWidth, model.texHeight, i, j);
        model.accept(this);
    }

    public ModelPart(int i, int j, int k, int l) {
        this.setTexSize(i, j);
        this.texOffs(k, l);
    }

    private ModelPart() {
    }

    public ModelPart createShallowCopy() {
        ModelPart modelPart = new ModelPart();
        modelPart.copyFrom(this);
        return modelPart;
    }

    public void copyFrom(ModelPart modelPart) {
        this.xRot = modelPart.xRot;
        this.yRot = modelPart.yRot;
        this.zRot = modelPart.zRot;
        this.x = modelPart.x;
        this.y = modelPart.y;
        this.z = modelPart.z;
    }

    public void addChild(ModelPart part) {
        this.children.add(part);
    }

    public ModelPart texOffs(int i, int j) {
        this.xTexOffs = i;
        this.yTexOffs = j;
        return this;
    }

    public ModelPart addBox(String string, float f, float g, float h, int i, int j, int k, float l, int m, int n) {
        this.texOffs(m, n);
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l, l, l, this.mirror, false);
        return this;
    }

    public ModelPart addBox(float f, float g, float h, float i, float j, float k) {
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, 0.0F, 0.0F, 0.0F, this.mirror, false);
        return this;
    }

    public ModelPart addBox(float f, float g, float h, float i, float j, float k, boolean bl) {
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, 0.0F, 0.0F, 0.0F, bl, false);
        return this;
    }

    public void addBox(float f, float g, float h, float i, float j, float k, float l) {
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l, l, l, this.mirror, false);
    }

    public void addBox(float f, float g, float h, float i, float j, float k, float l, float m, float n) {
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l, m, n, this.mirror, false);
    }

    public void addBox(float f, float g, float h, float i, float j, float k, float l, boolean bl) {
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, i, j, k, l, l, l, bl, false);
    }

    private void addBox(int i, int j, float f, float g, float h, float k, float l, float m, float n, float o, float p, boolean bl, boolean bl2) {
        this.cubes.add(new ModelPart.Cube(i, j, f, g, h, k, l, m, n, o, p, bl, this.xTexSize, this.yTexSize));
    }

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay) {
        this.render(poseStack, vertexConsumer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (this.visible) {
            if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
                poseStack.pushPose();
                this.translateAndRotate(poseStack);
                this.compile(poseStack.last(), vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);

                for (ModelPart modelPart : this.children) {
                    modelPart.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
                }

                poseStack.popPose();
            }
        }
    }

    public void translateAndRotate(PoseStack poseStack) {
        poseStack.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
        if (this.zRot != 0.0F) {
            poseStack.mulPose(Vector3f.ZP.rotation(this.zRot));
        }

        if (this.yRot != 0.0F) {
            poseStack.mulPose(Vector3f.YP.rotation(this.yRot));
        }

        if (this.xRot != 0.0F) {
            poseStack.mulPose(Vector3f.XP.rotation(this.xRot));
        }
    }

    private void compile(
        PoseStack.Pose pose, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
    ) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = pose.normal();

        for (ModelPart.Cube cube : this.cubes) {
            for (ModelPart.Polygon polygon : cube.polygons) {
                Vector3f vector3f = polygon.normal.copy();
                vector3f.transform(matrix3f);
                float f = vector3f.x();
                float g = vector3f.y();
                float h = vector3f.z();

                for (int i = 0; i < 4; i++) {
                    ModelPart.Vertex vertex = polygon.vertices[i];
                    float j = vertex.pos.x() / 16.0F;
                    float k = vertex.pos.y() / 16.0F;
                    float l = vertex.pos.z() / 16.0F;
                    Vector4f vector4f = new Vector4f(j, k, l, 1.0F);
                    vector4f.transform(matrix4f);
                    vertexConsumer.vertex(
                        vector4f.x(), vector4f.y(), vector4f.z(), red, green, blue, alpha, vertex.u, vertex.v, packedOverlay, packedLight, f, g, h
                    );
                }
            }
        }
    }

    public ModelPart setTexSize(int i, int j) {
        this.xTexSize = i;
        this.yTexSize = j;
        return this;
    }

    public ModelPart.Cube getRandomCube(Random random) {
        return this.cubes.get(random.nextInt(this.cubes.size()));
    }

    @Environment(EnvType.CLIENT)
    public static class Cube {
        private final ModelPart.Polygon[] polygons;
        public final float minX;
        public final float minY;
        public final float minZ;
        public final float maxX;
        public final float maxY;
        public final float maxZ;

        public Cube(
            int texCoordU,
            int texCoordV,
            float originX,
            float originY,
            float originZ,
            float dimensionX,
            float dimensionY,
            float dimensionZ,
            float growX,
            float growY,
            float growZ,
            boolean mirror,
            float texWidthScaled,
            float texHeightScaled
        ) {
            this.minX = originX;
            this.minY = originY;
            this.minZ = originZ;
            this.maxX = originX + dimensionX;
            this.maxY = originY + dimensionY;
            this.maxZ = originZ + dimensionZ;
            this.polygons = new ModelPart.Polygon[6];
            float f = originX + dimensionX;
            float g = originY + dimensionY;
            float h = originZ + dimensionZ;
            originX -= growX;
            originY -= growY;
            originZ -= growZ;
            f += growX;
            g += growY;
            h += growZ;
            if (mirror) {
                float i = f;
                f = originX;
                originX = i;
            }

            ModelPart.Vertex vertex = new ModelPart.Vertex(originX, originY, originZ, 0.0F, 0.0F);
            ModelPart.Vertex vertex2 = new ModelPart.Vertex(f, originY, originZ, 0.0F, 8.0F);
            ModelPart.Vertex vertex3 = new ModelPart.Vertex(f, g, originZ, 8.0F, 8.0F);
            ModelPart.Vertex vertex4 = new ModelPart.Vertex(originX, g, originZ, 8.0F, 0.0F);
            ModelPart.Vertex vertex5 = new ModelPart.Vertex(originX, originY, h, 0.0F, 0.0F);
            ModelPart.Vertex vertex6 = new ModelPart.Vertex(f, originY, h, 0.0F, 8.0F);
            ModelPart.Vertex vertex7 = new ModelPart.Vertex(f, g, h, 8.0F, 8.0F);
            ModelPart.Vertex vertex8 = new ModelPart.Vertex(originX, g, h, 8.0F, 0.0F);
            float j = texCoordU;
            float k = texCoordU + dimensionZ;
            float l = texCoordU + dimensionZ + dimensionX;
            float m = texCoordU + dimensionZ + dimensionX + dimensionX;
            float n = texCoordU + dimensionZ + dimensionX + dimensionZ;
            float o = texCoordU + dimensionZ + dimensionX + dimensionZ + dimensionX;
            float p = texCoordV;
            float q = texCoordV + dimensionZ;
            float r = texCoordV + dimensionZ + dimensionY;
            this.polygons[2] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex6, vertex5, vertex, vertex2}, k, p, l, q, texWidthScaled, texHeightScaled, mirror, Direction.DOWN
            );
            this.polygons[3] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex3, vertex4, vertex8, vertex7}, l, q, m, p, texWidthScaled, texHeightScaled, mirror, Direction.UP
            );
            this.polygons[1] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex, vertex5, vertex8, vertex4}, j, q, k, r, texWidthScaled, texHeightScaled, mirror, Direction.WEST
            );
            this.polygons[4] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex2, vertex, vertex4, vertex3}, k, q, l, r, texWidthScaled, texHeightScaled, mirror, Direction.NORTH
            );
            this.polygons[0] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex6, vertex2, vertex3, vertex7}, l, q, n, r, texWidthScaled, texHeightScaled, mirror, Direction.EAST
            );
            this.polygons[5] = new ModelPart.Polygon(
                new ModelPart.Vertex[]{vertex5, vertex6, vertex7, vertex8}, n, q, o, r, texWidthScaled, texHeightScaled, mirror, Direction.SOUTH
            );
        }
    }

    @Environment(EnvType.CLIENT)
    static class Polygon {
        public final ModelPart.Vertex[] vertices;
        public final Vector3f normal;

        public Polygon(ModelPart.Vertex[] vertexs, float f, float g, float h, float i, float j, float k, boolean bl, Direction direction) {
            this.vertices = vertexs;
            float l = 0.0F / j;
            float m = 0.0F / k;
            vertexs[0] = vertexs[0].remap(h / j - l, g / k + m);
            vertexs[1] = vertexs[1].remap(f / j + l, g / k + m);
            vertexs[2] = vertexs[2].remap(f / j + l, i / k - m);
            vertexs[3] = vertexs[3].remap(h / j - l, i / k - m);
            if (bl) {
                int n = vertexs.length;

                for (int o = 0; o < n / 2; o++) {
                    ModelPart.Vertex vertex = vertexs[o];
                    vertexs[o] = vertexs[n - 1 - o];
                    vertexs[n - 1 - o] = vertex;
                }
            }

            this.normal = direction.step();
            if (bl) {
                this.normal.mul(-1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class Vertex {
        public final Vector3f pos;
        public final float u;
        public final float v;

        public Vertex(float x, float y, float z, float u, float v) {
            this(new Vector3f(x, y, z), u, v);
        }

        public ModelPart.Vertex remap(float u, float v) {
            return new ModelPart.Vertex(this.pos, u, v);
        }

        public Vertex(Vector3f pos, float u, float v) {
            this.pos = pos;
            this.u = u;
            this.v = v;
        }
    }
}


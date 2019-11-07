package net.minecraft.client.model.geom;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ModelPart {
    private float xTexSize;
    private float yTexSize;
    private int xTexOffs;
    private int yTexOffs;
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public boolean mirror;
    public boolean visible;
    private final List<Cube> cubes;
    private final List<ModelPart> children;

    public ModelPart(Model model) {
        this.xTexSize = 64.0F;
        this.yTexSize = 32.0F;
        this.visible = true;
        this.cubes = Lists.newArrayList();
        this.children = Lists.newArrayList();
        model.accept(this);
        this.setTexSize(model.texWidth, model.texHeight);
    }

    public ModelPart(Model model, int i, int j) {
        this(model.texWidth, model.texHeight, i, j);
        model.accept(this);
    }

    public ModelPart(int i, int j, int k, int l) {
        this.xTexSize = 64.0F;
        this.yTexSize = 32.0F;
        this.visible = true;
        this.cubes = Lists.newArrayList();
        this.children = Lists.newArrayList();
        this.setTexSize(i, j);
        this.texOffs(k, l);
    }

    public void copyFrom(ModelPart modelPart) {
        this.xRot = modelPart.xRot;
        this.yRot = modelPart.yRot;
        this.zRot = modelPart.zRot;
        this.x = modelPart.x;
        this.y = modelPart.y;
        this.z = modelPart.z;
    }

    public void addChild(ModelPart modelPart) {
        this.children.add(modelPart);
    }

    public ModelPart texOffs(int i, int j) {
        this.xTexOffs = i;
        this.yTexOffs = j;
        return this;
    }

    public ModelPart addBox(String string, float f, float g, float h, int i, int j, int k, float l, int m, int n) {
        this.texOffs(m, n);
        this.addBox(this.xTexOffs, this.yTexOffs, f, g, h, (float)i, (float)j, (float)k, l, l, l, this.mirror, false);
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
        this.cubes.add(new Cube(i, j, f, g, h, k, l, m, n, o, p, bl, this.xTexSize, this.yTexSize));
    }

    public void setPos(float f, float g, float h) {
        this.x = f;
        this.y = g;
        this.z = h;
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, @Nullable TextureAtlasSprite textureAtlasSprite) {
        this.render(poseStack, vertexConsumer, i, j, textureAtlasSprite, 1.0F, 1.0F, 1.0F);
    }

    public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, @Nullable TextureAtlasSprite textureAtlasSprite, float f, float g, float h) {
        if (this.visible) {
            if (!this.cubes.isEmpty() || !this.children.isEmpty()) {
                poseStack.pushPose();
                this.translateAndRotate(poseStack);
                this.compile(poseStack.last(), vertexConsumer, i, j, textureAtlasSprite, f, g, h);
                Iterator var9 = this.children.iterator();

                while(var9.hasNext()) {
                    ModelPart modelPart = (ModelPart)var9.next();
                    modelPart.render(poseStack, vertexConsumer, i, j, textureAtlasSprite, f, g, h);
                }

                poseStack.popPose();
            }
        }
    }

    public void translateAndRotate(PoseStack poseStack) {
        poseStack.translate((double)(this.x / 16.0F), (double)(this.y / 16.0F), (double)(this.z / 16.0F));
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

    private void compile(PoseStack.Pose pose, VertexConsumer vertexConsumer, int i, int j, @Nullable TextureAtlasSprite textureAtlasSprite, float f, float g, float h) {
        Matrix4f matrix4f = pose.pose();
        Matrix3f matrix3f = new Matrix3f(matrix4f);
        Iterator var11 = this.cubes.iterator();

        while(var11.hasNext()) {
            Cube cube = (Cube)var11.next();
            Polygon[] var13 = cube.polygons;
            int var14 = var13.length;

            for(int var15 = 0; var15 < var14; ++var15) {
                Polygon polygon = var13[var15];
                Vector3f vector3f = new Vector3f(polygon.vertices[1].pos.vectorTo(polygon.vertices[0].pos));
                Vector3f vector3f2 = new Vector3f(polygon.vertices[1].pos.vectorTo(polygon.vertices[2].pos));
                vector3f.transform(matrix3f);
                vector3f2.transform(matrix3f);
                vector3f2.cross(vector3f);
                vector3f2.normalize();
                float k = vector3f2.x();
                float l = vector3f2.y();
                float m = vector3f2.z();

                for(int n = 0; n < 4; ++n) {
                    Vertex vertex = polygon.vertices[n];
                    float o = (float)vertex.pos.x / 16.0F;
                    float p = (float)vertex.pos.y / 16.0F;
                    float q = (float)vertex.pos.z / 16.0F;
                    Vector4f vector4f = new Vector4f(o, p, q, 1.0F);
                    vector4f.transform(matrix4f);
                    float t;
                    float u;
                    if (textureAtlasSprite == null) {
                        t = vertex.u;
                        u = vertex.v;
                    } else {
                        t = textureAtlasSprite.getU((double)(vertex.u * 16.0F));
                        u = textureAtlasSprite.getV((double)(vertex.v * 16.0F));
                    }

                    vertexConsumer.vertex((double)vector4f.x(), (double)vector4f.y(), (double)vector4f.z()).color(f, g, h, 1.0F).uv(t, u).overlayCoords(j).uv2(i).normal(k, l, m).endVertex();
                }
            }
        }

    }

    public ModelPart setTexSize(int i, int j) {
        this.xTexSize = (float)i;
        this.yTexSize = (float)j;
        return this;
    }

    public Cube getRandomCube(Random random) {
        return (Cube)this.cubes.get(random.nextInt(this.cubes.size()));
    }

    @Environment(EnvType.CLIENT)
    static class Vertex {
        public final Vec3 pos;
        public final float u;
        public final float v;

        public Vertex(float f, float g, float h, float i, float j) {
            this(new Vec3((double)f, (double)g, (double)h), i, j);
        }

        public Vertex remap(float f, float g) {
            return new Vertex(this.pos, f, g);
        }

        public Vertex(Vec3 vec3, float f, float g) {
            this.pos = vec3;
            this.u = f;
            this.v = g;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Polygon {
        public Vertex[] vertices;

        public Polygon(Vertex[] vertexs) {
            this.vertices = vertexs;
        }

        public Polygon(Vertex[] vertexs, float f, float g, float h, float i, float j, float k) {
            this(vertexs);
            float l = 0.0F / j;
            float m = 0.0F / k;
            vertexs[0] = vertexs[0].remap(h / j - l, g / k + m);
            vertexs[1] = vertexs[1].remap(f / j + l, g / k + m);
            vertexs[2] = vertexs[2].remap(f / j + l, i / k - m);
            vertexs[3] = vertexs[3].remap(h / j - l, i / k - m);
        }

        public void mirror() {
            Vertex[] vertexs = new Vertex[this.vertices.length];

            for(int i = 0; i < this.vertices.length; ++i) {
                vertexs[i] = this.vertices[this.vertices.length - i - 1];
            }

            this.vertices = vertexs;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Cube {
        private final Polygon[] polygons;
        public final float minX;
        public final float minY;
        public final float minZ;
        public final float maxX;
        public final float maxY;
        public final float maxZ;

        public Cube(int i, int j, float f, float g, float h, float k, float l, float m, float n, float o, float p, boolean bl, float q, float r) {
            this.minX = f;
            this.minY = g;
            this.minZ = h;
            this.maxX = f + k;
            this.maxY = g + l;
            this.maxZ = h + m;
            this.polygons = new Polygon[6];
            float s = f + k;
            float t = g + l;
            float u = h + m;
            f -= n;
            g -= o;
            h -= p;
            s += n;
            t += o;
            u += p;
            if (bl) {
                float v = s;
                s = f;
                f = v;
            }

            Vertex vertex = new Vertex(f, g, h, 0.0F, 0.0F);
            Vertex vertex2 = new Vertex(s, g, h, 0.0F, 8.0F);
            Vertex vertex3 = new Vertex(s, t, h, 8.0F, 8.0F);
            Vertex vertex4 = new Vertex(f, t, h, 8.0F, 0.0F);
            Vertex vertex5 = new Vertex(f, g, u, 0.0F, 0.0F);
            Vertex vertex6 = new Vertex(s, g, u, 0.0F, 8.0F);
            Vertex vertex7 = new Vertex(s, t, u, 8.0F, 8.0F);
            Vertex vertex8 = new Vertex(f, t, u, 8.0F, 0.0F);
            float w = (float)i;
            float x = (float)i + m;
            float y = (float)i + m + k;
            float z = (float)i + m + k + k;
            float ab = (float)i + m + k + m;
            float bb = (float)i + m + k + m + k;
            float cb = (float)j;
            float db = (float)j + m;
            float eb = (float)j + m + l;
            this.polygons[2] = new Polygon(new Vertex[]{vertex6, vertex5, vertex, vertex2}, x, cb, y, db, q, r);
            this.polygons[3] = new Polygon(new Vertex[]{vertex3, vertex4, vertex8, vertex7}, y, db, z, cb, q, r);
            this.polygons[1] = new Polygon(new Vertex[]{vertex, vertex5, vertex8, vertex4}, w, db, x, eb, q, r);
            this.polygons[4] = new Polygon(new Vertex[]{vertex2, vertex, vertex4, vertex3}, x, db, y, eb, q, r);
            this.polygons[0] = new Polygon(new Vertex[]{vertex6, vertex2, vertex3, vertex7}, y, db, ab, eb, q, r);
            this.polygons[5] = new Polygon(new Vertex[]{vertex5, vertex6, vertex7, vertex8}, ab, db, bb, eb, q, r);
            if (bl) {
                Polygon[] var35 = this.polygons;
                int var36 = var35.length;

                for(int var37 = 0; var37 < var36; ++var37) {
                    Polygon polygon = var35[var37];
                    polygon.mirror();
                }
            }

        }
    }
}


package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class Polygon {
    public Vertex[] vertices;
    public int vertexCount;
    private boolean flipNormal;

    public Polygon(Vertex[] vertexs) {
        this.vertices = vertexs;
        this.vertexCount = vertexs.length;
    }

    public Polygon(Vertex[] vertexs, int i, int j, int k, int l, float f, float g) {
        this(vertexs);
        float h = 0.0F / f;
        float m = 0.0F / g;
        vertexs[0] = vertexs[0].remap(k / f - h, j / g + m);
        vertexs[1] = vertexs[1].remap(i / f + h, j / g + m);
        vertexs[2] = vertexs[2].remap(i / f + h, l / g - m);
        vertexs[3] = vertexs[3].remap(k / f - h, l / g - m);
    }

    public void flip() {
        Vertex[] vertexs = new Vertex[this.vertices.length];

        for (int i = 0; i < this.vertices.length; i++) {
            vertexs[i] = this.vertices[this.vertices.length - i - 1];
        }

        this.vertices = vertexs;
    }

    public void compile(BufferBuilder bufferBuilder, float f) {
        Vec3d vec3d = this.vertices[1].pos.subtractFrom(this.vertices[0].pos);
        Vec3d vec3d2 = this.vertices[1].pos.subtractFrom(this.vertices[2].pos);
        Vec3d vec3d3 = vec3d2.cross(vec3d).normalize();
        float g = (float)vec3d3.x;
        float h = (float)vec3d3.y;
        float i = (float)vec3d3.z;
        if (this.flipNormal) {
            g = -g;
            h = -h;
            i = -i;
        }

        bufferBuilder.begin(7, DefaultVertexFormat.ENTITY);

        for (int j = 0; j < 4; j++) {
            Vertex vertex = this.vertices[j];
            bufferBuilder.vertex(vertex.pos.x * f, vertex.pos.y * f, vertex.pos.z * f).texture(vertex.u, vertex.v).normal(g, h, i).nextVertex();
        }

        Tesselator.getInstance().end();
    }
}


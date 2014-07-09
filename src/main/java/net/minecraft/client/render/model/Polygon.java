package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class Polygon {
    public Vertex[] vertices;
    public int vertexCount;
    private boolean flipNormal;

    public Polygon(Vertex[] var1) {
        this.vertices = var1;
        this.vertexCount = var1.length;
    }

    public Polygon(Vertex[] var1, int var2, int var3, int var4, int var5, float var6, float var7) {
        this(var1);
        float var8 = 0.0F / var6;
        float var9 = 0.0F / var7;
        var1[0] = var1[0].remap(var4 / var6 - var8, var3 / var7 + var9);
        var1[1] = var1[1].remap(var2 / var6 + var8, var3 / var7 + var9);
        var1[2] = var1[2].remap(var2 / var6 + var8, var5 / var7 - var9);
        var1[3] = var1[3].remap(var4 / var6 - var8, var5 / var7 - var9);
    }

    public void flip() {
        Vertex[] var1 = new Vertex[this.vertices.length];

        for (int var2 = 0; var2 < this.vertices.length; var2++) {
            var1[var2] = this.vertices[this.vertices.length - var2 - 1];
        }

        this.vertices = var1;
    }

    public void compile(BufferBuilder var1, float var2) {
        Vec3d var3 = this.vertices[1].pos.subtractFrom(this.vertices[0].pos);
        Vec3d var4 = this.vertices[1].pos.subtractFrom(this.vertices[2].pos);
        Vec3d var5 = var4.cross(var3).normalize();
        var1.begin();
        if (this.flipNormal) {
            var1.normal(-((float)var5.x), -((float)var5.y), -((float)var5.z));
        } else {
            var1.normal((float)var5.x, (float)var5.y, (float)var5.z);
        }

        for (int var6 = 0; var6 < 4; var6++) {
            Vertex var7 = this.vertices[var6];
            var1.vertex(var7.pos.x * var2, var7.pos.y * var2, var7.pos.z * var2, var7.u, var7.v);
        }

        Tesselator.getInstance().end();
    }
}


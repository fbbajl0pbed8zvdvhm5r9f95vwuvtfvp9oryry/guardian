package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;

@Environment(EnvType.CLIENT)
public class Box {
    private Vertex[] vertices;
    private Polygon[] faces;
    public final float minX;
    public final float minY;
    public final float minZ;
    public final float maxX;
    public final float maxY;
    public final float maxZ;
    public String id;

    public Box(ModelPart var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10) {
        this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var1.flipped);
    }

    public Box(ModelPart var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10, boolean var11) {
        this.minX = var4;
        this.minY = var5;
        this.minZ = var6;
        this.maxX = var4 + var7;
        this.maxY = var5 + var8;
        this.maxZ = var6 + var9;
        this.vertices = new Vertex[8];
        this.faces = new Polygon[6];
        float var12 = var4 + var7;
        float var13 = var5 + var8;
        float var14 = var6 + var9;
        var4 -= var10;
        var5 -= var10;
        var6 -= var10;
        var12 += var10;
        var13 += var10;
        var14 += var10;
        if (var11) {
            float var15 = var12;
            var12 = var4;
            var4 = var15;
        }

        Vertex var30 = new Vertex(var4, var5, var6, 0.0F, 0.0F);
        Vertex var16 = new Vertex(var12, var5, var6, 0.0F, 8.0F);
        Vertex var17 = new Vertex(var12, var13, var6, 8.0F, 8.0F);
        Vertex var18 = new Vertex(var4, var13, var6, 8.0F, 0.0F);
        Vertex var19 = new Vertex(var4, var5, var14, 0.0F, 0.0F);
        Vertex var20 = new Vertex(var12, var5, var14, 0.0F, 8.0F);
        Vertex var21 = new Vertex(var12, var13, var14, 8.0F, 8.0F);
        Vertex var22 = new Vertex(var4, var13, var14, 8.0F, 0.0F);
        this.vertices[0] = var30;
        this.vertices[1] = var16;
        this.vertices[2] = var17;
        this.vertices[3] = var18;
        this.vertices[4] = var19;
        this.vertices[5] = var20;
        this.vertices[6] = var21;
        this.vertices[7] = var22;
        this.faces[0] = new Polygon(
            new Vertex[]{var20, var16, var17, var21},
            var2 + var9 + var7,
            var3 + var9,
            var2 + var9 + var7 + var9,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        this.faces[1] = new Polygon(
            new Vertex[]{var30, var19, var22, var18}, var2, var3 + var9, var2 + var9, var3 + var9 + var8, var1.textureWidth, var1.textureHeight
        );
        this.faces[2] = new Polygon(
            new Vertex[]{var20, var19, var30, var16}, var2 + var9, var3, var2 + var9 + var7, var3 + var9, var1.textureWidth, var1.textureHeight
        );
        this.faces[3] = new Polygon(
            new Vertex[]{var17, var18, var22, var21}, var2 + var9 + var7, var3 + var9, var2 + var9 + var7 + var7, var3, var1.textureWidth, var1.textureHeight
        );
        this.faces[4] = new Polygon(
            new Vertex[]{var16, var30, var18, var17}, var2 + var9, var3 + var9, var2 + var9 + var7, var3 + var9 + var8, var1.textureWidth, var1.textureHeight
        );
        this.faces[5] = new Polygon(
            new Vertex[]{var19, var20, var21, var22},
            var2 + var9 + var7 + var9,
            var3 + var9,
            var2 + var9 + var7 + var9 + var7,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        if (var11) {
            for (int var23 = 0; var23 < this.faces.length; var23++) {
                this.faces[var23].flip();
            }
        }
    }

    public void compile(BufferBuilder var1, float var2) {
        for (int var3 = 0; var3 < this.faces.length; var3++) {
            this.faces[var3].compile(var1, var2);
        }
    }

    public Box setId(String var1) {
        this.id = var1;
        return this;
    }
}


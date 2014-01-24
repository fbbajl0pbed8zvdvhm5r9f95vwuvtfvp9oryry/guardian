package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.Tesselator;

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
        this.minX = var4;
        this.minY = var5;
        this.minZ = var6;
        this.maxX = var4 + var7;
        this.maxY = var5 + var8;
        this.maxZ = var6 + var9;
        this.vertices = new Vertex[8];
        this.faces = new Polygon[6];
        float var11 = var4 + var7;
        float var12 = var5 + var8;
        float var13 = var6 + var9;
        var4 -= var10;
        var5 -= var10;
        var6 -= var10;
        var11 += var10;
        var12 += var10;
        var13 += var10;
        if (var1.flipped) {
            float var14 = var11;
            var11 = var4;
            var4 = var14;
        }

        Vertex var29 = new Vertex(var4, var5, var6, 0.0F, 0.0F);
        Vertex var15 = new Vertex(var11, var5, var6, 0.0F, 8.0F);
        Vertex var16 = new Vertex(var11, var12, var6, 8.0F, 8.0F);
        Vertex var17 = new Vertex(var4, var12, var6, 8.0F, 0.0F);
        Vertex var18 = new Vertex(var4, var5, var13, 0.0F, 0.0F);
        Vertex var19 = new Vertex(var11, var5, var13, 0.0F, 8.0F);
        Vertex var20 = new Vertex(var11, var12, var13, 8.0F, 8.0F);
        Vertex var21 = new Vertex(var4, var12, var13, 8.0F, 0.0F);
        this.vertices[0] = var29;
        this.vertices[1] = var15;
        this.vertices[2] = var16;
        this.vertices[3] = var17;
        this.vertices[4] = var18;
        this.vertices[5] = var19;
        this.vertices[6] = var20;
        this.vertices[7] = var21;
        this.faces[0] = new Polygon(
            new Vertex[]{var19, var15, var16, var20},
            var2 + var9 + var7,
            var3 + var9,
            var2 + var9 + var7 + var9,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        this.faces[1] = new Polygon(
            new Vertex[]{var29, var18, var21, var17}, var2, var3 + var9, var2 + var9, var3 + var9 + var8, var1.textureWidth, var1.textureHeight
        );
        this.faces[2] = new Polygon(
            new Vertex[]{var19, var18, var29, var15}, var2 + var9, var3, var2 + var9 + var7, var3 + var9, var1.textureWidth, var1.textureHeight
        );
        this.faces[3] = new Polygon(
            new Vertex[]{var16, var17, var21, var20}, var2 + var9 + var7, var3 + var9, var2 + var9 + var7 + var7, var3, var1.textureWidth, var1.textureHeight
        );
        this.faces[4] = new Polygon(
            new Vertex[]{var15, var29, var17, var16}, var2 + var9, var3 + var9, var2 + var9 + var7, var3 + var9 + var8, var1.textureWidth, var1.textureHeight
        );
        this.faces[5] = new Polygon(
            new Vertex[]{var18, var19, var20, var21},
            var2 + var9 + var7 + var9,
            var3 + var9,
            var2 + var9 + var7 + var9 + var7,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        if (var1.flipped) {
            for (int var22 = 0; var22 < this.faces.length; var22++) {
                this.faces[var22].flip();
            }
        }
    }

    public void compile(Tesselator var1, float var2) {
        for (int var3 = 0; var3 < this.faces.length; var3++) {
            this.faces[var3].compile(var1, var2);
        }
    }

    public Box setId(String var1) {
        this.id = var1;
        return this;
    }
}


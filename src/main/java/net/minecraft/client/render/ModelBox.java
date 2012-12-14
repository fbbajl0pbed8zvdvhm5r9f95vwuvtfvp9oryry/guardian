package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.util.TexturedQuad;
import net.minecraft.client.util.math.TexturePosition;

@Environment(EnvType.CLIENT)
public class ModelBox {
    private TexturePosition[] positions;
    private TexturedQuad[] quads;
    public final float minX;
    public final float minY;
    public final float minZ;
    public final float maxX;
    public final float maxY;
    public final float maxZ;
    public String name;

    public ModelBox(ModelPart var1, int var2, int var3, float var4, float var5, float var6, int var7, int var8, int var9, float var10) {
        this.minX = var4;
        this.minY = var5;
        this.minZ = var6;
        this.maxX = var4 + var7;
        this.maxY = var5 + var8;
        this.maxZ = var6 + var9;
        this.positions = new TexturePosition[8];
        this.quads = new TexturedQuad[6];
        float var11 = var4 + var7;
        float var12 = var5 + var8;
        float var13 = var6 + var9;
        var4 -= var10;
        var5 -= var10;
        var6 -= var10;
        var11 += var10;
        var12 += var10;
        var13 += var10;
        if (var1.mirror) {
            float var14 = var11;
            var11 = var4;
            var4 = var14;
        }

        TexturePosition var29 = new TexturePosition(var4, var5, var6, 0.0F, 0.0F);
        TexturePosition var15 = new TexturePosition(var11, var5, var6, 0.0F, 8.0F);
        TexturePosition var16 = new TexturePosition(var11, var12, var6, 8.0F, 8.0F);
        TexturePosition var17 = new TexturePosition(var4, var12, var6, 8.0F, 0.0F);
        TexturePosition var18 = new TexturePosition(var4, var5, var13, 0.0F, 0.0F);
        TexturePosition var19 = new TexturePosition(var11, var5, var13, 0.0F, 8.0F);
        TexturePosition var20 = new TexturePosition(var11, var12, var13, 8.0F, 8.0F);
        TexturePosition var21 = new TexturePosition(var4, var12, var13, 8.0F, 0.0F);
        this.positions[0] = var29;
        this.positions[1] = var15;
        this.positions[2] = var16;
        this.positions[3] = var17;
        this.positions[4] = var18;
        this.positions[5] = var19;
        this.positions[6] = var20;
        this.positions[7] = var21;
        this.quads[0] = new TexturedQuad(
            new TexturePosition[]{var19, var15, var16, var20},
            var2 + var9 + var7,
            var3 + var9,
            var2 + var9 + var7 + var9,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        this.quads[1] = new TexturedQuad(
            new TexturePosition[]{var29, var18, var21, var17}, var2, var3 + var9, var2 + var9, var3 + var9 + var8, var1.textureWidth, var1.textureHeight
        );
        this.quads[2] = new TexturedQuad(
            new TexturePosition[]{var19, var18, var29, var15}, var2 + var9, var3, var2 + var9 + var7, var3 + var9, var1.textureWidth, var1.textureHeight
        );
        this.quads[3] = new TexturedQuad(
            new TexturePosition[]{var16, var17, var21, var20},
            var2 + var9 + var7,
            var3 + var9,
            var2 + var9 + var7 + var7,
            var3,
            var1.textureWidth,
            var1.textureHeight
        );
        this.quads[4] = new TexturedQuad(
            new TexturePosition[]{var15, var29, var17, var16},
            var2 + var9,
            var3 + var9,
            var2 + var9 + var7,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        this.quads[5] = new TexturedQuad(
            new TexturePosition[]{var18, var19, var20, var21},
            var2 + var9 + var7 + var9,
            var3 + var9,
            var2 + var9 + var7 + var9 + var7,
            var3 + var9 + var8,
            var1.textureWidth,
            var1.textureHeight
        );
        if (var1.mirror) {
            for (int var22 = 0; var22 < this.quads.length; var22++) {
                this.quads[var22].mirror();
            }
        }
    }

    public void method_1184(Tessellator var1, float var2) {
        for (int var3 = 0; var3 < this.quads.length; var3++) {
            this.quads[var3].method_1179(var1, var2);
        }
    }

    public ModelBox setName(String var1) {
        this.name = var1;
        return this;
    }
}


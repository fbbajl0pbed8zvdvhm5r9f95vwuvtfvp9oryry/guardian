package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.math.TexturePosition;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TexturedQuad {
    public TexturePosition[] positions;
    public int size;
    private boolean field_1507;

    public TexturedQuad(TexturePosition[] var1) {
        this.positions = var1;
        this.size = var1.length;
    }

    public TexturedQuad(TexturePosition[] var1, int var2, int var3, int var4, int var5, float var6, float var7) {
        this(var1);
        float var8 = 0.0F / var6;
        float var9 = 0.0F / var7;
        var1[0] = var1[0].withUv(var4 / var6 - var8, var3 / var7 + var9);
        var1[1] = var1[1].withUv(var2 / var6 + var8, var3 / var7 + var9);
        var1[2] = var1[2].withUv(var2 / var6 + var8, var5 / var7 - var9);
        var1[3] = var1[3].withUv(var4 / var6 - var8, var5 / var7 - var9);
    }

    public void mirror() {
        TexturePosition[] var1 = new TexturePosition[this.positions.length];

        for (int var2 = 0; var2 < this.positions.length; var2++) {
            var1[var2] = this.positions[this.positions.length - var2 - 1];
        }

        this.positions = var1;
    }

    public void draw(BufferBuilder var1, float var2) {
        Vec3d var3 = this.positions[1].position.reverseSubtract(this.positions[0].position);
        Vec3d var4 = this.positions[1].position.reverseSubtract(this.positions[2].position);
        Vec3d var5 = var4.crossProduct(var3).normalize();
        var1.method_21806();
        if (this.field_1507) {
            var1.method_21808(-((float)var5.x), -((float)var5.y), -((float)var5.z));
        } else {
            var1.method_21808((float)var5.x, (float)var5.y, (float)var5.z);
        }

        for (int var6 = 0; var6 < 4; var6++) {
            TexturePosition var7 = this.positions[var6];
            var1.method_9728(var7.position.x * var2, var7.position.y * var2, var7.position.z * var2, var7.u, var7.v);
        }

        Tessellator.getInstance().method_9927();
    }
}


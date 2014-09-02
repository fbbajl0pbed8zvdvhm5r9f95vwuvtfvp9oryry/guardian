package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class Frustum extends BaseFrustum {
    private static Frustum instance = new Frustum();
    private FloatBuffer projectionBuffer = GlAllocationUtils.allocateFloatBuffer(16);
    private FloatBuffer modelBuffer = GlAllocationUtils.allocateFloatBuffer(16);
    private FloatBuffer field_2075 = GlAllocationUtils.allocateFloatBuffer(16);

    public static BaseFrustum getInstance() {
        instance.start();
        return instance;
    }

    private void normalize(float[] var1) {
        float var2 = MathHelper.sqrt(var1[0] * var1[0] + var1[1] * var1[1] + var1[2] * var1[2]);
        var1[0] /= var2;
        var1[1] /= var2;
        var1[2] /= var2;
        var1[3] /= var2;
    }

    public void start() {
        ((Buffer)this.projectionBuffer).clear();
        ((Buffer)this.modelBuffer).clear();
        ((Buffer)this.field_2075).clear();
        GlStateManager.getFloat(2983, this.projectionBuffer);
        GlStateManager.getFloat(2982, this.modelBuffer);
        float[] var1 = this.projectionMatrix;
        float[] var2 = this.modelMatrix;
        ((Buffer)this.projectionBuffer).flip().limit(16);
        this.projectionBuffer.get(var1);
        ((Buffer)this.modelBuffer).flip().limit(16);
        this.modelBuffer.get(var2);
        this.clipMatrix[0] = var2[0] * var1[0] + var2[1] * var1[4] + var2[2] * var1[8] + var2[3] * var1[12];
        this.clipMatrix[1] = var2[0] * var1[1] + var2[1] * var1[5] + var2[2] * var1[9] + var2[3] * var1[13];
        this.clipMatrix[2] = var2[0] * var1[2] + var2[1] * var1[6] + var2[2] * var1[10] + var2[3] * var1[14];
        this.clipMatrix[3] = var2[0] * var1[3] + var2[1] * var1[7] + var2[2] * var1[11] + var2[3] * var1[15];
        this.clipMatrix[4] = var2[4] * var1[0] + var2[5] * var1[4] + var2[6] * var1[8] + var2[7] * var1[12];
        this.clipMatrix[5] = var2[4] * var1[1] + var2[5] * var1[5] + var2[6] * var1[9] + var2[7] * var1[13];
        this.clipMatrix[6] = var2[4] * var1[2] + var2[5] * var1[6] + var2[6] * var1[10] + var2[7] * var1[14];
        this.clipMatrix[7] = var2[4] * var1[3] + var2[5] * var1[7] + var2[6] * var1[11] + var2[7] * var1[15];
        this.clipMatrix[8] = var2[8] * var1[0] + var2[9] * var1[4] + var2[10] * var1[8] + var2[11] * var1[12];
        this.clipMatrix[9] = var2[8] * var1[1] + var2[9] * var1[5] + var2[10] * var1[9] + var2[11] * var1[13];
        this.clipMatrix[10] = var2[8] * var1[2] + var2[9] * var1[6] + var2[10] * var1[10] + var2[11] * var1[14];
        this.clipMatrix[11] = var2[8] * var1[3] + var2[9] * var1[7] + var2[10] * var1[11] + var2[11] * var1[15];
        this.clipMatrix[12] = var2[12] * var1[0] + var2[13] * var1[4] + var2[14] * var1[8] + var2[15] * var1[12];
        this.clipMatrix[13] = var2[12] * var1[1] + var2[13] * var1[5] + var2[14] * var1[9] + var2[15] * var1[13];
        this.clipMatrix[14] = var2[12] * var1[2] + var2[13] * var1[6] + var2[14] * var1[10] + var2[15] * var1[14];
        this.clipMatrix[15] = var2[12] * var1[3] + var2[13] * var1[7] + var2[14] * var1[11] + var2[15] * var1[15];
        float[] var3 = this.homogeneousCoordinates[0];
        var3[0] = this.clipMatrix[3] - this.clipMatrix[0];
        var3[1] = this.clipMatrix[7] - this.clipMatrix[4];
        var3[2] = this.clipMatrix[11] - this.clipMatrix[8];
        var3[3] = this.clipMatrix[15] - this.clipMatrix[12];
        this.normalize(var3);
        float[] var4 = this.homogeneousCoordinates[1];
        var4[0] = this.clipMatrix[3] + this.clipMatrix[0];
        var4[1] = this.clipMatrix[7] + this.clipMatrix[4];
        var4[2] = this.clipMatrix[11] + this.clipMatrix[8];
        var4[3] = this.clipMatrix[15] + this.clipMatrix[12];
        this.normalize(var4);
        float[] var5 = this.homogeneousCoordinates[2];
        var5[0] = this.clipMatrix[3] + this.clipMatrix[1];
        var5[1] = this.clipMatrix[7] + this.clipMatrix[5];
        var5[2] = this.clipMatrix[11] + this.clipMatrix[9];
        var5[3] = this.clipMatrix[15] + this.clipMatrix[13];
        this.normalize(var5);
        float[] var6 = this.homogeneousCoordinates[3];
        var6[0] = this.clipMatrix[3] - this.clipMatrix[1];
        var6[1] = this.clipMatrix[7] - this.clipMatrix[5];
        var6[2] = this.clipMatrix[11] - this.clipMatrix[9];
        var6[3] = this.clipMatrix[15] - this.clipMatrix[13];
        this.normalize(var6);
        float[] var7 = this.homogeneousCoordinates[4];
        var7[0] = this.clipMatrix[3] - this.clipMatrix[2];
        var7[1] = this.clipMatrix[7] - this.clipMatrix[6];
        var7[2] = this.clipMatrix[11] - this.clipMatrix[10];
        var7[3] = this.clipMatrix[15] - this.clipMatrix[14];
        this.normalize(var7);
        float[] var8 = this.homogeneousCoordinates[5];
        var8[0] = this.clipMatrix[3] + this.clipMatrix[2];
        var8[1] = this.clipMatrix[7] + this.clipMatrix[6];
        var8[2] = this.clipMatrix[11] + this.clipMatrix[10];
        var8[3] = this.clipMatrix[15] + this.clipMatrix[14];
        this.normalize(var8);
    }
}


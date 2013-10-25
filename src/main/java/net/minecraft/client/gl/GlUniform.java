package net.minecraft.client.gl;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import javax.vecmath.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL21;

@Environment(EnvType.CLIENT)
public class GlUniform {
    private static final Logger LOGGER = LogManager.getLogger();
    private int loc;
    private final int count;
    private final int dataType;
    private final IntBuffer intData;
    private final FloatBuffer floatData;
    private final String name;
    private boolean stateDirty;
    private final JsonGlProgram program;

    public GlUniform(String var1, int var2, int var3, JsonGlProgram var4) {
        this.name = var1;
        this.count = var3;
        this.dataType = var2;
        this.program = var4;
        if (var2 <= 3) {
            this.intData = BufferUtils.createIntBuffer(var3);
            this.floatData = null;
        } else {
            this.intData = null;
            this.floatData = BufferUtils.createFloatBuffer(var3);
        }

        this.loc = -1;
        this.markStateDirty();
    }

    private void markStateDirty() {
        this.stateDirty = true;
        if (this.program != null) {
            this.program.markUniformsDirty();
        }
    }

    public static int getTypeIndex(String var0) {
        byte var1 = -1;
        if (var0.equals("int")) {
            var1 = 0;
        } else if (var0.equals("float")) {
            var1 = 4;
        } else if (var0.startsWith("matrix")) {
            if (var0.endsWith("2x2")) {
                var1 = 8;
            } else if (var0.endsWith("3x3")) {
                var1 = 9;
            } else if (var0.endsWith("4x4")) {
                var1 = 10;
            } else if (var0.endsWith("2x3")) {
                var1 = 11;
            } else if (var0.endsWith("2x4")) {
                var1 = 12;
            } else if (var0.endsWith("3x2")) {
                var1 = 13;
            } else if (var0.endsWith("3x4")) {
                var1 = 14;
            } else if (var0.endsWith("4x2")) {
                var1 = 15;
            } else if (var0.endsWith("4x3")) {
                var1 = 16;
            }
        }

        return var1;
    }

    public void setLoc(int var1) {
        this.loc = var1;
    }

    public String getName() {
        return this.name;
    }

    public void set(float var1) {
        ((Buffer)this.floatData).position(0);
        this.floatData.put(0, var1);
        this.markStateDirty();
    }

    public void set(float var1, float var2) {
        ((Buffer)this.floatData).position(0);
        this.floatData.put(0, var1);
        this.floatData.put(1, var2);
        this.markStateDirty();
    }

    public void set(float var1, float var2, float var3) {
        ((Buffer)this.floatData).position(0);
        this.floatData.put(0, var1);
        this.floatData.put(1, var2);
        this.floatData.put(2, var3);
        this.markStateDirty();
    }

    public void set(float var1, float var2, float var3, float var4) {
        ((Buffer)this.floatData).position(0);
        this.floatData.put(var1);
        this.floatData.put(var2);
        this.floatData.put(var3);
        this.floatData.put(var4);
        ((Buffer)this.floatData).flip();
        this.markStateDirty();
    }

    public void setForDataType(float var1, float var2, float var3, float var4) {
        ((Buffer)this.floatData).position(0);
        if (this.dataType >= 4) {
            this.floatData.put(0, var1);
        }

        if (this.dataType >= 5) {
            this.floatData.put(1, var2);
        }

        if (this.dataType >= 6) {
            this.floatData.put(2, var3);
        }

        if (this.dataType >= 7) {
            this.floatData.put(3, var4);
        }

        this.markStateDirty();
    }

    public void set(int var1, int var2, int var3, int var4) {
        ((Buffer)this.intData).position(0);
        if (this.dataType >= 0) {
            this.intData.put(0, var1);
        }

        if (this.dataType >= 1) {
            this.intData.put(1, var2);
        }

        if (this.dataType >= 2) {
            this.intData.put(2, var3);
        }

        if (this.dataType >= 3) {
            this.intData.put(3, var4);
        }

        this.markStateDirty();
    }

    public void set(float[] var1) {
        if (var1.length < this.count) {
            LOGGER.warn("Uniform.set called with a too-small value array (expected " + this.count + ", got " + var1.length + "). Ignoring.");
        } else {
            ((Buffer)this.floatData).position(0);
            this.floatData.put(var1);
            ((Buffer)this.floatData).position(0);
            this.markStateDirty();
        }
    }

    public void set(
        float var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12,
        float var13,
        float var14,
        float var15,
        float var16
    ) {
        ((Buffer)this.floatData).position(0);
        this.floatData.put(0, var1);
        this.floatData.put(1, var2);
        this.floatData.put(2, var3);
        this.floatData.put(3, var4);
        this.floatData.put(4, var5);
        this.floatData.put(5, var6);
        this.floatData.put(6, var7);
        this.floatData.put(7, var8);
        this.floatData.put(8, var9);
        this.floatData.put(9, var10);
        this.floatData.put(10, var11);
        this.floatData.put(11, var12);
        this.floatData.put(12, var13);
        this.floatData.put(13, var14);
        this.floatData.put(14, var15);
        this.floatData.put(15, var16);
        this.markStateDirty();
    }

    public void method_6983(Matrix4f var1) {
        this.set(
            var1.m00,
            var1.m01,
            var1.m02,
            var1.m03,
            var1.m10,
            var1.m11,
            var1.m12,
            var1.m13,
            var1.m20,
            var1.m21,
            var1.m22,
            var1.m23,
            var1.m30,
            var1.m31,
            var1.m32,
            var1.m33
        );
    }

    public void upload() {
        if (!this.stateDirty) {
        }

        this.stateDirty = false;
        if (this.dataType <= 3) {
            this.uploadInts();
        } else if (this.dataType <= 7) {
            this.uploadFloats();
        } else {
            if (this.dataType > 16) {
                LOGGER.warn("Uniform.upload called, but type value (" + this.dataType + ") is not " + "a valid type. Ignoring.");
                return;
            }

            this.uploadMatrix();
        }
    }

    private void uploadInts() {
        switch (this.dataType) {
            case 0:
                GL20.glUniform1(this.loc, this.intData);
                break;
            case 1:
                GL20.glUniform2(this.loc, this.intData);
                break;
            case 2:
                GL20.glUniform3(this.loc, this.intData);
                break;
            case 3:
                GL20.glUniform4(this.loc, this.intData);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value (" + this.count + ") is " + " not in the range of 1 to 4. Ignoring.");
        }
    }

    private void uploadFloats() {
        switch (this.dataType) {
            case 4:
                GL20.glUniform1(this.loc, this.floatData);
                break;
            case 5:
                GL20.glUniform2(this.loc, this.floatData);
                break;
            case 6:
                GL20.glUniform3(this.loc, this.floatData);
                break;
            case 7:
                GL20.glUniform4(this.loc, this.floatData);
                break;
            default:
                LOGGER.warn("Uniform.upload called, but count value (" + this.count + ") is " + "not in the range of 1 to 4. Ignoring.");
        }
    }

    private void uploadMatrix() {
        switch (this.dataType) {
            case 8:
                GL20.glUniformMatrix2(this.loc, true, this.floatData);
                break;
            case 9:
                GL20.glUniformMatrix3(this.loc, true, this.floatData);
                break;
            case 10:
                GL20.glUniformMatrix4(this.loc, true, this.floatData);
                break;
            case 11:
                GL21.glUniformMatrix2x3(this.loc, true, this.floatData);
                break;
            case 12:
                GL21.glUniformMatrix2x4(this.loc, true, this.floatData);
                break;
            case 13:
                GL21.glUniformMatrix3x2(this.loc, true, this.floatData);
                break;
            case 14:
                GL21.glUniformMatrix3x4(this.loc, true, this.floatData);
                break;
            case 15:
                GL21.glUniformMatrix4x2(this.loc, true, this.floatData);
                break;
            case 16:
                GL21.glUniformMatrix4x3(this.loc, true, this.floatData);
        }
    }
}


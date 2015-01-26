package net.minecraft.client.render.platform;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class MemoryTracker {
    public static synchronized int getLists(int i) {
        int j = GL11.glGenLists(i);
        if (j == 0) {
            int k = GL11.glGetError();
            String string = "No error code reported";
            if (k != 0) {
                string = GLU.gluErrorString(k);
            }

            throw new IllegalStateException("glGenLists returned an ID of 0 for a count of " + i + ", GL error (" + k + "): " + string);
        } else {
            return j;
        }
    }

    public static synchronized void releaseLists(int i, int j) {
        GL11.glDeleteLists(i, j);
    }

    public static synchronized void releaseList(int i) {
        GL11.glDeleteLists(i, 1);
    }

    public static synchronized ByteBuffer createByteBuffer(int i) {
        return ByteBuffer.allocateDirect(i).order(ByteOrder.nativeOrder());
    }

    public static IntBuffer createIntBuffer(int i) {
        return createByteBuffer(i << 2).asIntBuffer();
    }

    public static FloatBuffer createFloatBuffer(int i) {
        return createByteBuffer(i << 2).asFloatBuffer();
    }
}


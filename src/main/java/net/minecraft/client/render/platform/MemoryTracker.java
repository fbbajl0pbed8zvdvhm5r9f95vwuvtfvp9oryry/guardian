package net.minecraft.client.render.platform;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class MemoryTracker {
    public static synchronized int getLists(int i) {
        int j = GlStateManager.genLists(i);
        if (j == 0) {
            int k = GlStateManager.getError();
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
        GlStateManager.deleteLists(i, j);
    }

    public static synchronized void releaseList(int i) {
        releaseLists(i, 1);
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


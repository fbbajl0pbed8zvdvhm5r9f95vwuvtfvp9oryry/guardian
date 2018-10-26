package net.minecraft.client.render.platform;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public class MemoryTracker {
    public static synchronized int getLists(int i) {
        int j = GlStateManager.m_09538430(i);
        if (j == 0) {
            int k = GlStateManager.m_07769953();
            String string = "No error code reported";
            if (k != 0) {
                string = GLX.m_17255296(k);
            }

            throw new IllegalStateException("glGenLists returned an ID of 0 for a count of " + i + ", GL error (" + k + "): " + string);
        } else {
            return j;
        }
    }

    public static synchronized void releaseLists(int i, int j) {
        GlStateManager.m_40556201(i, j);
    }

    public static synchronized void releaseList(int i) {
        releaseLists(i, 1);
    }

    public static synchronized ByteBuffer createByteBuffer(int i) {
        return ByteBuffer.allocateDirect(i).order(ByteOrder.nativeOrder());
    }

    public static FloatBuffer createFloatBuffer(int i) {
        return createByteBuffer(i << 2).asFloatBuffer();
    }
}


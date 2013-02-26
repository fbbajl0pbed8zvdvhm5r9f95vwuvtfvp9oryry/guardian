package net.minecraft.client.render.platform;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MemoryTracker {
    private static final Map LIST_RANGES = new HashMap();
    private static final List LISTS = new ArrayList();

    public static synchronized int getLists(int var0) {
        int var1 = GL11.glGenLists(var0);
        LIST_RANGES.put(var1, var0);
        return var1;
    }

    public static synchronized int genTextures() {
        int var0 = GL11.glGenTextures();
        LISTS.add(var0);
        return var0;
    }

    public static synchronized void releaseList(int var0) {
        GL11.glDeleteLists(var0, (Integer)LIST_RANGES.remove(var0));
    }

    public static synchronized void deleteTextures() {
        for (int var0 = 0; var0 < LISTS.size(); var0++) {
            GL11.glDeleteTextures((Integer)LISTS.get(var0));
        }

        LISTS.clear();
    }

    public static synchronized void releaseLists() {
        for (Entry var1 : LIST_RANGES.entrySet()) {
            GL11.glDeleteLists((Integer)var1.getKey(), (Integer)var1.getValue());
        }

        LIST_RANGES.clear();
        deleteTextures();
    }

    public static synchronized ByteBuffer createByteBuffer(int var0) {
        return ByteBuffer.allocateDirect(var0).order(ByteOrder.nativeOrder());
    }

    public static IntBuffer createIntBuffer(int var0) {
        return createByteBuffer(var0 << 2).asIntBuffer();
    }

    public static FloatBuffer createFloatBuffer(int var0) {
        return createByteBuffer(var0 << 2).asFloatBuffer();
    }
}


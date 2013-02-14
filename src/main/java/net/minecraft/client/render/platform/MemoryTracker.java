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
    private static final Map<Integer, Integer> LIST_RANGES = new HashMap<>();
    private static final List<Integer> LISTS = new ArrayList<>();

    public static synchronized int getLists(int var0) {
        int var1 = GL11.glGenLists(var0);
        LIST_RANGES.put(var1, var0);
        return var1;
    }

    public static synchronized void genTextures(IntBuffer var0) {
        GL11.glGenTextures(var0);

        for (int var1 = var0.position(); var1 < var0.limit(); var1++) {
            LISTS.add(var0.get(var1));
        }
    }

    public static synchronized void releaseList(int var0) {
        GL11.glDeleteLists(var0, LIST_RANGES.remove(var0));
    }

    public static synchronized void releaseLists() {
        for (Entry var1 : LIST_RANGES.entrySet()) {
            GL11.glDeleteLists((Integer)var1.getKey(), (Integer)var1.getValue());
        }

        LIST_RANGES.clear();

        for (int var2 = 0; var2 < LISTS.size(); var2++) {
            GL11.glDeleteTextures(LISTS.get(var2));
        }

        LISTS.clear();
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


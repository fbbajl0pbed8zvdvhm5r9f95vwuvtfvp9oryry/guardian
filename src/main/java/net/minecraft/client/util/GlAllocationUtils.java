package net.minecraft.client.util;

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
public class GlAllocationUtils {
    private static final Map field_911 = new HashMap();
    private static final List field_912 = new ArrayList();

    public static synchronized int genLists(int var0) {
        int var1 = GL11.glGenLists(var0);
        field_911.put(var1, var0);
        return var1;
    }

    public static synchronized int method_4929() {
        int var0 = GL11.glGenTextures();
        field_912.add(var0);
        return var0;
    }

    public static synchronized void deleteSingletonList(int var0) {
        GL11.glDeleteLists(var0, (Integer)field_911.remove(var0));
    }

    public static synchronized void method_4930() {
        for (int var0 = 0; var0 < field_912.size(); var0++) {
            GL11.glDeleteTextures((Integer)field_912.get(var0));
        }

        field_912.clear();
    }

    public static synchronized void method_848() {
        for (Entry var1 : field_911.entrySet()) {
            GL11.glDeleteLists((Integer)var1.getKey(), (Integer)var1.getValue());
        }

        field_911.clear();
        method_4930();
    }

    public static synchronized ByteBuffer allocateByteBuffer(int var0) {
        return ByteBuffer.allocateDirect(var0).order(ByteOrder.nativeOrder());
    }

    public static IntBuffer allocateIntBuffer(int var0) {
        return allocateByteBuffer(var0 << 2).asIntBuffer();
    }

    public static FloatBuffer allocateFloatBuffer(int var0) {
        return allocateByteBuffer(var0 << 2).asFloatBuffer();
    }
}


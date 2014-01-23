import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bbx {
    private static final Map a = Maps.newHashMap();
    private static final List b = Lists.newArrayList();

    public static synchronized int a(int var0) {
        int var1 = GL11.glGenLists(var0);
        a.put(var1, var0);
        return var1;
    }

    public static synchronized void b(int var0) {
        GL11.glDeleteLists(var0, (Integer)a.remove(var0));
    }

    public static synchronized void a() {
        for (Entry var1 : a.entrySet()) {
            GL11.glDeleteLists((Integer)var1.getKey(), (Integer)var1.getValue());
        }

        a.clear();
    }

    public static synchronized ByteBuffer c(int var0) {
        return ByteBuffer.allocateDirect(var0).order(ByteOrder.nativeOrder());
    }

    public static IntBuffer f(int var0) {
        return c(var0 << 2).asIntBuffer();
    }

    public static FloatBuffer h(int var0) {
        return c(var0 << 2).asFloatBuffer();
    }
}


package net.minecraft.client.render.platform;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DebugMemoryUntracker {
    private static final MethodHandle UNTRACK;

    public static void untrack(long l) {
        if (UNTRACK != null) {
            try {
                UNTRACK.invokeExact((long)l);
            } catch (Throwable throwable) {
                throw new RuntimeException(throwable);
            }
        }
    }

    static {
        try {
            Lookup lookup = MethodHandles.lookup();
            Class<?> class_ = Class.forName("org.lwjgl.system.MemoryManage$DebugAllocator");
            Method method = class_.getDeclaredMethod("untrack", long.class);
            method.setAccessible(true);
            Field field = Class.forName("org.lwjgl.system.MemoryUtil$LazyInit").getDeclaredField("ALLOCATOR");
            field.setAccessible(true);
            Object object = field.get(null);
            if (class_.isInstance(object)) {
                UNTRACK = lookup.unreflect(method);
            } else {
                UNTRACK = null;
            }
        } catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException | IllegalAccessException reflectiveOperationException) {
            throw new RuntimeException(reflectiveOperationException);
        }
    }
}


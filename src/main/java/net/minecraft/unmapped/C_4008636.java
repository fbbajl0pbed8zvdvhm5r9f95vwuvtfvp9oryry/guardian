package net.minecraft.unmapped;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_4008636 {
    private static final Map<Long, String> f_5078107 = new HashMap<>();

    public static String m_4760441(long l) {
        return f_5078107.get(l);
    }

    public static void m_3666505(long l) {
        f_5078107.remove(l);
    }

    public static void m_4120244(long l, String string) {
        f_5078107.put(l, string);
    }
}


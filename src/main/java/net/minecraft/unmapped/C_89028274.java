package net.minecraft.unmapped;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_89028274 {
    private static final Map<Long, String> f_28324813 = new HashMap<>();

    public static String m_91941992(long l) {
        return f_28324813.get(l);
    }

    public static void m_26905817(long l) {
        f_28324813.remove(l);
    }

    public static void m_40668633(long l, String string) {
        f_28324813.put(l, string);
    }
}


package net.minecraft.unmapped;

import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_7635500 {
    private static Proxy f_2222605;

    public static Proxy m_2346750() {
        return f_2222605;
    }

    public static void m_6904681(Proxy proxy) {
        if (f_2222605 == null) {
            f_2222605 = proxy;
        }
    }
}


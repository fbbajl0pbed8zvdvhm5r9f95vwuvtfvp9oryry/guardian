package net.minecraft.unmapped;

import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_01175706 {
    private static Proxy f_80109445;

    public static Proxy m_65290380() {
        return f_80109445;
    }

    public static void m_11443185(Proxy proxy) {
        if (f_80109445 == null) {
            f_80109445 = proxy;
        }
    }
}


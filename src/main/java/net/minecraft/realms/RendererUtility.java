package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RendererUtility {
    public static void m_51278085(RealmsButton var0, int var1, int var2) {
        var0.render(var1, var2);
    }
}


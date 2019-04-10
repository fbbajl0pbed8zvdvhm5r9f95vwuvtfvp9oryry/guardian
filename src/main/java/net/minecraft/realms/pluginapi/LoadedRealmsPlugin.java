package net.minecraft.realms.pluginapi;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public interface LoadedRealmsPlugin {
    RealmsScreen m_44668016(RealmsScreen realmsScreen);

    RealmsScreen m_05645732(RealmsScreen realmsScreen);
}


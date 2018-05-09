package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class Realms {
    public static void setScreen(RealmsScreen realmsScreen) {
        Minecraft.getInstance().openScreen(realmsScreen.getWrapped());
    }

    public static void setConnectedToRealms(boolean bl) {
        Minecraft.getInstance().setConnectedToRealms(bl);
    }

    public static void removeServerPack() {
    }
}


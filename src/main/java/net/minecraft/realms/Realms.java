package net.minecraft.realms;

import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class Realms {
    public static boolean isTouchScreen() {
        return Minecraft.getInstance().options.touchscreen;
    }

    public static Proxy getProxy() {
        return Minecraft.getInstance().getNetworkProxy();
    }

    public static String sessionId() {
        Session var0 = Minecraft.getInstance().getSession();
        return var0 == null ? null : var0.getSessionId();
    }

    public static String userName() {
        Session var0 = Minecraft.getInstance().getSession();
        return var0 == null ? null : var0.getUsername();
    }

    public static long currentTimeMillis() {
        return Minecraft.getTime();
    }

    public static String getSessionId() {
        return Minecraft.getInstance().getSession().getSessionId();
    }

    public static String getUUID() {
        return Minecraft.getInstance().getSession().getUuid();
    }

    public static String getName() {
        return Minecraft.getInstance().getSession().getUsername();
    }

    public static String uuidToName(String var0) {
        return Minecraft.getInstance().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(var0), null), false).getName();
    }

    public static void setScreen(RealmsScreen var0) {
        Minecraft.getInstance().openScreen(var0.getProxy());
    }

    public static String getGameDirectoryPath() {
        return Minecraft.getInstance().gameDir.getAbsolutePath();
    }

    public static int survivalId() {
        return WorldSettings__GameMode.SURVIVAL.getId();
    }

    public static int creativeId() {
        return WorldSettings__GameMode.CREATIVE.getId();
    }

    public static int adventureId() {
        return WorldSettings__GameMode.ADVENTURE.getId();
    }

    public static int spectatorId() {
        return WorldSettings__GameMode.SPECTATOR.getId();
    }
}


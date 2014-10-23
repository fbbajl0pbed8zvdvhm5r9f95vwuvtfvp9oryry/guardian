package net.minecraft.realms;

import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Session;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class Realms {
    public static boolean isTouchScreen() {
        return MinecraftClient.getInstance().options.touchscreen;
    }

    public static Proxy getProxy() {
        return MinecraftClient.getInstance().getNetworkProxy();
    }

    public static String sessionId() {
        Session var0 = MinecraftClient.getInstance().getSession();
        return var0 == null ? null : var0.getSessionId();
    }

    public static String userName() {
        Session var0 = MinecraftClient.getInstance().getSession();
        return var0 == null ? null : var0.getUsername();
    }

    public static long currentTimeMillis() {
        return MinecraftClient.getTime();
    }

    public static String getSessionId() {
        return MinecraftClient.getInstance().getSession().getSessionId();
    }

    public static String getUUID() {
        return MinecraftClient.getInstance().getSession().getUuid();
    }

    public static String getName() {
        return MinecraftClient.getInstance().getSession().getUsername();
    }

    public static String uuidToName(String var0) {
        return MinecraftClient.getInstance()
            .getSessionService()
            .fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(var0), null), false)
            .getName();
    }

    public static void setScreen(RealmsScreen var0) {
        MinecraftClient.getInstance().setScreen(var0.getProxy());
    }

    public static String getGameDirectoryPath() {
        return MinecraftClient.getInstance().runDirectory.getAbsolutePath();
    }

    public static int survivalId() {
        return GameMode.SURVIVAL.getGameModeId();
    }

    public static int creativeId() {
        return GameMode.CREATIVE.getGameModeId();
    }

    public static int adventureId() {
        return GameMode.ADVENTURE.getGameModeId();
    }

    public static int spectatorId() {
        return GameMode.SPECTATOR.getGameModeId();
    }
}


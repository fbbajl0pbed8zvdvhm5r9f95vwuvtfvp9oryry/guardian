package net.minecraft.realms;

import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.WorldSettings;

@Environment(EnvType.CLIENT)
public class Realms {
    public static boolean isTouchScreen() {
        return Minecraft.getInstance().options.touchscreen;
    }

    public static Proxy getNetworkProxy() {
        return Minecraft.getInstance().getNetworkProxy();
    }

    public static String getSessionIdNullable() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getSessionId();
    }

    public static String getUsernameNullable() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getUsername();
    }

    public static long getTime() {
        return Minecraft.getTime();
    }

    public static String getSessionId() {
        return Minecraft.getInstance().getSession().getSessionId();
    }

    public static String getSessionUuid() {
        return Minecraft.getInstance().getSession().getUuid();
    }

    public static String getUsername() {
        return Minecraft.getInstance().getSession().getUsername();
    }

    public static String getNameFromUuid(String string) {
        return Minecraft.getInstance().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), null), false).getName();
    }

    public static void setScreen(RealmsScreen realmsScreen) {
        Minecraft.getInstance().openScreen(realmsScreen.getWrapped());
    }

    public static String getGameDirAbsolutePath() {
        return Minecraft.getInstance().gameDir.getAbsolutePath();
    }

    public static int getSurvivalId() {
        return WorldSettings.GameMode.SURVIVAL.getId();
    }

    public static int getCreativeId() {
        return WorldSettings.GameMode.CREATIVE.getId();
    }

    public static int getAdventureId() {
        return WorldSettings.GameMode.ADVENTURE.getId();
    }

    public static int getSpectatorId() {
        return WorldSettings.GameMode.SPECTATOR.getId();
    }

    public static void setConnectedToRealms(boolean bl) {
        Minecraft.getInstance().setConnectedToRealms(bl);
    }

    public static ListenableFuture<Object> downloadServerPack(String string, String string2) {
        return Minecraft.getInstance().getResourcePacks().downloadServerPack(string, string2);
    }

    public static void removeServerPack() {
        Minecraft.getInstance().getResourcePacks().removeServerPack();
    }

    public static boolean areRealmsNotificationsEnabled() {
        return Minecraft.getInstance().options.getBoolean(GameOptions.Option.REALMS_NOTIFICATIONS);
    }

    public static boolean isOnTitleScreen() {
        return Minecraft.getInstance().screen != null && Minecraft.getInstance().screen instanceof TitleScreen;
    }

    public static void removePlayerData(File file) {
        if (file.exists()) {
            try {
                NbtCompound nbtCompound = NbtIo.readCompressed(new FileInputStream(file));
                NbtCompound nbtCompound2 = nbtCompound.getCompound("Data");
                nbtCompound2.remove("Player");
                NbtIo.writeCompressed(nbtCompound, new FileOutputStream(file));
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }
}


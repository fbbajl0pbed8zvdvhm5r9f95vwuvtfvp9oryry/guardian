package net.minecraft.realms;

import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.Proxy;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Utils;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class Realms {
    public static boolean isTouchScreen() {
        return Minecraft.getInstance().options.touchscreen;
    }

    public static Proxy getProxy() {
        return Minecraft.getInstance().getNetworkProxy();
    }

    public static String sessionId() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getSessionId();
    }

    public static String userName() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getUsername();
    }

    public static long currentTimeMillis() {
        return Utils.getTimeMillis();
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

    public static String uuidToName(String string) {
        return Minecraft.getInstance().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), null), false).getName();
    }

    public static <V> ListenableFuture<V> execute(Callable<V> callable) {
        return Minecraft.getInstance().execute(callable);
    }

    public static void execute(Runnable runnable) {
        Minecraft.getInstance().execute(runnable);
    }

    public static void setScreen(RealmsScreen realmsScreen) {
        execute(() -> {
            setScreenDirect(realmsScreen);
            return null;
        });
    }

    public static void setScreenDirect(RealmsScreen realmsScreen) {
        Minecraft.getInstance().openScreen(realmsScreen.getProxy());
    }

    public static String getGameDirectoryPath() {
        return Minecraft.getInstance().gameDir.getAbsolutePath();
    }

    public static int survivalId() {
        return GameMode.SURVIVAL.getId();
    }

    public static int creativeId() {
        return GameMode.CREATIVE.getId();
    }

    public static int adventureId() {
        return GameMode.ADVENTURE.getId();
    }

    public static int spectatorId() {
        return GameMode.SPECTATOR.getId();
    }

    public static void setConnectedToRealms(boolean bl) {
        Minecraft.getInstance().setConnectedToRealms(bl);
    }

    public static ListenableFuture downloadResourcePack(String string, String string2) {
        return Minecraft.getInstance().getResourcePacks().downloadServerPack(string, string2);
    }

    public static void clearResourcePack() {
        Minecraft.getInstance().getResourcePacks().removeServerPack();
    }

    public static boolean getRealmsNotificationsEnabled() {
        return Minecraft.getInstance().options.getBoolean(GameOptions.Option.REALMS_NOTIFICATIONS);
    }

    public static boolean inTitleScreen() {
        return Minecraft.getInstance().screen != null && Minecraft.getInstance().screen instanceof TitleScreen;
    }

    public static void deletePlayerTag(File file) {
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


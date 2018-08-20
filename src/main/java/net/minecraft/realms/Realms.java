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
    public static boolean m_72352775() {
        return Minecraft.getInstance().options.touchscreen;
    }

    public static Proxy m_88013691() {
        return Minecraft.getInstance().getNetworkProxy();
    }

    public static String m_86331480() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getSessionId();
    }

    public static String m_07093479() {
        Session session = Minecraft.getInstance().getSession();
        return session == null ? null : session.getUsername();
    }

    public static long m_25173927() {
        return Utils.getTimeMillis();
    }

    public static String m_89729042() {
        return Minecraft.getInstance().getSession().getSessionId();
    }

    public static String m_33456782() {
        return Minecraft.getInstance().getSession().getUuid();
    }

    public static String m_92587111() {
        return Minecraft.getInstance().getSession().getUsername();
    }

    public static String m_06707206(String string) {
        return Minecraft.getInstance().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), null), false).getName();
    }

    public static <V> ListenableFuture<V> m_55538374(Callable<V> callable) {
        return Minecraft.getInstance().executeTask(callable);
    }

    public static void m_20015322(Runnable runnable) {
        Minecraft.getInstance().executeTask(runnable);
    }

    public static void setScreen(RealmsScreen realmsScreen) {
        m_55538374(() -> {
            m_88653708(realmsScreen);
            return null;
        });
    }

    public static void m_88653708(RealmsScreen realmsScreen) {
        Minecraft.getInstance().openScreen(realmsScreen.getWrapped());
    }

    public static String m_29950367() {
        return Minecraft.getInstance().gameDir.getAbsolutePath();
    }

    public static int m_24521274() {
        return GameMode.SURVIVAL.getId();
    }

    public static int m_91619450() {
        return GameMode.CREATIVE.getId();
    }

    public static int m_02909182() {
        return GameMode.ADVENTURE.getId();
    }

    public static int m_31028087() {
        return GameMode.SPECTATOR.getId();
    }

    public static void setConnectedToRealms(boolean bl) {
        Minecraft.getInstance().setConnectedToRealms(bl);
    }

    public static ListenableFuture m_59345816(String string, String string2) {
        return Minecraft.getInstance().getResourcePacks().downloadServerPack(string, string2);
    }

    public static void removeServerPack() {
        Minecraft.getInstance().getResourcePacks().removeServerPack();
    }

    public static boolean m_33703933() {
        return Minecraft.getInstance().options.getBoolean(GameOptions.Option.REALMS_NOTIFICATIONS);
    }

    public static boolean m_20928277() {
        return Minecraft.getInstance().screen != null && Minecraft.getInstance().screen instanceof TitleScreen;
    }

    public static void m_48283926(File file) {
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


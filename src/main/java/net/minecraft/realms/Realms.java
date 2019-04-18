package net.minecraft.realms;

import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.Proxy;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resource.Identifier;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.util.Utils;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class Realms {
    private static final RepeatedNarrator f_22866669 = new RepeatedNarrator(Duration.ofSeconds(5L));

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

    public static <V> CompletableFuture<V> m_55538374(Supplier<V> supplier) {
        return Minecraft.getInstance().submit(supplier);
    }

    public static void m_20015322(Runnable runnable) {
        Minecraft.getInstance().execute(runnable);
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

    public static CompletableFuture<?> m_59345816(String string, String string2) {
        return Minecraft.getInstance().getResourcePacks().downloadServerPack(string, string2);
    }

    public static void removeServerPack() {
        Minecraft.getInstance().getResourcePacks().removeServerPack();
    }

    public static boolean m_33703933() {
        return Minecraft.getInstance().options.realmsNotifications;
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

    public static void m_18263047(String string) {
        Utils.getOS().openUri(string);
    }

    public static void m_73134060(String string) {
        Minecraft.getInstance().keyboardHandler.setClipboard(string);
    }

    public static String m_15061106() {
        return SharedConstants.m_66841122().getName();
    }

    public static Identifier m_96090710(String string) {
        return new Identifier(string);
    }

    public static String m_59894250(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public static void m_91524756(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void m_58352341(String string) {
        NarratorChatListener narratorChatListener = NarratorChatListener.INSTANCE;
        narratorChatListener.clear();
        narratorChatListener.handle(MessageType.SYSTEM, new LiteralText(m_82380061(string)));
    }

    private static String m_82380061(String string) {
        return string.replace("\\n", System.lineSeparator());
    }

    public static void m_48214290(String... strings) {
        m_75268384(Arrays.asList(strings));
    }

    public static void m_75268384(Iterable<String> iterable) {
        m_58352341(m_40604236(iterable));
    }

    public static String m_40604236(Iterable<String> iterable) {
        return String.join(System.lineSeparator(), iterable);
    }

    public static void m_63669312(String string) {
        f_22866669.m_64361479(m_82380061(string));
    }
}


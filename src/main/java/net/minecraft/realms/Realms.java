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
    private static final RepeatedNarrator REPEATED_NARRATOR = new RepeatedNarrator(Duration.ofSeconds(5L));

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

    public static <V> CompletableFuture<V> execute(Supplier<V> supplier) {
        return Minecraft.getInstance().submit(supplier);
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

    public static CompletableFuture<?> downloadResourcePack(String string, String string2) {
        return Minecraft.getInstance().getResourcePacks().downloadServerPack(string, string2);
    }

    public static void clearResourcePack() {
        Minecraft.getInstance().getResourcePacks().removeServerPack();
    }

    public static boolean getRealmsNotificationsEnabled() {
        return Minecraft.getInstance().options.realmsNotifications;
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

    public static void openUri(String string) {
        Utils.getOS().openUri(string);
    }

    public static void setClipboard(String string) {
        Minecraft.getInstance().keyboardHandler.setClipboard(string);
    }

    public static String getMinecraftVersionString() {
        return SharedConstants.m_0171173().getName();
    }

    public static Identifier resourceLocation(String string) {
        return new Identifier(string);
    }

    public static String getLocalizedString(String string, Object... objects) {
        return I18n.translate(string, objects);
    }

    public static void bind(String string) {
        Identifier identifier = new Identifier(string);
        Minecraft.getInstance().getTextureManager().bind(identifier);
    }

    public static void narrateNow(String string) {
        NarratorChatListener narratorChatListener = NarratorChatListener.INSTANCE;
        narratorChatListener.clear();
        narratorChatListener.handle(MessageType.SYSTEM, new LiteralText(fixNarrationNewlines(string)));
    }

    private static String fixNarrationNewlines(String string) {
        return string.replace("\\n", System.lineSeparator());
    }

    public static void narrateNow(String... strings) {
        narrateNow(Arrays.asList(strings));
    }

    public static void narrateNow(Iterable<String> iterable) {
        narrateNow(joinNarrations(iterable));
    }

    public static String joinNarrations(Iterable<String> iterable) {
        return String.join(System.lineSeparator(), iterable);
    }

    public static void narrateRepeatedly(String string) {
        REPEATED_NARRATOR.narrate(fixNarrationNewlines(string));
    }
}


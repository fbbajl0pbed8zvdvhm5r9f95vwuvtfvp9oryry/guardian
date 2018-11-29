package net.minecraft.realms;

import com.mojang.bridge.game.GameVersion;
import java.lang.reflect.Constructor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_52910124;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsBridge extends RealmsScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen parent;

    public void createMainMenuScreen(Screen screen) {
        this.parent = screen;

        try {
            Class<?> class_ = Class.forName("com.mojang.realmsclient.RealmsMainScreen");
            Constructor<?> constructor = class_.getDeclaredConstructor(RealmsScreen.class);
            constructor.setAccessible(true);
            Object object = constructor.newInstance(this);
            Minecraft.getInstance().openScreen(((RealmsScreen)object).getWrapped());
        } catch (ClassNotFoundException classNotFoundException) {
            LOGGER.error("Realms module missing");
            this.m_89633172();
        } catch (Exception exception) {
            LOGGER.error("Failed to load Realms module", exception);
            this.m_89633172();
        }
    }

    public RealmsScreenProxy createNotificationScreen(Screen screen) {
        try {
            this.parent = screen;
            Class<?> class_ = Class.forName("com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen");
            Constructor<?> constructor = class_.getDeclaredConstructor(RealmsScreen.class);
            constructor.setAccessible(true);
            Object object = constructor.newInstance(this);
            return ((RealmsScreen)object).getWrapped();
        } catch (ClassNotFoundException classNotFoundException) {
            LOGGER.error("Realms module missing");
        } catch (Exception exception) {
            LOGGER.error("Failed to load Realms module", exception);
        }

        return null;
    }

    @Override
    public void init() {
        Minecraft.getInstance().openScreen(this.parent);
    }

    public static void m_12936557(String string) {
        Utils.getOS().openUri(string);
    }

    public static void m_03311615(String string) {
        Minecraft.getInstance().keyboardHandler.setClipboard(string);
    }

    private void m_89633172() {
        Minecraft.getInstance()
            .openScreen(
                new C_52910124(
                    () -> Minecraft.getInstance().openScreen(this.parent),
                    new LiteralText(""),
                    new TranslatableText(SharedConstants.m_66841122().isStable() ? "realms.missing.module.error.text" : "realms.missing.snapshot.error.text")
                )
            );
    }

    public static String m_58806805() {
        return SharedConstants.m_66841122().getName();
    }

    public static GameVersion m_32064902() {
        return SharedConstants.m_66841122();
    }
}


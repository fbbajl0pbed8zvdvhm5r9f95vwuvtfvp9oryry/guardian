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
import net.minecraft.unmapped.C_9764232;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsBridge extends RealmsScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen previousScreen;

    public void switchToRealms(Screen screen) {
        this.previousScreen = screen;

        try {
            Class<?> class_ = Class.forName("com.mojang.realmsclient.RealmsMainScreen");
            Constructor<?> constructor = class_.getDeclaredConstructor(RealmsScreen.class);
            constructor.setAccessible(true);
            Object object = constructor.newInstance(this);
            Minecraft.getInstance().openScreen(((RealmsScreen)object).getProxy());
        } catch (ClassNotFoundException classNotFoundException) {
            LOGGER.error("Realms module missing");
            this.showMissingRealmsErrorScreen();
        } catch (Exception exception) {
            LOGGER.error("Failed to load Realms module", exception);
            this.showMissingRealmsErrorScreen();
        }
    }

    public RealmsScreenProxy getNotificationScreen(Screen screen) {
        try {
            this.previousScreen = screen;
            Class<?> class_ = Class.forName("com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen");
            Constructor<?> constructor = class_.getDeclaredConstructor(RealmsScreen.class);
            constructor.setAccessible(true);
            Object object = constructor.newInstance(this);
            return ((RealmsScreen)object).getProxy();
        } catch (ClassNotFoundException classNotFoundException) {
            LOGGER.error("Realms module missing");
        } catch (Exception exception) {
            LOGGER.error("Failed to load Realms module", exception);
        }

        return null;
    }

    @Override
    public void init() {
        Minecraft.getInstance().openScreen(this.previousScreen);
    }

    public static void openUri(String string) {
        Utils.getOS().openUri(string);
    }

    public static void setClipboard(String string) {
        Minecraft.getInstance().keyboardHandler.setClipboard(string);
    }

    private void showMissingRealmsErrorScreen() {
        Minecraft.getInstance()
            .openScreen(
                new C_9764232(
                    () -> Minecraft.getInstance().openScreen(this.previousScreen),
                    new LiteralText(""),
                    new TranslatableText(SharedConstants.m_0171173().isStable() ? "realms.missing.module.error.text" : "realms.missing.snapshot.error.text")
                )
            );
    }

    public static String getVersionString() {
        return SharedConstants.m_0171173().getName();
    }

    public static GameVersion getCurrentVersion() {
        return SharedConstants.m_0171173();
    }
}


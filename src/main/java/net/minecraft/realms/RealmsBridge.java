package net.minecraft.realms;

import java.lang.reflect.Constructor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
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
        } catch (Exception exception) {
            LOGGER.error("Failed to load Realms module", exception);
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
}


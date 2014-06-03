package net.minecraft.realms;

import java.lang.reflect.Constructor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsBridge extends RealmsScreen {
    private static final Logger LOGGER = LogManager.getLogger();
    private Screen previousScreen;

    public void switchToRealms(Screen var1) {
        this.previousScreen = var1;

        try {
            Class var2 = Class.forName("com.mojang.realmsclient.RealmsMainScreen");
            Constructor var3 = var2.getDeclaredConstructor(RealmsScreen.class);
            var3.setAccessible(true);
            Object var4 = var3.newInstance(this);
            MinecraftClient.getInstance().setScreen((RealmsScreen)var4);
        } catch (Exception var5) {
            LOGGER.error("Realms module missing", var5);
        }
    }

    @Override
    public void init(MinecraftClient var1, int var2, int var3) {
        MinecraftClient.getInstance().setScreen(this.previousScreen);
    }

    @Override
    protected void buttonClicked(RealmsButton var1) {
    }
}


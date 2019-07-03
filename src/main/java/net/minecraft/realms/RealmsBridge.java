package net.minecraft.realms;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.unmapped.C_6161043;
import net.minecraft.unmapped.C_6907936;

@Environment(EnvType.CLIENT)
public class RealmsBridge extends RealmsScreen {
    private Screen previousScreen;

    public void switchToRealms(Screen screen) {
        this.previousScreen = screen;
        Realms.setScreen(new C_6161043(this));
    }

    @Nullable
    public RealmsScreenProxy getNotificationScreen(Screen screen) {
        this.previousScreen = screen;
        return new C_6907936(this).getProxy();
    }

    @Override
    public void init() {
        Minecraft.getInstance().openScreen(this.previousScreen);
    }
}


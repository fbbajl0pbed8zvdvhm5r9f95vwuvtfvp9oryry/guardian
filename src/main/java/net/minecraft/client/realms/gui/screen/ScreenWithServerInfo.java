package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;

@Environment(EnvType.CLIENT)
public abstract class ScreenWithServerInfo extends Screen {
    abstract void setServerInfo(Object object);

    @Override
    public void handleMouse() {
        super.handleMouse();
    }
}


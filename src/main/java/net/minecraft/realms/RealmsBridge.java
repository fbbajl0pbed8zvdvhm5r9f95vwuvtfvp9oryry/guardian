package net.minecraft.realms;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.unmapped.C_00904319;
import net.minecraft.unmapped.C_09149518;

@Environment(EnvType.CLIENT)
public class RealmsBridge extends RealmsScreen {
    private Screen parent;

    public void createMainMenuScreen(Screen screen) {
        this.parent = screen;
        Realms.setScreen(new C_09149518(this));
    }

    @Nullable
    public RealmsScreenProxy createNotificationScreen(Screen screen) {
        this.parent = screen;
        return new C_00904319(this).getWrapped();
    }

    @Override
    public void init() {
        Minecraft.getInstance().openScreen(this.parent);
    }
}


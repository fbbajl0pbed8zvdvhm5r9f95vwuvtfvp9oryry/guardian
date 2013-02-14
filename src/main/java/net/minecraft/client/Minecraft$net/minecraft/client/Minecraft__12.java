package net.minecraft.client.Minecraft$net.minecraft.client;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class Minecraft__12 extends WindowAdapter {
    @Override
    public void windowClosing(WindowEvent var1) {
        System.err.println("Someone is closing me!");
        System.exit(1);
    }
}


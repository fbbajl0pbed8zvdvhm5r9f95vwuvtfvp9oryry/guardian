package net.minecraft.server.dedicated.gui;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServerGui__8230050 implements Runnable {
    DedicatedServerGui__8230050(DedicatedServerGui var1, JTextArea var2, JScrollPane var3, String var4) {
        this.f_6416722 = var1;
        this.f_3557043 = var2;
        this.f_7009871 = var3;
        this.f_1304160 = var4;
    }

    @Override
    public void run() {
        this.f_6416722.appendToConsole(this.f_3557043, this.f_7009871, this.f_1304160);
    }
}


package net.minecraft.server.dedicated.gui;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServerGui__37176266 implements Runnable {
    DedicatedServerGui__37176266(DedicatedServerGui var1, JTextArea var2, JScrollPane var3, String var4) {
        this.f_88346138 = var1;
        this.f_70313657 = var2;
        this.f_57225173 = var3;
        this.f_32061701 = var4;
    }

    @Override
    public void run() {
        this.f_88346138.appendToConsole(this.f_70313657, this.f_57225173, this.f_32061701);
    }
}


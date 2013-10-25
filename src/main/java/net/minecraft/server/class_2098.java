package net.minecraft.server;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;

@Environment(EnvType.SERVER)
class class_2098 implements Runnable {
    class_2098(DedicatedServerGui var1, JTextArea var2, JScrollPane var3, String var4) {
        this.field_8881 = var1;
        this.field_8878 = var2;
        this.field_8879 = var3;
        this.field_8880 = var4;
    }

    @Override
    public void run() {
        this.field_8881.appendToConsole(this.field_8878, this.field_8879, this.field_8880);
    }
}


package net.minecraft.server;

import com.mojang.util.QueueLogAppender;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;

@Environment(EnvType.SERVER)
class class_2097 implements Runnable {
    class_2097(DedicatedServerGui var1, JTextArea var2, JScrollPane var3) {
        this.field_8877 = var1;
        this.field_8875 = var2;
        this.field_8876 = var3;
    }

    @Override
    public void run() {
        String var1;
        while ((var1 = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
            this.field_8877.appendToConsole(this.field_8875, this.field_8876, var1);
        }
    }
}


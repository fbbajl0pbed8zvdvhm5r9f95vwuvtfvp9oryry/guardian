package net.minecraft.server.dedicated.gui;

import com.mojang.util.QueueLogAppender;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServerGui__8368400 implements Runnable {
    DedicatedServerGui__8368400(DedicatedServerGui var1, JTextArea var2, JScrollPane var3) {
        this.f_6169315 = var1;
        this.f_0814072 = var2;
        this.f_6188584 = var3;
    }

    @Override
    public void run() {
        String var1;
        while ((var1 = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
            this.f_6169315.appendToConsole(this.f_0814072, this.f_6188584, var1);
        }
    }
}


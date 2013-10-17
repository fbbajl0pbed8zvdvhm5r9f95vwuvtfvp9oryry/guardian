package net.minecraft.server.dedicated.gui;

import com.mojang.util.QueueLogAppender;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class DedicatedServerGui__52257322 implements Runnable {
    DedicatedServerGui__52257322(DedicatedServerGui var1, JTextArea var2, JScrollPane var3) {
        this.f_58999708 = var1;
        this.f_20295842 = var2;
        this.f_75681393 = var3;
    }

    @Override
    public void run() {
        String var1;
        while ((var1 = QueueLogAppender.getNextLogEvent("ServerGuiConsole")) != null) {
            this.f_58999708.appendToConsole(this.f_20295842, this.f_75681393, var1);
        }
    }
}


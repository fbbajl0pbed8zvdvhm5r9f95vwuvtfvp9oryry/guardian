package net.minecraft.server.dedicated.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.SERVER)
class DedicatedServerGui__59009041 implements ActionListener {
    DedicatedServerGui__59009041(DedicatedServerGui var1, JTextField var2) {
        this.f_70176043 = var1;
        this.f_17501648 = var2;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        String var2 = this.f_17501648.getText().trim();
        if (var2.length() > 0) {
            DedicatedServerGui.getServerFrom(this.f_70176043).queueCommand(var2, MinecraftServer.getInstance());
        }

        this.f_17501648.setText("");
    }
}


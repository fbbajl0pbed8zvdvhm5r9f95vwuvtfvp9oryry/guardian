package net.minecraft;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JTextField;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;

@Environment(EnvType.SERVER)
class class_4935 implements ActionListener {
    class_4935(DedicatedServerGui var1, JTextField var2) {
        this.field_2757 = var1;
        this.field_2756 = var2;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        String var2 = this.field_2756.getText().trim();
        if (var2.length() > 0) {
            DedicatedServerGui.method_2081(this.field_2757).enqueueCommand(var2, MinecraftServer.getServer());
        }

        this.field_2756.setText("");
    }
}


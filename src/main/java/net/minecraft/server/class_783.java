package net.minecraft.server;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.gui.PlayerStatsGui;

@Environment(EnvType.SERVER)
class class_783 implements ActionListener {
    class_783(PlayerStatsGui var1) {
        this.field_2766 = var1;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        PlayerStatsGui.method_2087(this.field_2766);
    }
}


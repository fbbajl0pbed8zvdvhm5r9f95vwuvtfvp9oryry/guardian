package net.minecraft.server.dedicated.gui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
class PlayerStatsGui__94457548 implements ActionListener {
    PlayerStatsGui__94457548(PlayerStatsGui var1) {
        this.playerStatsGui = var1;
    }

    @Override
    public void actionPerformed(ActionEvent var1) {
        PlayerStatsGui.update(this.playerStatsGui);
    }
}


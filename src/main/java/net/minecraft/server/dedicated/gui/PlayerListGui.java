package net.minecraft.server.dedicated.gui;

import java.util.Vector;
import javax.swing.JList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.Tickable;

@Environment(EnvType.SERVER)
public class PlayerListGui extends JList implements Tickable {
    private MinecraftServer server;
    private int tick = 0;

    public PlayerListGui(MinecraftServer var1) {
        this.server = var1;
        var1.addTickable(this);
    }

    @Override
    public void tick() {
        if (this.tick++ % 20 == 0) {
            Vector var1 = new Vector();

            for (int var2 = 0; var2 < this.server.getPlayerManager().players.size(); var2++) {
                var1.add(((ServerPlayerEntity)this.server.getPlayerManager().players.get(var2)).getCommandSourceName());
            }

            this.setListData(var1);
        }
    }
}


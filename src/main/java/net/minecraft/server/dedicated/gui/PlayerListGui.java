package net.minecraft.server.dedicated.gui;

import java.util.Vector;
import javax.swing.JList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tickable;

@Environment(EnvType.SERVER)
public class PlayerListGui extends JList<String> implements Tickable {
    private final MinecraftServer server;
    private int tick;

    public PlayerListGui(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        minecraftServer.addTickable(this);
    }

    @Override
    public void tick() {
        if (this.tick++ % 20 == 0) {
            Vector<String> vector = new Vector<>();

            for (int i = 0; i < this.server.getPlayerManager().getAll().size(); i++) {
                vector.add(this.server.getPlayerManager().getAll().get(i).getGameProfile().getName());
            }

            this.setListData(vector);
        }
    }
}


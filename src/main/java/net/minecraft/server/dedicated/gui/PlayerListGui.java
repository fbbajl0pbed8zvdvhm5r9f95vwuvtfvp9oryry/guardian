package net.minecraft.server.dedicated.gui;

import java.util.Vector;
import javax.swing.JList;
import net.minecraft.server.MinecraftServer;

public class PlayerListGui extends JList<String> {
    private final MinecraftServer server;
    private int tick;

    public PlayerListGui(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        minecraftServer.addTickable(this::m_93893652);
    }

    public void m_93893652() {
        if (this.tick++ % 20 == 0) {
            Vector<String> vector = new Vector<>();

            for (int i = 0; i < this.server.getPlayerManager().getAll().size(); i++) {
                vector.add(this.server.getPlayerManager().getAll().get(i).getGameProfile().getName());
            }

            this.setListData(vector);
        }
    }
}


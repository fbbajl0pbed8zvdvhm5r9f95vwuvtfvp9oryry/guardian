package net.minecraft.server.dedicated.gui;

import java.util.Vector;
import javax.swing.JList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tickable;

@Environment(EnvType.SERVER)
public class PlayerListGui extends JList implements Tickable {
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

            for (int i = 0; i < this.server.getPlayerManager().getPlayers().size(); i++) {
                vector.add(this.server.getPlayerManager().getPlayers().get(i).getTranslationKey());
            }

            this.setListData(vector);
        }
    }
}


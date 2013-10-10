package net.minecraft.server;

import net.minecraft.text.Text;

public class ServerStatus {
    private Text description;
    private ServerStatus__Players players;
    private ServerStatus__Version version;
    private String favicon;

    public Text getDescription() {
        return this.description;
    }

    public void setDescription(Text var1) {
        this.description = var1;
    }

    public ServerStatus__Players getPlayers() {
        return this.players;
    }

    public void setPlayers(ServerStatus__Players var1) {
        this.players = var1;
    }

    public ServerStatus__Version getVersion() {
        return this.version;
    }

    public void setVersion(ServerStatus__Version var1) {
        this.version = var1;
    }

    public void setFavicon(String var1) {
        this.favicon = var1;
    }

    public String getFavicon() {
        return this.favicon;
    }
}


package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;

public class BannedPlayerList extends ServerConfigList<PlayerConfigEntry, BannedPlayerEntry> {
    public BannedPlayerList(File file) {
        super(file);
    }

    @Override
    protected ServerConfigEntry<PlayerConfigEntry> fromJson(JsonObject json) {
        return new BannedPlayerEntry(json);
    }

    public boolean contains(PlayerConfigEntry player) {
        return this.contains(player);
    }

    @Override
    public String[] getNames() {
        return this.values().stream().map(ServerConfigEntry::getKey).filter(Objects::nonNull).map(PlayerConfigEntry::name).toArray(String[]::new);
    }

    protected String toString(PlayerConfigEntry playerConfigEntry) {
        return playerConfigEntry.id().toString();
    }
}


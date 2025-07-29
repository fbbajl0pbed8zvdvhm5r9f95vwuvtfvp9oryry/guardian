package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;

public class Whitelist extends ServerConfigList<PlayerConfigEntry, WhitelistEntry> {
    public Whitelist(File file) {
        super(file);
    }

    @Override
    protected ServerConfigEntry<PlayerConfigEntry> fromJson(JsonObject json) {
        return new WhitelistEntry(json);
    }

    public boolean isAllowed(PlayerConfigEntry playerConfigEntry) {
        return this.contains(playerConfigEntry);
    }

    @Override
    public String[] getNames() {
        return this.values().stream().map(ServerConfigEntry::getKey).filter(Objects::nonNull).map(PlayerConfigEntry::name).toArray(String[]::new);
    }

    protected String toString(PlayerConfigEntry playerConfigEntry) {
        return playerConfigEntry.id().toString();
    }
}


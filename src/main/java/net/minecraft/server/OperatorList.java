package net.minecraft.server;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;

public class OperatorList extends ServerConfigList<PlayerConfigEntry, OperatorEntry> {
    public OperatorList(File file) {
        super(file);
    }

    @Override
    protected ServerConfigEntry<PlayerConfigEntry> fromJson(JsonObject json) {
        return new OperatorEntry(json);
    }

    @Override
    public String[] getNames() {
        return this.values().stream().map(ServerConfigEntry::getKey).filter(Objects::nonNull).map(PlayerConfigEntry::name).toArray(String[]::new);
    }

    public boolean canBypassPlayerLimit(PlayerConfigEntry playerConfigEntry) {
        OperatorEntry operatorEntry = this.get(playerConfigEntry);
        return operatorEntry != null ? operatorEntry.canBypassPlayerLimit() : false;
    }

    protected String toString(PlayerConfigEntry playerConfigEntry) {
        return playerConfigEntry.id().toString();
    }
}


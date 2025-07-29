package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;

public class ServerOpList extends StoredUserList<NameAndId, ServerOpListEntry> {
    public ServerOpList(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<NameAndId> createEntry(JsonObject jsonObject) {
        return new ServerOpListEntry(jsonObject);
    }

    @Override
    public String[] getUserList() {
        return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(NameAndId::name).toArray(String[]::new);
    }

    public boolean canBypassPlayerLimit(NameAndId nameAndId) {
        ServerOpListEntry serverOpListEntry = this.get(nameAndId);
        return serverOpListEntry != null ? serverOpListEntry.getBypassesPlayerLimit() : false;
    }

    protected String getKeyForUser(NameAndId nameAndId) {
        return nameAndId.id().toString();
    }
}


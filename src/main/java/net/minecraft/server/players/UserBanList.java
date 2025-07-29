package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;

public class UserBanList extends StoredUserList<NameAndId, UserBanListEntry> {
    public UserBanList(File file) {
        super(file);
    }

    @Override
    protected StoredUserEntry<NameAndId> createEntry(JsonObject jsonObject) {
        return new UserBanListEntry(jsonObject);
    }

    public boolean isBanned(NameAndId nameAndId) {
        return this.contains(nameAndId);
    }

    @Override
    public String[] getUserList() {
        return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(NameAndId::name).toArray(String[]::new);
    }

    protected String getKeyForUser(NameAndId nameAndId) {
        return nameAndId.id().toString();
    }
}


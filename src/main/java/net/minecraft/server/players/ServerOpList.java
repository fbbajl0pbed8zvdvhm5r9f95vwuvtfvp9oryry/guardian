package net.minecraft.server.players;

import com.google.gson.JsonObject;
import java.io.File;
import java.util.Objects;
import net.minecraft.server.notifications.NotificationService;

public class ServerOpList extends StoredUserList<NameAndId, ServerOpListEntry> {
    public ServerOpList(File file, NotificationService notificationService) {
        super(file, notificationService);
    }

    @Override
    protected StoredUserEntry<NameAndId> createEntry(JsonObject entryData) {
        return new ServerOpListEntry(entryData);
    }

    @Override
    public String[] getUserList() {
        return this.getEntries().stream().map(StoredUserEntry::getUser).filter(Objects::nonNull).map(NameAndId::name).toArray(String[]::new);
    }

    public boolean add(ServerOpListEntry entry) {
        if (super.add(entry)) {
            if (entry.getUser() != null) {
                this.notificationService.playerOped(entry);
            }

            return true;
        } else {
            return false;
        }
    }

    public boolean remove(NameAndId key) {
        ServerOpListEntry serverOpListEntry = this.get(key);
        if (super.remove(key)) {
            if (serverOpListEntry != null) {
                this.notificationService.playerDeoped(serverOpListEntry);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void clear() {
        for (ServerOpListEntry serverOpListEntry : this.getEntries()) {
            if (serverOpListEntry.getUser() != null) {
                this.notificationService.playerDeoped(serverOpListEntry);
            }
        }

        super.clear();
    }

    public boolean canBypassPlayerLimit(NameAndId nameAndId) {
        ServerOpListEntry serverOpListEntry = this.get(nameAndId);
        return serverOpListEntry != null ? serverOpListEntry.getBypassesPlayerLimit() : false;
    }

    /**
     * Gets the key value for the given object
     */
    protected String getKeyForUser(NameAndId obj) {
        return obj.id().toString();
    }
}


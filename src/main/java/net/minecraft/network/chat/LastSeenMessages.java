package net.minecraft.network.chat;

import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record LastSeenMessages(List<Entry> entries) {
    public static LastSeenMessages EMPTY = new LastSeenMessages(List.of());
    public static final int LAST_SEEN_MESSAGES_MAX_LENGTH = 5;

    public LastSeenMessages(FriendlyByteBuf friendlyByteBuf) {
        this((List)friendlyByteBuf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 5), Entry::new));
    }

    public LastSeenMessages(List<Entry> list) {
        this.entries = list;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeCollection(this.entries, (friendlyByteBufx, entry) -> {
            entry.write(friendlyByteBufx);
        });
    }

    public void updateHash(DataOutput dataOutput) throws IOException {
        Iterator var2 = this.entries.iterator();

        while(var2.hasNext()) {
            Entry entry = (Entry)var2.next();
            UUID uUID = entry.profileId();
            MessageSignature messageSignature = entry.lastSignature();
            dataOutput.writeByte(70);
            dataOutput.writeLong(uUID.getMostSignificantBits());
            dataOutput.writeLong(uUID.getLeastSignificantBits());
            dataOutput.write(messageSignature.bytes());
        }

    }

    public List<Entry> entries() {
        return this.entries;
    }

    public static record Entry(UUID profileId, MessageSignature lastSignature) {
        public Entry(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readUUID(), new MessageSignature(friendlyByteBuf));
        }

        public Entry(UUID uUID, MessageSignature messageSignature) {
            this.profileId = uUID;
            this.lastSignature = messageSignature;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeUUID(this.profileId);
            this.lastSignature.write(friendlyByteBuf);
        }

        public UUID profileId() {
            return this.profileId;
        }

        public MessageSignature lastSignature() {
            return this.lastSignature;
        }
    }

    public static record Update(LastSeenMessages lastSeen, Optional<Entry> lastReceived) {
        public Update(FriendlyByteBuf friendlyByteBuf) {
            this(new LastSeenMessages(friendlyByteBuf), friendlyByteBuf.readOptional(Entry::new));
        }

        public Update(LastSeenMessages lastSeenMessages, Optional<Entry> optional) {
            this.lastSeen = lastSeenMessages;
            this.lastReceived = optional;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            this.lastSeen.write(friendlyByteBuf);
            friendlyByteBuf.writeOptional(this.lastReceived, (friendlyByteBufx, entry) -> {
                entry.write(friendlyByteBufx);
            });
        }

        public LastSeenMessages lastSeen() {
            return this.lastSeen;
        }

        public Optional<Entry> lastReceived() {
            return this.lastReceived;
        }
    }
}


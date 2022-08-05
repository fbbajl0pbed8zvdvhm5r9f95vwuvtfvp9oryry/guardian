package net.minecraft.network.chat;

import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record LastSeenMessages(List<LastSeenMessages.Entry> entries) {
    public static LastSeenMessages EMPTY = new LastSeenMessages(List.of());
    public static final int LAST_SEEN_MESSAGES_MAX_LENGTH = 5;

    public LastSeenMessages(FriendlyByteBuf buffer) {
        this(buffer.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 5), LastSeenMessages.Entry::new));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeCollection(this.entries, (friendlyByteBuf, entry) -> entry.write(friendlyByteBuf));
    }

    public void updateHash(DataOutput output) throws IOException {
        for (LastSeenMessages.Entry entry : this.entries) {
            UUID uUID = entry.profileId();
            MessageSignature messageSignature = entry.lastSignature();
            output.writeByte(70);
            output.writeLong(uUID.getMostSignificantBits());
            output.writeLong(uUID.getLeastSignificantBits());
            output.write(messageSignature.bytes());
        }
    }

    public record Entry(UUID profileId, MessageSignature lastSignature) {
        public Entry(FriendlyByteBuf buffer) {
            this(buffer.readUUID(), new MessageSignature(buffer));
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeUUID(this.profileId);
            this.lastSignature.write(buffer);
        }
    }

    public record Update(LastSeenMessages lastSeen, Optional<LastSeenMessages.Entry> lastReceived) {
        public Update(FriendlyByteBuf buffer) {
            this(new LastSeenMessages(buffer), buffer.readOptional(LastSeenMessages.Entry::new));
        }

        public void write(FriendlyByteBuf buffer) {
            this.lastSeen.write(buffer);
            buffer.writeOptional(this.lastReceived, (friendlyByteBuf, entry) -> entry.write(friendlyByteBuf));
        }
    }
}


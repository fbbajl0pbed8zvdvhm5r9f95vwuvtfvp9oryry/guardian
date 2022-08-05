package net.minecraft.network.chat;

import java.time.Instant;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Crypt;

public record MessageSigner(UUID profileId, Instant timeStamp, long salt) {
    public MessageSigner(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readInstant(), buffer.readLong());
    }

    public static MessageSigner create(UUID signer) {
        return new MessageSigner(signer, Instant.now(), Crypt.SaltSupplier.getLong());
    }

    public static MessageSigner system() {
        return create(Util.NIL_UUID);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.profileId);
        buffer.writeInstant(this.timeStamp);
        buffer.writeLong(this.salt);
    }

    public boolean isSystem() {
        return this.profileId.equals(Util.NIL_UUID);
    }
}


package net.minecraft.network.chat;

import java.security.SignatureException;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureUpdater;

public record SignedMessageHeader(@Nullable MessageSignature previousSignature, UUID sender) {
    public SignedMessageHeader(FriendlyByteBuf buffer) {
        this(buffer.readNullable(MessageSignature::new), buffer.readUUID());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeNullable(this.previousSignature, (friendlyByteBuf, messageSignature) -> messageSignature.write(friendlyByteBuf));
        buffer.writeUUID(this.sender);
    }

    public void updateSignature(SignatureUpdater.Output output, byte[] bodyDigest) throws SignatureException {
        if (this.previousSignature != null) {
            output.update(this.previousSignature.bytes());
        }

        output.update(UUIDUtil.uuidToByteArray(this.sender));
        output.update(bodyDigest);
    }
}


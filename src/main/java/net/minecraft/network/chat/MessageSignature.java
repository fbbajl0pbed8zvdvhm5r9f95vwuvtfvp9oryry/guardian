package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.bytes.ByteArrays;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Base64;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureValidator;

public record MessageSignature(byte[] bytes) {
    public static final MessageSignature EMPTY = new MessageSignature(ByteArrays.EMPTY_ARRAY);

    public MessageSignature(FriendlyByteBuf buffer) {
        this(buffer.readByteArray());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeByteArray(this.bytes);
    }

    public boolean verify(SignatureValidator validator, SignedMessageHeader header, SignedMessageBody hashBytes) {
        if (!this.isEmpty()) {
            byte[] bs = hashBytes.hash().asBytes();
            return validator.validate(output -> header.updateSignature(output, bs), this.bytes);
        } else {
            return false;
        }
    }

    public boolean verify(SignatureValidator validator, SignedMessageHeader header, byte[] hashBytes) {
        return !this.isEmpty() ? validator.validate(output -> header.updateSignature(output, hashBytes), this.bytes) : false;
    }

    public boolean isEmpty() {
        return this.bytes.length == 0;
    }

    @Nullable
    public ByteBuffer asByteBuffer() {
        return !this.isEmpty() ? ByteBuffer.wrap(this.bytes) : null;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof MessageSignature messageSignature && Arrays.equals(this.bytes, messageSignature.bytes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.bytes);
    }

    @Override
    public String toString() {
        return !this.isEmpty() ? Base64.getEncoder().encodeToString(this.bytes) : "empty";
    }
}


package net.minecraft.network.chat;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Base64;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.SignatureUpdater;
import net.minecraft.util.SignatureValidator;

public record MessageSignature(byte[] bytes) {
    public static final Codec<MessageSignature> CODEC;
    public static final int BYTES = 256;

    public MessageSignature(byte[] bs) {
        Preconditions.checkState(bs.length == 256, "Invalid message signature size");
        this.bytes = bs;
    }

    public static MessageSignature read(FriendlyByteBuf friendlyByteBuf) {
        byte[] bs = new byte[256];
        friendlyByteBuf.readBytes(bs);
        return new MessageSignature(bs);
    }

    public static void write(FriendlyByteBuf friendlyByteBuf, MessageSignature messageSignature) {
        friendlyByteBuf.writeBytes(messageSignature.bytes);
    }

    public boolean verify(SignatureValidator signatureValidator, SignatureUpdater signatureUpdater) {
        return signatureValidator.validate(signatureUpdater, this.bytes);
    }

    public ByteBuffer asByteBuffer() {
        return ByteBuffer.wrap(this.bytes);
    }

    public boolean equals(Object object) {
        boolean var10000;
        if (this != object) {
            label26: {
                if (object instanceof MessageSignature) {
                    MessageSignature messageSignature = (MessageSignature)object;
                    if (Arrays.equals(this.bytes, messageSignature.bytes)) {
                        break label26;
                    }
                }

                var10000 = false;
                return var10000;
            }
        }

        var10000 = true;
        return var10000;
    }

    public int hashCode() {
        return Arrays.hashCode(this.bytes);
    }

    public String toString() {
        return Base64.getEncoder().encodeToString(this.bytes);
    }

    public Packed pack(MessageSignatureCache messageSignatureCache) {
        int i = messageSignatureCache.pack(this);
        return i != -1 ? new Packed(i) : new Packed(this);
    }

    public byte[] bytes() {
        return this.bytes;
    }

    static {
        CODEC = ExtraCodecs.BASE64_STRING.xmap(MessageSignature::new, MessageSignature::bytes);
    }

    public static record Packed(int id, @Nullable MessageSignature fullSignature) {
        public static final int FULL_SIGNATURE = -1;

        public Packed(MessageSignature messageSignature) {
            this(-1, messageSignature);
        }

        public Packed(int i) {
            this(i, (MessageSignature)null);
        }

        public Packed(int i, @Nullable MessageSignature messageSignature) {
            this.id = i;
            this.fullSignature = messageSignature;
        }

        public static Packed read(FriendlyByteBuf friendlyByteBuf) {
            int i = friendlyByteBuf.readVarInt() - 1;
            return i == -1 ? new Packed(MessageSignature.read(friendlyByteBuf)) : new Packed(i);
        }

        public static void write(FriendlyByteBuf friendlyByteBuf, Packed packed) {
            friendlyByteBuf.writeVarInt(packed.id() + 1);
            if (packed.fullSignature() != null) {
                MessageSignature.write(friendlyByteBuf, packed.fullSignature());
            }

        }

        public Optional<MessageSignature> unpack(MessageSignatureCache messageSignatureCache) {
            return this.fullSignature != null ? Optional.of(this.fullSignature) : Optional.ofNullable(messageSignatureCache.unpack(this.id));
        }

        public int id() {
            return this.id;
        }

        @Nullable
        public MessageSignature fullSignature() {
            return this.fullSignature;
        }
    }
}


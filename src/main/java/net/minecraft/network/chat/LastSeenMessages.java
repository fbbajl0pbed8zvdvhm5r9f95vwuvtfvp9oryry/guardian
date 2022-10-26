package net.minecraft.network.chat;

import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import java.security.SignatureException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureUpdater;

public record LastSeenMessages(List<MessageSignature> entries) {
    public static final Codec<LastSeenMessages> CODEC;
    public static LastSeenMessages EMPTY;
    public static final int LAST_SEEN_MESSAGES_MAX_LENGTH = 20;

    public LastSeenMessages(List<MessageSignature> list) {
        this.entries = list;
    }

    public void updateSignature(SignatureUpdater.Output output) throws SignatureException {
        output.update(Ints.toByteArray(this.entries.size()));
        Iterator var2 = this.entries.iterator();

        while(var2.hasNext()) {
            MessageSignature messageSignature = (MessageSignature)var2.next();
            output.update(messageSignature.bytes());
        }

    }

    public Packed pack(MessageSignatureCache messageSignatureCache) {
        return new Packed(this.entries.stream().map((messageSignature) -> {
            return messageSignature.pack(messageSignatureCache);
        }).toList());
    }

    public List<MessageSignature> entries() {
        return this.entries;
    }

    static {
        CODEC = MessageSignature.CODEC.listOf().xmap(LastSeenMessages::new, LastSeenMessages::entries);
        EMPTY = new LastSeenMessages(List.of());
    }

    public static record Packed(List<MessageSignature.Packed> entries) {
        public static final Packed EMPTY = new Packed(List.of());

        public Packed(FriendlyByteBuf friendlyByteBuf) {
            this((List)friendlyByteBuf.readCollection(FriendlyByteBuf.limitValue(ArrayList::new, 20), MessageSignature.Packed::read));
        }

        public Packed(List<MessageSignature.Packed> list) {
            this.entries = list;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeCollection(this.entries, MessageSignature.Packed::write);
        }

        public Optional<LastSeenMessages> unpack(MessageSignatureCache messageSignatureCache) {
            List<MessageSignature> list = new ArrayList(this.entries.size());
            Iterator var3 = this.entries.iterator();

            while(var3.hasNext()) {
                MessageSignature.Packed packed = (MessageSignature.Packed)var3.next();
                Optional<MessageSignature> optional = packed.unpack(messageSignatureCache);
                if (optional.isEmpty()) {
                    return Optional.empty();
                }

                list.add((MessageSignature)optional.get());
            }

            return Optional.of(new LastSeenMessages(list));
        }

        public List<MessageSignature.Packed> entries() {
            return this.entries;
        }
    }

    public static record Update(int offset, BitSet acknowledged) {
        public Update(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readVarInt(), friendlyByteBuf.readFixedBitSet(20));
        }

        public Update(int i, BitSet bitSet) {
            this.offset = i;
            this.acknowledged = bitSet;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeVarInt(this.offset);
            friendlyByteBuf.writeFixedBitSet(this.acknowledged, 20);
        }

        public int offset() {
            return this.offset;
        }

        public BitSet acknowledged() {
            return this.acknowledged;
        }
    }
}


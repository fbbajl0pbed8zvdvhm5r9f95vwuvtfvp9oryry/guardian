package net.minecraft.client.multiplayer.chat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageHeader;

@Environment(EnvType.CLIENT)
public interface LoggedChatMessageLink extends LoggedChatEvent {
    static Header header(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
        return new Header(signedMessageHeader, messageSignature, bs);
    }

    SignedMessageHeader header();

    MessageSignature headerSignature();

    byte[] bodyDigest();

    @Environment(EnvType.CLIENT)
    public static record Header(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) implements LoggedChatMessageLink {
        public Header(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            this.header = signedMessageHeader;
            this.headerSignature = messageSignature;
            this.bodyDigest = bs;
        }

        public SignedMessageHeader header() {
            return this.header;
        }

        public MessageSignature headerSignature() {
            return this.headerSignature;
        }

        public byte[] bodyDigest() {
            return this.bodyDigest;
        }
    }
}


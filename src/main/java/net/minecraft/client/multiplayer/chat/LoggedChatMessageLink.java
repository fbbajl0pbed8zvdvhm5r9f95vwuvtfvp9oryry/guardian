package net.minecraft.client.multiplayer.chat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageHeader;

@Environment(EnvType.CLIENT)
public interface LoggedChatMessageLink extends LoggedChatEvent {
    static LoggedChatMessageLink.Header header(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
        return new LoggedChatMessageLink.Header(header, headerSignature, bodyDigest);
    }

    SignedMessageHeader header();

    MessageSignature headerSignature();

    byte[] bodyDigest();

    @Environment(EnvType.CLIENT)
    record Header(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) implements LoggedChatMessageLink {
    }
}


package net.minecraft.network.chat;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Signer;

public class SignedMessageChain {
    @Nullable
    private MessageSignature previousSignature;

    private Link pack(Signer signer, MessageSigner messageSigner, ChatMessageContent chatMessageContent, LastSeenMessages lastSeenMessages) {
        MessageSignature messageSignature = pack(signer, messageSigner, this.previousSignature, chatMessageContent, lastSeenMessages);
        this.previousSignature = messageSignature;
        return new Link(messageSignature);
    }

    private static MessageSignature pack(Signer signer, MessageSigner messageSigner, @Nullable MessageSignature messageSignature, ChatMessageContent chatMessageContent, LastSeenMessages lastSeenMessages) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(chatMessageContent, messageSigner.timeStamp(), messageSigner.salt(), lastSeenMessages);
        byte[] bs = signedMessageBody.hash().asBytes();
        return new MessageSignature(signer.sign((output) -> {
            signedMessageHeader.updateSignature(output, bs);
        }));
    }

    private PlayerChatMessage unpack(Link link, MessageSigner messageSigner, ChatMessageContent chatMessageContent, LastSeenMessages lastSeenMessages) {
        PlayerChatMessage playerChatMessage = unpack(link, this.previousSignature, messageSigner, chatMessageContent, lastSeenMessages);
        this.previousSignature = link.signature;
        return playerChatMessage;
    }

    private static PlayerChatMessage unpack(Link link, @Nullable MessageSignature messageSignature, MessageSigner messageSigner, ChatMessageContent chatMessageContent, LastSeenMessages lastSeenMessages) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(chatMessageContent, messageSigner.timeStamp(), messageSigner.salt(), lastSeenMessages);
        return new PlayerChatMessage(signedMessageHeader, link.signature, signedMessageBody, Optional.empty(), FilterMask.PASS_THROUGH);
    }

    public Decoder decoder() {
        return this::unpack;
    }

    public Encoder encoder() {
        return this::pack;
    }

    public static record Link(MessageSignature signature) {
        public Link(MessageSignature messageSignature) {
            this.signature = messageSignature;
        }

        public MessageSignature signature() {
            return this.signature;
        }
    }

    @FunctionalInterface
    public interface Decoder {
        Decoder UNSIGNED = (link, messageSigner, chatMessageContent, lastSeenMessages) -> {
            return PlayerChatMessage.unsigned(messageSigner, chatMessageContent);
        };

        PlayerChatMessage unpack(Link var1, MessageSigner var2, ChatMessageContent var3, LastSeenMessages var4);
    }

    @FunctionalInterface
    public interface Encoder {
        Link pack(Signer var1, MessageSigner var2, ChatMessageContent var3, LastSeenMessages var4);
    }
}


package net.minecraft.network.chat;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.Signer;

public class SignedMessageChain {
    @Nullable
    private MessageSignature previousSignature;

    private SignedMessageChain.Link pack(Signer signer, MessageSigner messageSigner, ChatMessageContent messageContent, LastSeenMessages lastSeenMessages) {
        MessageSignature messageSignature = pack(signer, messageSigner, this.previousSignature, messageContent, lastSeenMessages);
        this.previousSignature = messageSignature;
        return new SignedMessageChain.Link(messageSignature);
    }

    private static MessageSignature pack(
        Signer signer,
        MessageSigner messageSigner,
        @Nullable MessageSignature messageSignature,
        ChatMessageContent messageContent,
        LastSeenMessages lastSeenMessages
    ) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(messageContent, messageSigner.timeStamp(), messageSigner.salt(), lastSeenMessages);
        byte[] bs = signedMessageBody.hash().asBytes();
        return new MessageSignature(signer.sign(output -> signedMessageHeader.updateSignature(output, bs)));
    }

    private PlayerChatMessage unpack(
        SignedMessageChain.Link link, MessageSigner messageSigner, ChatMessageContent messageContent, LastSeenMessages lastSeenMessages
    ) {
        PlayerChatMessage playerChatMessage = unpack(link, this.previousSignature, messageSigner, messageContent, lastSeenMessages);
        this.previousSignature = link.signature;
        return playerChatMessage;
    }

    private static PlayerChatMessage unpack(
        SignedMessageChain.Link link,
        @Nullable MessageSignature messageSignature,
        MessageSigner messageSigner,
        ChatMessageContent messageContent,
        LastSeenMessages lastSeenMessages
    ) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(messageContent, messageSigner.timeStamp(), messageSigner.salt(), lastSeenMessages);
        return new PlayerChatMessage(signedMessageHeader, link.signature, signedMessageBody, Optional.empty(), FilterMask.PASS_THROUGH);
    }

    public SignedMessageChain.Decoder decoder() {
        return this::unpack;
    }

    public SignedMessageChain.Encoder encoder() {
        return this::pack;
    }

    @FunctionalInterface
    public interface Decoder {
        SignedMessageChain.Decoder UNSIGNED = (link, messageSigner, chatMessageContent, lastSeenMessages) -> PlayerChatMessage.unsigned(
            messageSigner, chatMessageContent
        );

        PlayerChatMessage unpack(
            SignedMessageChain.Link link, MessageSigner messageSigner, ChatMessageContent messageContent, LastSeenMessages lastSeenMessages
        );
    }

    @FunctionalInterface
    public interface Encoder {
        SignedMessageChain.Link pack(Signer signer, MessageSigner messageSigner, ChatMessageContent messageContent, LastSeenMessages lastSeenMessages);
    }

    public record Link(MessageSignature signature) {
    }
}


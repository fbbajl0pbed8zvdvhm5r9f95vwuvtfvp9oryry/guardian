package net.minecraft.network.chat;

import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.network.FilteredText;
import net.minecraft.util.Signer;

public class SignedMessageChain {
    @Nullable
    private MessageSignature previousSignature;

    private Link pack(Signer signer, MessageSigner messageSigner, Component component) {
        MessageSignature messageSignature = pack(signer, messageSigner, this.previousSignature, component);
        this.previousSignature = messageSignature;
        return new Link(messageSignature);
    }

    private static MessageSignature pack(Signer signer, MessageSigner messageSigner, @Nullable MessageSignature messageSignature, Component component) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(component, messageSigner.timeStamp(), messageSigner.salt(), List.of());
        byte[] bs = signedMessageBody.hash().asBytes();
        return new MessageSignature(signer.sign((output) -> {
            signedMessageHeader.updateSignature(output, bs);
        }));
    }

    private PlayerChatMessage unpack(Link link, MessageSigner messageSigner, Component component) {
        PlayerChatMessage playerChatMessage = unpack(link, this.previousSignature, messageSigner, component);
        this.previousSignature = link.signature;
        return playerChatMessage;
    }

    private static PlayerChatMessage unpack(Link link, @Nullable MessageSignature messageSignature, MessageSigner messageSigner, Component component) {
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(messageSignature, messageSigner.profileId());
        SignedMessageBody signedMessageBody = new SignedMessageBody(component, messageSigner.timeStamp(), messageSigner.salt(), List.of());
        return new PlayerChatMessage(signedMessageHeader, link.signature, signedMessageBody, Optional.empty());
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
        Decoder UNSIGNED = (link, messageSigner, component) -> {
            return PlayerChatMessage.unsigned(messageSigner, component);
        };

        PlayerChatMessage unpack(Link var1, MessageSigner var2, Component var3);

        default FilteredText<PlayerChatMessage> unpack(Link link, MessageSigner messageSigner, FilteredText<Component> filteredText) {
            return this.unpack(link, messageSigner, (Component)filteredText.raw()).withFilteredText((Component)filteredText.filtered());
        }
    }

    @FunctionalInterface
    public interface Encoder {
        Link pack(Signer var1, MessageSigner var2, Component var3);
    }
}


package net.minecraft.network.chat;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record PlayerChatMessage(
    SignedMessageHeader signedHeader,
    MessageSignature headerSignature,
    SignedMessageBody signedBody,
    Optional<Component> unsignedContent,
    FilterMask filterMask
) {
    public static final Duration MESSAGE_EXPIRES_AFTER_SERVER = Duration.ofMinutes(5L);
    public static final Duration MESSAGE_EXPIRES_AFTER_CLIENT = MESSAGE_EXPIRES_AFTER_SERVER.plus(Duration.ofMinutes(2L));

    public PlayerChatMessage(FriendlyByteBuf buffer) {
        this(
            new SignedMessageHeader(buffer),
            new MessageSignature(buffer),
            new SignedMessageBody(buffer),
            buffer.readOptional(FriendlyByteBuf::readComponent),
            FilterMask.read(buffer)
        );
    }

    public static PlayerChatMessage system(ChatMessageContent content) {
        return unsigned(MessageSigner.system(), content);
    }

    public static PlayerChatMessage unsigned(MessageSigner signer, ChatMessageContent content) {
        SignedMessageBody signedMessageBody = new SignedMessageBody(content, signer.timeStamp(), signer.salt(), LastSeenMessages.EMPTY);
        SignedMessageHeader signedMessageHeader = new SignedMessageHeader(null, signer.profileId());
        return new PlayerChatMessage(signedMessageHeader, MessageSignature.EMPTY, signedMessageBody, Optional.empty(), FilterMask.PASS_THROUGH);
    }

    public void write(FriendlyByteBuf buffer) {
        this.signedHeader.write(buffer);
        this.headerSignature.write(buffer);
        this.signedBody.write(buffer);
        buffer.writeOptional(this.unsignedContent, FriendlyByteBuf::writeComponent);
        FilterMask.write(buffer, this.filterMask);
    }

    public PlayerChatMessage withUnsignedContent(Component message) {
        Optional<Component> optional = !this.signedContent().decorated().equals(message) ? Optional.of(message) : Optional.empty();
        return new PlayerChatMessage(this.signedHeader, this.headerSignature, this.signedBody, optional, this.filterMask);
    }

    public PlayerChatMessage removeUnsignedContent() {
        return this.unsignedContent.isPresent()
            ? new PlayerChatMessage(this.signedHeader, this.headerSignature, this.signedBody, Optional.empty(), this.filterMask)
            : this;
    }

    public PlayerChatMessage filter(FilterMask mask) {
        return this.filterMask.equals(mask)
            ? this
            : new PlayerChatMessage(this.signedHeader, this.headerSignature, this.signedBody, this.unsignedContent, mask);
    }

    public PlayerChatMessage filter(boolean shouldFilter) {
        return this.filter(shouldFilter ? this.filterMask : FilterMask.PASS_THROUGH);
    }

    public boolean verify(SignatureValidator validator) {
        return this.headerSignature.verify(validator, this.signedHeader, this.signedBody);
    }

    public boolean verify(ProfilePublicKey publicKey) {
        SignatureValidator signatureValidator = publicKey.createSignatureValidator();
        return this.verify(signatureValidator);
    }

    public boolean verify(ChatSender sender) {
        ProfilePublicKey profilePublicKey = sender.profilePublicKey();
        return profilePublicKey != null && this.verify(profilePublicKey);
    }

    public ChatMessageContent signedContent() {
        return this.signedBody.content();
    }

    public Component serverContent() {
        return this.unsignedContent().orElse(this.signedContent().decorated());
    }

    public Instant timeStamp() {
        return this.signedBody.timeStamp();
    }

    public long salt() {
        return this.signedBody.salt();
    }

    public boolean hasExpiredServer(Instant timestamp) {
        return timestamp.isAfter(this.timeStamp().plus(MESSAGE_EXPIRES_AFTER_SERVER));
    }

    public boolean hasExpiredClient(Instant timestamp) {
        return timestamp.isAfter(this.timeStamp().plus(MESSAGE_EXPIRES_AFTER_CLIENT));
    }

    public MessageSigner signer() {
        return new MessageSigner(this.signedHeader.sender(), this.timeStamp(), this.salt());
    }

    @Nullable
    public LastSeenMessages.Entry toLastSeenEntry() {
        MessageSigner messageSigner = this.signer();
        return !this.headerSignature.isEmpty() && !messageSigner.isSystem()
            ? new LastSeenMessages.Entry(messageSigner.profileId(), this.headerSignature)
            : null;
    }

    public boolean hasSignatureFrom(UUID uuid) {
        return !this.headerSignature.isEmpty() && this.signedHeader.sender().equals(uuid);
    }

    public boolean isFullyFiltered() {
        return this.filterMask.isFullyFiltered();
    }
}


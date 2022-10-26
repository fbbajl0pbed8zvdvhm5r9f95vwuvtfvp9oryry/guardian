package net.minecraft.network.chat;

import com.mojang.logging.LogUtils;
import java.time.Instant;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;
import net.minecraft.util.Signer;
import net.minecraft.world.entity.player.ProfilePublicKey;
import org.slf4j.Logger;

public class SignedMessageChain {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Nullable
    private SignedMessageLink nextLink;

    public SignedMessageChain(UUID uUID, UUID uUID2) {
        this.nextLink = SignedMessageLink.root(uUID, uUID2);
    }

    public Encoder encoder(Signer signer) {
        return (signedMessageBody) -> {
            SignedMessageLink signedMessageLink = this.advanceLink();
            return signedMessageLink == null ? null : new MessageSignature(signer.sign((output) -> {
                PlayerChatMessage.updateSignature(output, signedMessageLink, signedMessageBody);
            }));
        };
    }

    public Decoder decoder(ProfilePublicKey profilePublicKey) {
        SignatureValidator signatureValidator = profilePublicKey.createSignatureValidator();
        return (messageSignature, signedMessageBody) -> {
            SignedMessageLink signedMessageLink = this.advanceLink();
            if (signedMessageLink == null) {
                throw new DecodeException(Component.translatable("chat.disabled.chain_broken"), false);
            } else if (profilePublicKey.data().hasExpired()) {
                throw new DecodeException(Component.translatable("chat.disabled.expiredProfileKey"), false);
            } else {
                PlayerChatMessage playerChatMessage = new PlayerChatMessage(signedMessageLink, messageSignature, signedMessageBody, (Component)null, FilterMask.PASS_THROUGH);
                if (!playerChatMessage.verify(signatureValidator)) {
                    throw new DecodeException(Component.translatable("multiplayer.disconnect.unsigned_chat"), true);
                } else {
                    if (playerChatMessage.hasExpiredServer(Instant.now())) {
                        LOGGER.warn((String)"Received expired chat: '{}'. Is the client/server system time unsynchronized?", (Object)signedMessageBody.content());
                    }

                    return playerChatMessage;
                }
            }
        };
    }

    @Nullable
    private SignedMessageLink advanceLink() {
        SignedMessageLink signedMessageLink = this.nextLink;
        if (signedMessageLink != null) {
            this.nextLink = signedMessageLink.advance();
        }

        return signedMessageLink;
    }

    @FunctionalInterface
    public interface Encoder {
        Encoder UNSIGNED = (signedMessageBody) -> {
            return null;
        };

        @Nullable
        MessageSignature pack(SignedMessageBody var1);
    }

    @FunctionalInterface
    public interface Decoder {
        Decoder REJECT_ALL = (messageSignature, signedMessageBody) -> {
            throw new DecodeException(Component.translatable("chat.disabled.missingProfileKey"), false);
        };

        static Decoder unsigned(UUID uUID) {
            return (messageSignature, signedMessageBody) -> {
                return PlayerChatMessage.unsigned(uUID, signedMessageBody.content());
            };
        }

        PlayerChatMessage unpack(@Nullable MessageSignature var1, SignedMessageBody var2) throws DecodeException;
    }

    public static class DecodeException extends ThrowingComponent {
        private final boolean shouldDisconnect;

        public DecodeException(Component component, boolean bl) {
            super(component);
            this.shouldDisconnect = bl;
        }

        public boolean shouldDisconnect() {
            return this.shouldDisconnect;
        }
    }
}


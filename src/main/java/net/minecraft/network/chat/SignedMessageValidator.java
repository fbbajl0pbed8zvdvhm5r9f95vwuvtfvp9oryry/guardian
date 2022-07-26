package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public interface SignedMessageValidator {
    static SignedMessageValidator create(@Nullable ProfilePublicKey profilePublicKey, boolean bl) {
        return (SignedMessageValidator)(profilePublicKey != null ? new KeyBased(profilePublicKey.createSignatureValidator()) : new Unsigned(bl));
    }

    State validateHeader(SignedMessageHeader var1, MessageSignature var2, byte[] var3);

    State validateMessage(PlayerChatMessage var1);

    public static class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        @Nullable
        private MessageSignature lastSignature;
        private boolean isChainConsistent = true;

        public KeyBased(SignatureValidator signatureValidator) {
            this.validator = signatureValidator;
        }

        private boolean validateChain(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, boolean bl) {
            if (messageSignature.isEmpty()) {
                return false;
            } else if (bl && messageSignature.equals(this.lastSignature)) {
                return true;
            } else {
                return this.lastSignature == null || this.lastSignature.equals(signedMessageHeader.previousSignature());
            }
        }

        private boolean validateContents(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs, boolean bl) {
            return this.validateChain(signedMessageHeader, messageSignature, bl) && messageSignature.verify(this.validator, signedMessageHeader, bs);
        }

        private State updateAndValidate(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs, boolean bl) {
            this.isChainConsistent = this.isChainConsistent && this.validateContents(signedMessageHeader, messageSignature, bs, bl);
            if (!this.isChainConsistent) {
                return SignedMessageValidator.State.BROKEN_CHAIN;
            } else {
                this.lastSignature = messageSignature;
                return SignedMessageValidator.State.SECURE;
            }
        }

        public State validateHeader(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            return this.updateAndValidate(signedMessageHeader, messageSignature, bs, false);
        }

        public State validateMessage(PlayerChatMessage playerChatMessage) {
            byte[] bs = playerChatMessage.signedBody().hash().asBytes();
            return this.updateAndValidate(playerChatMessage.signedHeader(), playerChatMessage.headerSignature(), bs, true);
        }
    }

    public static class Unsigned implements SignedMessageValidator {
        private final boolean enforcesSecureChat;

        public Unsigned(boolean bl) {
            this.enforcesSecureChat = bl;
        }

        private State validate(MessageSignature messageSignature) {
            if (!messageSignature.isEmpty()) {
                return SignedMessageValidator.State.BROKEN_CHAIN;
            } else {
                return this.enforcesSecureChat ? SignedMessageValidator.State.BROKEN_CHAIN : SignedMessageValidator.State.NOT_SECURE;
            }
        }

        public State validateHeader(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            return this.validate(messageSignature);
        }

        public State validateMessage(PlayerChatMessage playerChatMessage) {
            return this.validate(playerChatMessage.headerSignature());
        }
    }

    public static enum State {
        SECURE,
        NOT_SECURE,
        BROKEN_CHAIN;
    }
}


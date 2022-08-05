package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public interface SignedMessageValidator {
    static SignedMessageValidator create(@Nullable ProfilePublicKey publicKey, boolean enforcesSecureChat) {
        return publicKey != null
            ? new SignedMessageValidator.KeyBased(publicKey.createSignatureValidator())
            : new SignedMessageValidator.Unsigned(enforcesSecureChat);
    }

    SignedMessageValidator.State validateHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest);

    SignedMessageValidator.State validateMessage(PlayerChatMessage message);

    class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        @Nullable
        private MessageSignature lastSignature;
        private boolean isChainConsistent = true;

        public KeyBased(SignatureValidator validator) {
            this.validator = validator;
        }

        private boolean validateChain(SignedMessageHeader header, MessageSignature headerSignature, boolean enforcesSecureChat) {
            if (headerSignature.isEmpty()) {
                return false;
            } else {
                return enforcesSecureChat && headerSignature.equals(this.lastSignature)
                    ? true
                    : this.lastSignature == null || this.lastSignature.equals(header.previousSignature());
            }
        }

        private boolean validateContents(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest, boolean enforcesSecureChat) {
            return this.validateChain(header, headerSignature, enforcesSecureChat) && headerSignature.verify(this.validator, header, bodyDigest);
        }

        private SignedMessageValidator.State updateAndValidate(
            SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest, boolean enforcesSecureChat
        ) {
            this.isChainConsistent = this.isChainConsistent && this.validateContents(header, headerSignature, bodyDigest, enforcesSecureChat);
            if (!this.isChainConsistent) {
                return SignedMessageValidator.State.BROKEN_CHAIN;
            }

            this.lastSignature = headerSignature;
            return SignedMessageValidator.State.SECURE;
        }

        @Override
        public SignedMessageValidator.State validateHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
            return this.updateAndValidate(header, headerSignature, bodyDigest, false);
        }

        @Override
        public SignedMessageValidator.State validateMessage(PlayerChatMessage message) {
            byte[] bs = message.signedBody().hash().asBytes();
            return this.updateAndValidate(message.signedHeader(), message.headerSignature(), bs, true);
        }
    }

    enum State {
        SECURE,
        NOT_SECURE,
        BROKEN_CHAIN;
    }

    class Unsigned implements SignedMessageValidator {
        private final boolean enforcesSecureChat;

        public Unsigned(boolean enforcesSecureChat) {
            this.enforcesSecureChat = enforcesSecureChat;
        }

        private SignedMessageValidator.State validate(MessageSignature messageSignature) {
            if (!messageSignature.isEmpty()) {
                return SignedMessageValidator.State.BROKEN_CHAIN;
            } else {
                return this.enforcesSecureChat ? SignedMessageValidator.State.BROKEN_CHAIN : SignedMessageValidator.State.NOT_SECURE;
            }
        }

        @Override
        public SignedMessageValidator.State validateHeader(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest) {
            return this.validate(headerSignature);
        }

        @Override
        public SignedMessageValidator.State validateMessage(PlayerChatMessage message) {
            return this.validate(message.headerSignature());
        }
    }
}


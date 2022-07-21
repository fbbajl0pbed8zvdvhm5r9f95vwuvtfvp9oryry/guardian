package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;

public interface SignedMessageValidator {
    static SignedMessageValidator alwaysReturn(final State state) {
        return new SignedMessageValidator() {
            public State validateHeader(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
                return state;
            }

            public State validateMessage(PlayerChatMessage playerChatMessage) {
                return state;
            }
        };
    }

    static SignedMessageValidator create(@Nullable ProfilePublicKey profilePublicKey, boolean bl) {
        return (SignedMessageValidator)(profilePublicKey == null ? alwaysReturn(bl ? SignedMessageValidator.State.BROKEN_CHAIN : SignedMessageValidator.State.NOT_SECURE) : new KeyBased(profilePublicKey.createSignatureValidator()));
    }

    State validateHeader(SignedMessageHeader var1, MessageSignature var2, byte[] var3);

    State validateMessage(PlayerChatMessage var1);

    public static enum State {
        SECURE,
        NOT_SECURE,
        BROKEN_CHAIN;
    }

    public static class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        @Nullable
        private MessageSignature lastSignature;
        private boolean isChainConsistent = true;

        public KeyBased(SignatureValidator signatureValidator) {
            this.validator = signatureValidator;
        }

        private boolean validateChain(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature) {
            if (messageSignature.isEmpty()) {
                return false;
            } else {
                return this.lastSignature == null || this.lastSignature.equals(signedMessageHeader.previousSignature()) || this.lastSignature.equals(messageSignature);
            }
        }

        private boolean validateContents(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            return messageSignature.verify(this.validator, signedMessageHeader, bs);
        }

        private State updateAndValidate(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            this.isChainConsistent = this.isChainConsistent && this.validateChain(signedMessageHeader, messageSignature);
            if (!this.isChainConsistent) {
                return SignedMessageValidator.State.BROKEN_CHAIN;
            } else if (!this.validateContents(signedMessageHeader, messageSignature, bs)) {
                this.lastSignature = null;
                return SignedMessageValidator.State.NOT_SECURE;
            } else {
                this.lastSignature = messageSignature;
                return SignedMessageValidator.State.SECURE;
            }
        }

        public State validateHeader(SignedMessageHeader signedMessageHeader, MessageSignature messageSignature, byte[] bs) {
            return this.updateAndValidate(signedMessageHeader, messageSignature, bs);
        }

        public State validateMessage(PlayerChatMessage playerChatMessage) {
            byte[] bs = playerChatMessage.signedBody().hash().asBytes();
            return this.updateAndValidate(playerChatMessage.signedHeader(), playerChatMessage.headerSignature(), bs);
        }
    }
}


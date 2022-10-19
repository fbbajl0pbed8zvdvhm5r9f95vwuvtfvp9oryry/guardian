package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;

@FunctionalInterface
public interface SignedMessageValidator {
    SignedMessageValidator ACCEPT_UNSIGNED = (playerChatMessage) -> {
        return !playerChatMessage.hasSignature();
    };
    SignedMessageValidator REJECT_ALL = (playerChatMessage) -> {
        return false;
    };

    boolean updateAndValidate(PlayerChatMessage var1);

    public static class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        @Nullable
        private PlayerChatMessage lastMessage;
        private boolean isChainValid = true;

        public KeyBased(SignatureValidator signatureValidator) {
            this.validator = signatureValidator;
        }

        private boolean validateChain(PlayerChatMessage playerChatMessage) {
            if (playerChatMessage.equals(this.lastMessage)) {
                return true;
            } else {
                return this.lastMessage == null || playerChatMessage.link().isDescendantOf(this.lastMessage.link());
            }
        }

        public boolean updateAndValidate(PlayerChatMessage playerChatMessage) {
            this.isChainValid = this.isChainValid && playerChatMessage.verify(this.validator) && this.validateChain(playerChatMessage);
            if (!this.isChainValid) {
                return false;
            } else {
                this.lastMessage = playerChatMessage;
                return true;
            }
        }
    }
}


package net.minecraft.network.chat;

import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;

@FunctionalInterface
public interface SignedMessageValidator {
    SignedMessageValidator ACCEPT_UNSIGNED = message -> !message.hasSignature();
    SignedMessageValidator REJECT_ALL = message -> false;

    boolean updateAndValidate(PlayerChatMessage message);

    class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        @Nullable
        private PlayerChatMessage lastMessage;
        private boolean isChainValid = true;

        public KeyBased(SignatureValidator validator) {
            this.validator = validator;
        }

        private boolean validateChain(PlayerChatMessage message) {
            return message.equals(this.lastMessage) ? true : this.lastMessage == null || message.link().isDescendantOf(this.lastMessage.link());
        }

        @Override
        public boolean updateAndValidate(PlayerChatMessage message) {
            this.isChainValid = this.isChainValid && message.verify(this.validator) && this.validateChain(message);
            if (!this.isChainValid) {
                return false;
            }

            this.lastMessage = message;
            return true;
        }
    }
}


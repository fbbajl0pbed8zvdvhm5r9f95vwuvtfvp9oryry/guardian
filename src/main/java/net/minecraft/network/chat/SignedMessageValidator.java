package net.minecraft.network.chat;

import com.mojang.logging.LogUtils;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.minecraft.util.SignatureValidator;
import org.slf4j.Logger;

@FunctionalInterface
public interface SignedMessageValidator {
    Logger LOGGER = LogUtils.getLogger();
    SignedMessageValidator ACCEPT_UNSIGNED = message -> {
        if (message.hasSignature()) {
            LOGGER.error("Received chat message with signature from {}, but they have no chat session initialized", message.sender());
            return false;
        } else {
            return true;
        }
    };
    SignedMessageValidator REJECT_ALL = message -> {
        LOGGER.error("Received chat message from {}, but they have no chat session initialized and secure chat is enforced", message.sender());
        return false;
    };

    boolean updateAndValidate(PlayerChatMessage message);

    class KeyBased implements SignedMessageValidator {
        private final SignatureValidator validator;
        private final BooleanSupplier expired;
        @Nullable
        private PlayerChatMessage lastMessage;
        private boolean isChainValid = true;

        public KeyBased(SignatureValidator validator, BooleanSupplier expired) {
            this.validator = validator;
            this.expired = expired;
        }

        private boolean validateChain(PlayerChatMessage message) {
            if (message.equals(this.lastMessage)) {
                return true;
            } else if (this.lastMessage != null && !message.link().isDescendantOf(this.lastMessage.link())) {
                LOGGER.error(
                    "Received out-of-order chat message from {}: expected index > {} for session {}, but was {} for session {}",
                    message.sender(),
                    this.lastMessage.link().index(),
                    this.lastMessage.link().sessionId(),
                    message.link().index(),
                    message.link().sessionId()
                );
                return false;
            } else {
                return true;
            }
        }

        private boolean validate(PlayerChatMessage message) {
            if (this.expired.getAsBoolean()) {
                LOGGER.error("Received message from player with expired profile public key: {}", message);
                return false;
            } else if (!message.verify(this.validator)) {
                LOGGER.error("Received message with invalid signature from {}", message.sender());
                return false;
            } else {
                return this.validateChain(message);
            }
        }

        @Override
        public boolean updateAndValidate(PlayerChatMessage message) {
            this.isChainValid = this.isChainValid && this.validate(message);
            if (!this.isChainValid) {
                return false;
            }

            this.lastMessage = message;
            return true;
        }
    }
}


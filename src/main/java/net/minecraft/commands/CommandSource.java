package net.minecraft.commands;

import java.util.UUID;
import net.minecraft.network.chat.Component;

public interface CommandSource {
    /**
     * A {@code CommandSource} that ignores all messages.
     */
    CommandSource NULL = new CommandSource() {
        /**
         * Send a chat message to the CommandSender
         */
        @Override
        public void sendMessage(Component component, UUID senderUUID) {
        }

        @Override
        public boolean acceptsSuccess() {
            return false;
        }

        @Override
        public boolean acceptsFailure() {
            return false;
        }

        @Override
        public boolean shouldInformAdmins() {
            return false;
        }
    };

    /**
     * Send a chat message to the CommandSender
     */
    void sendMessage(Component component, UUID senderUUID);

    boolean acceptsSuccess();

    boolean acceptsFailure();

    boolean shouldInformAdmins();

    default boolean alwaysAccepts() {
        return false;
    }
}


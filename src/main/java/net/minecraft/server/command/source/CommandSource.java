package net.minecraft.server.command.source;

import net.minecraft.text.Text;

public interface CommandSource {
    CommandSource f_36556011 = new CommandSource() {
        @Override
        public void sendMessage(Text text) {
        }

        @Override
        public boolean sendCommandSuccess() {
            return false;
        }

        @Override
        public boolean sendCommandFailure() {
            return false;
        }

        @Override
        public boolean sendCommandSuccessToOps() {
            return false;
        }
    };

    void sendMessage(Text text);

    boolean sendCommandSuccess();

    boolean sendCommandFailure();

    boolean sendCommandSuccessToOps();
}


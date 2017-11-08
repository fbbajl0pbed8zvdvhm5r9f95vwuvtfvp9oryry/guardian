package net.minecraft.server.command.source;

import net.minecraft.text.Text;

public interface CommandSource {
    void sendMessage(Text text);

    boolean sendCommandSuccess();

    boolean sendCommandFailure();

    boolean sendCommandSuccessToOps();
}


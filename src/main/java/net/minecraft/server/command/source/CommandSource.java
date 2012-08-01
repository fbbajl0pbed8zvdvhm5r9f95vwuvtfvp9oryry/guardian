package net.minecraft.server.command.source;

public interface CommandSource {
    String getCommandSourceName();

    void sendMessage(String string);

    boolean canUseCommand(String string);

    String sendMessage(String string, Object... objects);
}


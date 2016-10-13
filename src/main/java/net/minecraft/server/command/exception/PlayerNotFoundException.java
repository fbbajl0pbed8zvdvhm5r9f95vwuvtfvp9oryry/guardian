package net.minecraft.server.command.exception;

public class PlayerNotFoundException extends CommandException {
    public PlayerNotFoundException(String string) {
        this("commands.generic.player.notFound", string);
    }

    public PlayerNotFoundException(String string, Object... objects) {
        super(string, objects);
    }
}


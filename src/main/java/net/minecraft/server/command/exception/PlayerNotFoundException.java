package net.minecraft.server.command.exception;

public class PlayerNotFoundException extends CommandException {
    public PlayerNotFoundException(String string) {
        super(string);
    }

    public PlayerNotFoundException(String string, Object... objects) {
        super(string, objects);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}


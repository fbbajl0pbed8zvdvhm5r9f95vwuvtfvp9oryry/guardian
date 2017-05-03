package net.minecraft.server.command.exception;

public class InvalidBlockStateException extends CommandException {
    public InvalidBlockStateException() {
        this("commands.generic.blockstate.invalid");
    }

    public InvalidBlockStateException(String string, Object... objects) {
        super(string, objects);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}


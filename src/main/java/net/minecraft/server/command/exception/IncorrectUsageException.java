package net.minecraft.server.command.exception;

public class IncorrectUsageException extends CommandSyntaxException {
    public IncorrectUsageException(String string, Object... objects) {
        super(string, objects);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }
}


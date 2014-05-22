package net.minecraft.server.command.exception;

public class CommandException extends Exception {
    private final Object[] args;

    public CommandException(String var1, Object... var2) {
        super(var1);
        this.args = var2;
    }

    public Object[] getArgs() {
        return this.args;
    }
}


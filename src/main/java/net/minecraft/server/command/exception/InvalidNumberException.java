package net.minecraft.server.command.exception;

public class InvalidNumberException extends CommandException {
    public InvalidNumberException() {
        this("commands.generic.num.invalid");
    }

    public InvalidNumberException(String var1, Object... var2) {
        super(var1, var2);
    }
}


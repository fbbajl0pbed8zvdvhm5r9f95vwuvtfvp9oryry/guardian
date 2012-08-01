package net.minecraft.server.command.exception;

public class CommandSyntaxException extends CommandException {
    public CommandSyntaxException() {
        this("commands.generic.snytax");
    }

    public CommandSyntaxException(String var1, Object... var2) {
        super(var1, var2);
    }
}


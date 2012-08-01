package net.minecraft.command;

public class SyntaxException extends CommandException {
    public SyntaxException() {
        this("commands.generic.snytax");
    }

    public SyntaxException(String var1, Object... var2) {
        super(var1, var2);
    }
}


package net.minecraft.command;

public class NotFoundException extends CommandException {
    public NotFoundException() {
        this("commands.generic.notFound");
    }

    public NotFoundException(String var1, Object... var2) {
        super(var1, var2);
    }
}


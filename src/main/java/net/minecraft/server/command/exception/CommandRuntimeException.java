package net.minecraft.server.command.exception;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.text.Text;

public class CommandRuntimeException extends RuntimeException {
    private final Text message;

    public CommandRuntimeException(Text text) {
        super(text.getContent(), null, CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES, CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES);
        this.message = text;
    }

    public Text getMessage() {
        return this.message;
    }
}


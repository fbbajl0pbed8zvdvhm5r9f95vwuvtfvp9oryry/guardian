package net.minecraft.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.function.Tracer;

public record CommandQueueEntry<T>(int depth, CommandAction<T> action) {
    public void execute(CommandExecutionContext<T> context) {
        Tracer tracer = context.getTracer();

        try {
            this.action.execute(context, this.depth);
        } catch (CommandSyntaxException commandSyntaxException) {
            if (tracer != null) {
                tracer.traceError(this.depth, commandSyntaxException.getRawMessage().getString());
            }
        } catch (Exception exception) {
            if (tracer != null) {
                tracer.traceError(this.depth, exception.getMessage());
            }
        }
    }
}


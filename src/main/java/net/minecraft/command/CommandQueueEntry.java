package net.minecraft.command;

import net.minecraft.server.function.Tracer;

public record CommandQueueEntry<T>(Frame frame, CommandAction<T> action) {
    public void execute(CommandExecutionContext<T> context) {
        Tracer tracer = context.getTracer();

        try {
            this.action.execute(context, this.frame);
        } catch (Exception exception) {
            if (tracer != null) {
                tracer.traceError(exception.getMessage());
            }
        }
    }
}

